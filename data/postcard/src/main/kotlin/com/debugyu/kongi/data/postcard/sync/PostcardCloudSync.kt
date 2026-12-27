/*
 * Copyright 2026 MinGyu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.debugyu.kongi.data.postcard.sync

import com.debugyu.kongi.core.database.writeTransaction
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.data.postcard.PostcardDatabase
import com.debugyu.kongi.data.postcard.dao.PostcardDao
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import com.debugyu.kongi.data.postcard.entity.PostcardSyncStateEntity
import com.debugyu.kongi.domain.account.CloudBackupParticipant
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.CloudBackupSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Keeps the postcards in `postcard.db` and in the signed-in user's cloud backup in step while
 * [CloudBackupSession] says to, from app start until the process ends.
 *
 * Whenever either side changes, a step compares all the postcards with the backup's
 * ([planPostcardSync]), stores those the device should take and sends those the backup lacks. It acts
 * only on what the server confirmed, so a week that already has a postcard there keeps it.
 *
 * A sync holds a lock for as long as it runs, which [whileStopped] takes, so deleting the user's
 * data can wait for the sync to stop once the session closes.
 */
@Singleton
internal class PostcardCloudSync @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val session: CloudBackupSession,
    private val backup: PostcardBackup,
    private val database: PostcardDatabase,
    private val dao: PostcardDao,
    private val clock: AppClock,
) : AppInitializer,
    CloudBackupParticipant {

    private val running = Mutex()

    /** The user whose backup holds everything on the device, while the sync runs. */
    private val upToDateFor = MutableStateFlow<UserId?>(null)

    override fun initialize() {
        scope.launch {
            session.observeBackupUser().collectLatest { user ->
                if (user != null) syncWith(user)
            }
        }
    }

    override fun observeSyncState(userId: UserId): Flow<BackupSyncState> =
        combine(dao.observeLastSyncedAt(userId.value), upToDateFor) { lastSyncedAt, upToDate ->
            BackupSyncState(
                lastSyncedAt = lastSyncedAt?.let(Instant::ofEpochMilli),
                isUpToDate = upToDate == userId,
            )
        }.distinctUntilChanged()

    override suspend fun deleteBackup(userId: UserId): EmptyOutcome<AccountError> =
        whileStopped { backup.delete(userId) }

    /**
     * Runs [block] once no sync runs, and keeps one from starting until it returns. The caller
     * closes the session first, or this waits for as long as the session stays open.
     */
    suspend fun <T> whileStopped(block: suspend () -> T): T = running.withLock { block() }

    private suspend fun syncWith(user: UserId): Unit = running.withLock {
        try {
            syncLocked(user)
        } finally {
            upToDateFor.value = null
        }
    }

    private suspend fun syncLocked(user: UserId) {
        Timber.i("엽서 백업 동기화를 시작해요")
        var failures = 0
        while (true) {
            try {
                coroutineScope {
                    val snapshots = backup.observe(user).stateIn(this)
                    combine(snapshots, dao.observePostcards()) { _, device -> device }
                        .conflate()
                        .collect { device ->
                            // The cached snapshot comes before the server answers, refusal or not,
                            // so only a confirmed one ends a run of failures.
                            val snapshot = snapshots.value
                            if (snapshot.fromServer) {
                                step(user, snapshots)
                                failures = 0
                            } else {
                                showProgress(user, snapshot, device)
                            }
                        }
                }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                upToDateFor.value = null
                failures++
                Timber.w("엽서 백업을 맞추지 못해서 잠시 뒤 다시 해요 (%s)", e.javaClass.simpleName)
                delay(retryDelay(failures))
            }
        }
    }

    /**
     * Brings the two together. Takes the newest of [snapshots] whenever it compares: with the one
     * from before an upload it would send the same again.
     */
    private suspend fun step(user: UserId, snapshots: StateFlow<PostcardBackupSnapshot>) {
        if (!takeFromBackup(snapshots.value).isEmpty) {
            upToDateFor.value = null
            // Several may arrive at once, and are read one after another. They go out together.
            delay(GATHERING_TIME)
        }
        val snapshot = snapshots.value
        // Gone offline meanwhile; the next confirmed snapshot brings the next step.
        if (!snapshot.fromServer) return
        val comparedAt = clock.now().toEpochMilli()
        val upload = takeFromBackup(snapshot)
        if (!upload.isEmpty) {
            backup.upload(user, upload)
            Timber.i(
                "엽서 %d장과 읽음 표시 %d개를 백업에 보냈어요",
                upload.cards.size,
                upload.readDays.size,
            )
        } else if (snapshot.hasPendingWrites) {
            upToDateFor.value = null
        } else {
            dao.upsertSyncState(PostcardSyncStateEntity(user.value, comparedAt))
            upToDateFor.value = user
        }
    }

    /**
     * Stores what the device should take from [snapshot] and returns what the backup lacks. The
     * device is read in the same transaction, so a postcard read just now stays read.
     */
    private suspend fun takeFromBackup(snapshot: PostcardBackupSnapshot): PostcardUpload {
        val plan = database.writeTransaction {
            planPostcardSync(dao.getPostcards(), snapshot).also { dao.upsertPostcards(it.store) }
        }
        if (plan.store.isNotEmpty()) Timber.i("백업에서 엽서 %d장을 받았어요", plan.store.size)
        return plan.upload
    }

    /**
     * Says whether the backup holds everything on the device, going by the cache. Offline, that is
     * what the server last confirmed plus the writes still waiting.
     */
    private fun showProgress(
        user: UserId,
        snapshot: PostcardBackupSnapshot,
        device: List<PostcardEntity>,
    ) {
        val upload = planPostcardSync(device, snapshot).upload
        upToDateFor.value = user.takeIf { upload.isEmpty && !snapshot.hasPendingWrites }
    }

    private companion object {
        /** Long enough to leaf through a few, short enough to be sent before the app is left. */
        val GATHERING_TIME: Duration = 2.seconds

        val FIRST_RETRY_DELAY: Duration = 5.seconds
        val LONGEST_RETRY_DELAY: Duration = 10.minutes
        const val MAX_DOUBLINGS = 10

        /** Doubles from [FIRST_RETRY_DELAY] with each failure in a row, up to the longest. */
        fun retryDelay(failures: Int): Duration =
            (FIRST_RETRY_DELAY * (1 shl (failures - 1).coerceAtMost(MAX_DOUBLINGS)))
                .coerceAtMost(LONGEST_RETRY_DELAY)
    }
}

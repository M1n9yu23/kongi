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

package com.debugyu.kongi.data.house.sync

import com.debugyu.kongi.core.database.writeTransaction
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.data.house.HouseDatabase
import com.debugyu.kongi.data.house.dao.HouseDao
import com.debugyu.kongi.data.house.entity.HouseSyncStateEntity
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
 * Keeps the house in `house.db` and in the signed-in user's cloud backup in step while
 * [CloudBackupSession] says to, from app start until the process ends.
 *
 * Whenever either side changes, a step compares the whole house with the backup ([planHouseSync]),
 * stores what the backup has better and sends what the device has better. It acts only on what the
 * server confirmed, so a device that was offline does not send what it remembers over a newer
 * backup.
 *
 * A sync holds a lock for as long as it runs, which [whileStopped] takes, so deleting the user's
 * data can wait for the sync to stop once the session closes.
 */
@Singleton
internal class HouseCloudSync @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val session: CloudBackupSession,
    private val backup: HouseBackup,
    private val database: HouseDatabase,
    private val dao: HouseDao,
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
        Timber.i("집 백업 동기화를 시작해요")
        var failures = 0
        while (true) {
            try {
                coroutineScope {
                    val snapshots = backup.observe(user).stateIn(this)
                    combine(snapshots, observeDevice()) { _, device -> device }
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
                Timber.w("집 백업을 맞추지 못해서 잠시 뒤 다시 해요 (%s)", e.javaClass.simpleName)
                delay(retryDelay(failures))
            }
        }
    }

    /**
     * Brings the two together. Takes the newest of [snapshots] whenever it compares: with the one
     * from before an upload it would send the same again.
     */
    private suspend fun step(user: UserId, snapshots: StateFlow<HouseBackupSnapshot>) {
        if (!takeFromBackup(user, snapshots.value).isEmpty) {
            upToDateFor.value = null
            // Arranging a room is one small change after another. They go out together.
            delay(GATHERING_TIME)
        }
        val snapshot = snapshots.value
        // Gone offline meanwhile; the next confirmed snapshot brings the next step.
        if (!snapshot.fromServer) return
        val comparedAt = clock.now().toEpochMilli()
        val upload = takeFromBackup(user, snapshot)
        if (!upload.isEmpty) {
            backup.upload(user, upload)
            Timber.i(
                "집을 백업에 보냈어요 (방 %b, 마당 %b, 효과 %b, 물건 %d개, 간식 %d개)",
                upload.cabin != null,
                upload.yard != null,
                upload.ambience != null,
                upload.ownedItems.size,
                upload.givenSnacks.size,
            )
        } else if (snapshot.hasPendingWrites) {
            upToDateFor.value = null
        } else {
            dao.upsertSyncState(HouseSyncStateEntity(user.value, comparedAt))
            upToDateFor.value = user
        }
    }

    /**
     * Stores what [snapshot] has better than the device and returns what the device has better. The
     * device is read in the same transaction, so a change the user is just making is never lost to an
     * older one.
     */
    private suspend fun takeFromBackup(user: UserId, snapshot: HouseBackupSnapshot): HouseRows {
        val plan = database.writeTransaction {
            val isFirstSync =
                dao.insertSyncStateIfAbsent(HouseSyncStateEntity(user.value, null)) != SKIPPED_ROW
            val device = HouseRows(
                cabin = dao.getCabin(),
                yard = dao.getYard(),
                ambience = dao.getAmbience(),
                ownedItems = dao.getOwnedItems(),
                givenSnacks = dao.getGivenSnacks(),
            )
            planHouseSync(device, snapshot, isFirstSync).also { store(it.store) }
        }
        if (!plan.store.isEmpty) {
            Timber.i(
                "백업에서 집을 받았어요 (방 %b, 마당 %b, 효과 %b, 물건 %d개, 간식 %d개)",
                plan.store.cabin != null,
                plan.store.yard != null,
                plan.store.ambience != null,
                plan.store.ownedItems.size,
                plan.store.givenSnacks.size,
            )
        }
        return plan.upload
    }

    private suspend fun store(rows: HouseRows) {
        rows.cabin?.let { dao.upsertCabin(it) }
        rows.yard?.let { dao.upsertYard(it) }
        rows.ambience?.let { dao.upsertAmbience(it) }
        dao.upsertOwnedItems(rows.ownedItems)
        dao.insertGivenSnacksIfAbsent(rows.givenSnacks)
    }

    /**
     * Says whether the backup holds everything on the device, going by the cache. Offline, that is
     * what the server last confirmed plus the writes still waiting, so the house stays up to date
     * while nothing changes on the device.
     */
    private fun showProgress(user: UserId, snapshot: HouseBackupSnapshot, device: HouseRows) {
        val upload = planHouseSync(device, snapshot, isFirstSync = false).upload
        upToDateFor.value = user.takeIf { upload.isEmpty && !snapshot.hasPendingWrites }
    }

    private fun observeDevice(): Flow<HouseRows> = combine(
        dao.observeCabin(),
        dao.observeYard(),
        dao.observeAmbience(),
        dao.observeOwnedItems(),
        dao.observeGivenSnacks(),
        ::HouseRows,
    )

    private companion object {
        /** The row id Room returns for a row the `IGNORE` strategy skipped. */
        const val SKIPPED_ROW = -1L

        /** Long enough to move a few things, short enough to be sent before the app is left. */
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

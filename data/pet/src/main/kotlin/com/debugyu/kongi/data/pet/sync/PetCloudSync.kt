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

package com.debugyu.kongi.data.pet.sync

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.data.pet.PetDatabase
import com.debugyu.kongi.data.pet.dao.PetDao
import com.debugyu.kongi.data.pet.entity.GrowthMilestoneEntity
import com.debugyu.kongi.data.pet.entity.PetEntity
import com.debugyu.kongi.data.pet.entity.PetSyncStateEntity
import com.debugyu.kongi.domain.account.CloudBackupParticipant
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.CloudBackupSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Keeps Kongi in `pet.db` and in the signed-in user's cloud backup in step while
 * [CloudBackupSession] says to, from app start until the process ends.
 *
 * Kongi is one small document, so each step compares the whole of it with the device
 * ([planPetSync]) whenever either side changes, stores what the backup has better and sends what
 * the device has better. It acts only on what the server confirmed, so a device that was offline
 * does not send what it remembers over a newer backup.
 *
 * A sync holds a lock for as long as it runs, which [whileStopped] takes, so deleting the user's
 * data can wait for the sync to stop once the session closes.
 */
@Singleton
internal class PetCloudSync @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val session: CloudBackupSession,
    private val backup: PetBackup,
    private val database: PetDatabase,
    private val dao: PetDao,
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
            BackupSyncState(lastSyncedAt, isUpToDate = upToDate == userId)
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
        Timber.i("콩이 백업 동기화를 시작해요")
        var failures = 0
        while (true) {
            try {
                combine(
                    backup.observe(user),
                    dao.observePet(),
                    dao.observeMilestones(),
                ) { snapshot, pet, milestones -> Step(snapshot, pet, milestones) }
                    .conflate()
                    .collect { step ->
                        // The cached snapshot comes before the server answers, refusal or not, so
                        // only a confirmed one ends a run of failures.
                        if (step.snapshot.fromServer) {
                            step(user, step)
                            failures = 0
                        } else {
                            upToDateFor.value = user.takeIf { step.hasNothingToSend(step.plan()) }
                        }
                    }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                upToDateFor.value = null
                failures++
                Timber.w("콩이 백업을 맞추지 못해서 잠시 뒤 다시 해요 (%s)", e.javaClass.simpleName)
                delay(retryDelay(failures))
            }
        }
    }

    private suspend fun step(user: UserId, step: Step) {
        val plan = step.plan()
        upToDateFor.value = user.takeIf { step.hasNothingToSend(plan) }
        if (plan.storePet != null || plan.storeMilestones.isNotEmpty()) {
            database.useWriterConnection { connection ->
                connection.immediateTransaction {
                    plan.storePet?.let {
                        dao.upsertPet(
                            PetEntity(
                                name = it.name,
                                adoptedOn = it.adoptedOn,
                                renamedAt = it.renamedAt,
                            ),
                        )
                    }
                    dao.upsertMilestones(
                        plan.storeMilestones.map { (stage, date) ->
                            GrowthMilestoneEntity(stage, date)
                        },
                    )
                }
            }
            Timber.i(
                "백업에서 콩이를 받았어요 (콩이 %b, 성장 일지 %d개)",
                plan.storePet != null,
                plan.storeMilestones.size,
            )
        }
        plan.upload?.let { upload ->
            backup.upload(user, upload)
            Timber.i(
                "콩이를 백업에 보냈어요 (콩이 %b, 성장 일지 %d개)",
                upload.pet != null,
                upload.milestones.size,
            )
        }
        if (plan.isEmpty && !step.snapshot.hasPendingWrites) {
            dao.upsertSyncState(
                PetSyncStateEntity(user.value, clock.now().truncatedTo(ChronoUnit.MILLIS)),
            )
        }
    }

    private fun Step.plan(): PetSyncPlan = planPetSync(
        devicePet = pet?.let { PetRecord(it.name, it.adoptedOn, it.renamedAt) },
        deviceMilestones = milestones.associate { it.stage to it.reachedOn },
        backupPet = snapshot.pet,
        backupMilestones = snapshot.milestones,
    )

    /**
     * Whether the backup, as this snapshot shows it, already holds everything on the device. A
     * snapshot from the cache counts too: offline, it is what the server last confirmed plus the
     * writes still waiting, so Kongi stays up to date while nothing changes on the device.
     */
    private fun Step.hasNothingToSend(plan: PetSyncPlan): Boolean =
        plan.upload == null && !snapshot.hasPendingWrites

    private data class Step(
        val snapshot: PetBackupSnapshot,
        val pet: PetEntity?,
        val milestones: List<GrowthMilestoneEntity>,
    )

    private companion object {
        val FIRST_RETRY_DELAY: Duration = 5.seconds
        val LONGEST_RETRY_DELAY: Duration = 10.minutes
        const val MAX_DOUBLINGS = 10

        /** Doubles from [FIRST_RETRY_DELAY] with each failure in a row, up to the longest. */
        fun retryDelay(failures: Int): Duration =
            (FIRST_RETRY_DELAY * (1 shl (failures - 1).coerceAtMost(MAX_DOUBLINGS)))
                .coerceAtMost(LONGEST_RETRY_DELAY)
    }
}

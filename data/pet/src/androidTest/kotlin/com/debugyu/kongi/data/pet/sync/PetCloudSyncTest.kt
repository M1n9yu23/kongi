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

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.pet.PetDatabase
import com.debugyu.kongi.data.pet.PetUserDataParticipant
import com.debugyu.kongi.data.pet.entity.GrowthMilestoneEntity
import com.debugyu.kongi.data.pet.entity.PetEntity
import com.debugyu.kongi.data.pet.repository.RoomPetRepository
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.FakeCloudBackupSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.concurrent.atomic.AtomicInteger

/** The sync over a real in-memory `pet.db` and a fake backup, on real threads as Room runs. */
@RunWith(AndroidJUnit4::class)
internal class PetCloudSyncTest {

    private val clock = FakeAppClock(NOW, ZoneOffset.UTC)
    private val session = FakeCloudBackupSession()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var database: PetDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PetDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        // A cancelled sync may still be inside a query; closing the database under it would crash
        // the test process.
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        database.close()
    }

    @Test
    fun emptyBackup_receivesTheDevicesKongiThenRecordsTheTime() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI, BABY_ON_DEC_10)
        val backup = start(confirmed(pet = null))

        val upload = await(backup.uploads) { it.isNotEmpty() }.single()

        assertThat(upload).isEqualTo(PetUpload(DEVICE_KONGI, mapOf("Baby" to DEC_10)))
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = true) }
    }

    @Test
    fun kongiAdoptedEarlierInTheBackup_replacesTheDevicesAndMergesTheJournal() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI, BABY_ON_DEC_10)
        val backup = start(
            confirmed(pet = BACKUP_KONGI, milestones = mapOf("Baby" to DEC_3)),
        )

        await(database.petDao().observePet()) { it?.name == BACKUP_KONGI.name }
        assertThat(database.petDao().observePet().first()?.adoptedOn)
            .isEqualTo(BACKUP_KONGI.adoptedOn)
        await(database.petDao().observeMilestones()) { it.singleOrNull()?.reachedOn == DEC_3 }
        delay(SETTLE_MILLIS)
        assertThat(backup.uploads.value).isEmpty()
    }

    @Test
    fun cachedSnapshotOnly_changesNothing() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(
            PetBackupSnapshot(
                BACKUP_KONGI,
                emptyMap(),
                fromServer = false,
                hasPendingWrites = false,
            ),
        )

        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(database.petDao().observePet().first()?.name).isEqualTo(DEVICE_KONGI.name)
        assertThat(sync.observeSyncState(USER).first().lastSyncedAt).isNull()
    }

    @Test
    fun milestoneReachedLater_isSent() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(confirmed(pet = null))
        await(backup.uploads) { it.size == 1 }

        database.petDao().insertMilestonesIfAbsent(listOf(BABY_ON_DEC_10))

        val second = await(backup.uploads) { it.size == 2 }.last()
        assertThat(second).isEqualTo(PetUpload(pet = null, mapOf("Baby" to DEC_10)))
        assertThat(backup.uploads.value.first().milestones).isEqualTo(emptyMap())
    }

    @Test
    fun renamedOnTheDevice_isSentAndNotOverwrittenByTheOldName() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(confirmed(pet = DEVICE_KONGI))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        repository().rename("Bao")

        val renamed = DEVICE_KONGI.copy(name = "Bao", renamedAt = NOW.toEpochMilli())
        assertThat(await(backup.uploads) { it.isNotEmpty() }.single())
            .isEqualTo(PetUpload(renamed, emptyMap()))
        await(sync.observeSyncState(USER)) { it.isUpToDate }
        delay(SETTLE_MILLIS)
        assertThat(database.petDao().getPet()?.name).isEqualTo("Bao")
        assertThat(backup.uploads.value.size).isEqualTo(1)
    }

    @Test
    fun renamedOnAnotherDevice_isStoredAndTheNextRenameHereIsLater() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(confirmed(pet = DEVICE_KONGI))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        // The other device's clock runs an hour ahead.
        val ahead = NOW.plusSeconds(3_600).toEpochMilli()
        backup.document.value = confirmed(DEVICE_KONGI.copy(name = "Bao", renamedAt = ahead))
        await(database.petDao().observePet()) { it?.name == "Bao" }
        assertThat(backup.uploads.value).isEmpty()

        repository().rename("Tori")

        assertThat(await(backup.uploads) { it.isNotEmpty() }.single().pet)
            .isEqualTo(DEVICE_KONGI.copy(name = "Tori", renamedAt = ahead + 1))
    }

    @Test
    fun earlierKongiNeverRenamed_replacesARenamedOneAndSettles() = runBlocking<Unit> {
        adoptOnDevice(BACKUP_KONGI)
        val backup = start(confirmed(pet = DEVICE_KONGI.copy(renamedAt = 5)))

        // The document keeps the rename time the upload left out, and the device takes it over.
        await(database.petDao().observePet()) { it?.renamedAt == 5L }
        await(sync.observeSyncState(USER)) { it.isUpToDate }
        assertThat(database.petDao().getPet()?.name).isEqualTo(BACKUP_KONGI.name)
        assertThat(backup.uploads.value).containsExactly(PetUpload(BACKUP_KONGI, emptyMap()))
    }

    @Test
    fun snapshotWithWritesNotYetOnTheServer_isNotUpToDate() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(confirmed(pet = DEVICE_KONGI))
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = true) }

        backup.document.value = confirmed(pet = DEVICE_KONGI).copy(hasPendingWrites = true)

        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = false) }
    }

    @Test
    fun offlineWithNothingToSend_staysUpToDate() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(confirmed(pet = DEVICE_KONGI))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        backup.document.value = confirmed(pet = DEVICE_KONGI).copy(fromServer = false)
        delay(SETTLE_MILLIS)

        assertThat(sync.observeSyncState(USER).first())
            .isEqualTo(BackupSyncState(NOW, isUpToDate = true))
    }

    @Test
    fun milestoneReachedOffline_isNotUpToDate() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(confirmed(pet = DEVICE_KONGI))
        await(sync.observeSyncState(USER)) { it.isUpToDate }
        backup.document.value = confirmed(pet = DEVICE_KONGI).copy(fromServer = false)

        database.petDao().insertMilestonesIfAbsent(listOf(BABY_ON_DEC_10))

        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = false) }
    }

    @Test
    fun backupTurnedOff_isNoLongerUpToDate() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        start(confirmed(pet = DEVICE_KONGI))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        session.user.value = null

        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = false) }
    }

    @Test
    fun signedOut_doesNothing() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = start(confirmed(pet = null), user = null)

        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(sync.observeSyncState(USER).first()).isEqualTo(BackupSyncState.NEVER_SYNCED)
    }

    /**
     * Runs on real delays: 5 s before the first retry, so about 11 s. With each failure counted,
     * the retries come 5 s and then 10 s apart, so 11 s in the backup was asked twice; a cached
     * snapshot ending the run of failures would have kept them 5 s apart and asked three times.
     */
    @Test
    fun refusedAfterTheCachedSnapshot_waitsLongerEachTime() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI)
        val backup = RefusingPetBackup(
            PetBackupSnapshot(
                DEVICE_KONGI,
                emptyMap(),
                fromServer = false,
                hasPendingWrites = false,
            ),
        )
        sync = PetCloudSync(scope, session, backup, database, database.petDao(), clock)
        sync.initialize()
        session.user.value = USER

        delay(BEFORE_THIRD_ATTEMPT_MILLIS)

        assertThat(backup.attempts.get()).isEqualTo(2)
    }

    @Test
    fun deleteBackup_waitsForTheSyncToStopThenDeletes() = runBlocking<Unit> {
        val backup = start(confirmed(pet = BACKUP_KONGI))
        await(database.petDao().observePet()) { it != null }

        val deletion = async(Dispatchers.Default) { sync.deleteBackup(USER) }
        delay(SETTLE_MILLIS)
        assertThat(deletion.isCompleted).isFalse()
        session.user.value = null

        assertThat(
            withTimeout(TIMEOUT_MILLIS) {
                deletion.await()
            },
        ).isEqualTo(Outcome.Success(Unit))
        assertThat(backup.deletedUsers.value).containsExactly(USER)
    }

    @Test
    fun clearUserData_emptiesEveryTable() = runBlocking<Unit> {
        adoptOnDevice(DEVICE_KONGI, BABY_ON_DEC_10)
        start(confirmed(pet = null))
        await(sync.observeSyncState(USER)) { it.lastSyncedAt != null }
        session.user.value = null

        val outcome = PetUserDataParticipant(sync, database.petDao()).clearUserData()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        for (table in listOf("pet", "growth_milestones", "sync_state")) {
            assertThat(rowCount(table), table).isEqualTo(0)
        }
    }

    private lateinit var sync: PetCloudSync

    private fun repository() = RoomPetRepository(database, database.petDao(), clock)

    private fun rowCount(table: String): Int =
        database.query("SELECT COUNT(*) FROM $table", null).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    private fun start(initial: PetBackupSnapshot, user: UserId? = USER): FakePetBackup {
        val backup = FakePetBackup(initial)
        sync = PetCloudSync(scope, session, backup, database, database.petDao(), clock)
        sync.initialize()
        session.user.value = user
        return backup
    }

    private suspend fun adoptOnDevice(kongi: PetRecord, vararg milestones: GrowthMilestoneEntity) {
        database.petDao().upsertPet(PetEntity(name = kongi.name, adoptedOn = kongi.adoptedOn))
        database.petDao().insertMilestonesIfAbsent(milestones.toList())
    }

    private fun confirmed(pet: PetRecord?, milestones: Map<String, LocalDate> = emptyMap()) =
        PetBackupSnapshot(pet, milestones, fromServer = true, hasPendingWrites = false)

    private suspend fun <T> await(flow: Flow<T>, condition: (T) -> Boolean): T =
        withTimeout(TIMEOUT_MILLIS) { flow.first(condition) }

    private companion object {
        val USER = UserId("user-1")
        val NOW: Instant = Instant.parse("2026-12-14T05:00:00Z")
        val DEC_3: LocalDate = LocalDate.of(2026, 12, 3)
        val DEC_10: LocalDate = LocalDate.of(2026, 12, 10)
        val BACKUP_KONGI = PetRecord("Kongi", LocalDate.of(2026, 12, 1))
        val DEVICE_KONGI = PetRecord("Mochi", LocalDate.of(2026, 12, 9))
        val BABY_ON_DEC_10 = GrowthMilestoneEntity("Baby", DEC_10)

        const val TIMEOUT_MILLIS = 5_000L

        /** Long enough for the sync to have acted, had it been going to. */
        const val SETTLE_MILLIS = 500L

        /** After the second attempt (at 5 s), before a third at 15 s, or at 10 s if not backing off. */
        const val BEFORE_THIRD_ATTEMPT_MILLIS = 11_000L
    }
}

/**
 * A [PetBackup] whose server refuses every listen, as it does when App Check rejects the app:
 * each subscription gets the cached [snapshot] first and fails a moment later, once the server
 * answers. [attempts] counts them.
 */
private class RefusingPetBackup(private val snapshot: PetBackupSnapshot) : PetBackup {

    val attempts = AtomicInteger()

    override fun observe(userId: UserId): Flow<PetBackupSnapshot> = flow {
        attempts.incrementAndGet()
        emit(snapshot)
        delay(SERVER_ANSWER_MILLIS)
        throw IllegalStateException()
    }

    override suspend fun upload(userId: UserId, upload: PetUpload) = Unit

    override suspend fun delete(userId: UserId): EmptyOutcome<AccountError> = Outcome.Success(Unit)

    private companion object {
        const val SERVER_ANSWER_MILLIS = 200L
    }
}

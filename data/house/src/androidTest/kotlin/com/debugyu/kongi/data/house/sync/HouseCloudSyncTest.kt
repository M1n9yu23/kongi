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

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactly
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isGreaterThan
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.house.HouseDatabase
import com.debugyu.kongi.data.house.HouseUserDataParticipant
import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.mapper.toEntity
import com.debugyu.kongi.data.house.repository.RoomHouseRepository
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.FakeCloudBackupSession
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.ZoneOffset

/**
 * The sync over a real in-memory `house.db`. It runs on real time: what the device sends leaves two
 * seconds after the change.
 */
@RunWith(AndroidJUnit4::class)
internal class HouseCloudSyncTest {

    private val clock = FakeAppClock(NOW, ZoneOffset.UTC)
    private val session = FakeCloudBackupSession()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var database: HouseDatabase
    private lateinit var repository: RoomHouseRepository
    private lateinit var sync: HouseCloudSync

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, HouseDatabase::class.java).build()
        repository = RoomHouseRepository(database, database.houseDao(), clock)
    }

    @After
    fun tearDown() {
        // A cancelled sync may still be inside a query; closing the database under it would crash
        // the test process.
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        database.close()
    }

    @Test
    fun emptyBackup_receivesTheWholeHouseThenRecordsTheTime() = runBlocking<Unit> {
        arrangeEverything()
        val backup = start(confirmed())

        val upload = await(backup.uploads) { it.isNotEmpty() }.single()

        assertThat(upload.cabin).isEqualTo(Cabin.Default.toEntity(NOW.toEpochMilli()))
        assertThat(upload.yard).isEqualTo(Yard.Default.toEntity(NOW.toEpochMilli()))
        assertThat(upload.ambience).isEqualTo(Ambience.Default.toEntity(NOW.toEpochMilli()))
        assertThat(upload.ownedItems).containsExactly(SOFA)
        assertThat(upload.givenSnacks.map { it.snack }).containsExactly("IcePop")
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = true) }
    }

    @Test
    fun newPhoneArrangedBeforeSigningIn_getsTheHouseOfTheBackup() = runBlocking<Unit> {
        repository.saveCabin(Cabin.Default.copy(wallpaper = CabinWallpaper.WoodPanels))
        val old = Cabin.Default.copy(furniture = emptyList()).toEntity(updatedAt = LONG_AGO)
        val backup = start(
            confirmed(HouseRows(old, null, NEWER_AIR, listOf(SOFA, PIANO), listOf(ICE_POP))),
        )

        await(sync.observeSyncState(USER)) { it.isUpToDate }

        val dao = database.houseDao()
        assertThat(dao.getCabin()).isEqualTo(old)
        assertThat(dao.getAmbience()).isEqualTo(NEWER_AIR)
        assertThat(dao.getOwnedItems()).containsExactlyInAnyOrder(SOFA, PIANO)
        assertThat(dao.getGivenSnacks()).containsExactly(ICE_POP)
        assertThat(repository.observeSpentLeafCount().first())
            .isEqualTo(SOFA.leavesSpent + PIANO.leavesSpent + ICE_POP.leavesSpent)
        delay(SETTLE_MILLIS)
        assertThat(backup.uploads.value).isEmpty()
    }

    @Test
    fun changesMadeOneAfterAnother_goOutTogether() = runBlocking<Unit> {
        val backup = start(confirmed())
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        for (wallpaper in CabinWallpaper.entries) {
            repository.saveCabin(Cabin.Default.copy(wallpaper = wallpaper))
        }
        repository.bringHome(Furniture.Sofa, earnedLeaves = 100)

        val upload = await(backup.uploads) { it.isNotEmpty() }.single()
        assertThat(upload.cabin?.wallpaper).isEqualTo(CabinWallpaper.entries.last().name)
        assertThat(upload.ownedItems).containsExactly(SOFA)
        delay(SETTLE_MILLIS)
        assertThat(backup.uploads.value.size).isEqualTo(1)
    }

    @Test
    fun laterChangeOnAnotherDevice_isTakenAndTheNextOneHereWinsAgain() = runBlocking<Unit> {
        repository.saveCabin(Cabin.Default)
        val backup = start(confirmed())
        await(sync.observeSyncState(USER)) { it.isUpToDate }
        val theirs = Cabin.Default.copy(furniture = emptyList())
            .toEntity(updatedAt = NOW.toEpochMilli() + 60_000)

        backup.house.value =
            backup.house.value.copy(cabin = BackupArrangement(theirs.updatedAt, theirs))
        await(database.houseDao().observeCabin()) { it == theirs }
        repository.saveCabin(Cabin.Default)

        val sent = await(backup.uploads) { it.size == 2 }.last().cabin
        assertThat(sent?.updatedAt ?: 0).isGreaterThan(theirs.updatedAt)
    }

    @Test
    fun laterChangeOnAnotherDeviceWhileGathering_isNotOverwritten() = runBlocking<Unit> {
        val backup = start(confirmed())
        await(sync.observeSyncState(USER)) { it.isUpToDate }
        val theirs = Cabin.Default.copy(furniture = emptyList())
            .toEntity(updatedAt = NOW.toEpochMilli() + 60_000)

        repository.saveCabin(Cabin.Default)
        delay(SHORT_SETTLE_MILLIS)
        backup.house.value =
            backup.house.value.copy(cabin = BackupArrangement(theirs.updatedAt, theirs))
        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(database.houseDao().getCabin()).isEqualTo(theirs)
    }

    @Test
    fun giftOnAnotherDevice_givesTheLeavesBack() = runBlocking<Unit> {
        repository.bringHome(Furniture.Sofa, earnedLeaves = 100)
        val backup = start(confirmed())
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        backup.house.value =
            backup.house.value.copy(ownedItems = listOf(SOFA.copy(leavesSpent = 0)))

        await(repository.observeSpentLeafCount()) { it == 0 }
    }

    @Test
    fun cachedSnapshotOnly_changesNothing() = runBlocking<Unit> {
        repository.saveCabin(Cabin.Default)
        val backup = start(
            confirmed(HouseRows(ownedItems = listOf(SOFA))).copy(fromServer = false),
        )

        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(database.houseDao().getOwnedItems()).isEmpty()
        assertThat(sync.observeSyncState(USER).first()).isEqualTo(BackupSyncState.NEVER_SYNCED)
    }

    @Test
    fun offline_isUpToDateUntilSomethingChanges() = runBlocking<Unit> {
        repository.saveCabin(Cabin.Default)
        val backup = start(confirmed())
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        backup.house.value = backup.house.value.copy(fromServer = false)
        delay(SHORT_SETTLE_MILLIS)
        assertThat(sync.observeSyncState(USER).first())
            .isEqualTo(BackupSyncState(NOW, isUpToDate = true))

        repository.giveSnack(Snack.IcePop, earnedLeaves = 100)
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = false) }
    }

    @Test
    fun refusedUpload_isSentAgainLater() = runBlocking<Unit> {
        repository.saveCabin(Cabin.Default)
        val backup = start(confirmed()) { refusals = 1 }

        val uploads = withTimeout(RETRY_TIMEOUT_MILLIS) { backup.uploads.first { it.size == 2 } }

        assertThat(uploads[1]).isEqualTo(uploads[0])
        await(sync.observeSyncState(USER)) { it.isUpToDate }
    }

    @Test
    fun signedOut_doesNothing() = runBlocking<Unit> {
        repository.saveCabin(Cabin.Default)
        val backup = start(confirmed(), user = null)

        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(sync.observeSyncState(USER).first()).isEqualTo(BackupSyncState.NEVER_SYNCED)
    }

    @Test
    fun deleteBackup_waitsForTheSyncToStopThenDeletes() = runBlocking<Unit> {
        val backup = start(confirmed(HouseRows(ownedItems = listOf(SOFA))))
        await(database.houseDao().observeOwnedItems()) { it.isNotEmpty() }

        val deletion = async(Dispatchers.Default) { sync.deleteBackup(USER) }
        delay(SHORT_SETTLE_MILLIS)
        assertThat(deletion.isCompleted).isFalse()
        session.user.value = null

        assertThat(withTimeout(TIMEOUT_MILLIS) { deletion.await() })
            .isEqualTo(Outcome.Success(Unit))
        assertThat(backup.deletedUsers.value).containsExactly(USER)
    }

    @Test
    fun clearUserData_emptiesEveryTable() = runBlocking<Unit> {
        arrangeEverything()
        start(confirmed())
        await(sync.observeSyncState(USER)) { it.isUpToDate }
        session.user.value = null
        val tables = tables()
        assertThat(tables).contains("sync_state")

        val outcome = HouseUserDataParticipant(sync, database.houseDao()).clearUserData()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        for (table in tables) assertThat(rowCount(table), table).isEqualTo(0)
    }

    private suspend fun arrangeEverything() {
        repository.saveCabin(Cabin.Default)
        repository.saveYard(Yard.Default)
        repository.saveAmbience(Ambience.Default)
        repository.bringHome(Furniture.Sofa, earnedLeaves = 100)
        repository.giveSnack(Snack.IcePop, earnedLeaves = 100)
    }

    private fun start(
        initial: HouseBackupSnapshot,
        user: UserId? = USER,
        prepare: FakeHouseBackup.() -> Unit = {},
    ): FakeHouseBackup {
        val backup = FakeHouseBackup(initial).apply(prepare)
        sync = HouseCloudSync(scope, session, backup, database, database.houseDao(), clock)
        sync.initialize()
        session.user.value = user
        return backup
    }

    private fun confirmed(rows: HouseRows = HouseRows()) = HouseBackupSnapshot(
        cabin = rows.cabin?.let { BackupArrangement(it.updatedAt, it) },
        yard = rows.yard?.let { BackupArrangement(it.updatedAt, it) },
        ambience = rows.ambience?.let { BackupArrangement(it.updatedAt, it) },
        ownedItems = rows.ownedItems,
        givenSnacks = rows.givenSnacks,
        fromServer = true,
        hasPendingWrites = false,
    )

    /** Every table the app made, so one added later and forgotten in the deletion fails here. */
    private fun tables(): List<String> = database.query(
        "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' " +
            "AND name NOT IN ('android_metadata', 'room_master_table')",
        null,
    ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }

    private fun rowCount(table: String): Int =
        database.query("SELECT COUNT(*) FROM $table", null).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    private suspend fun <T> await(flow: Flow<T>, condition: (T) -> Boolean): T =
        withTimeout(TIMEOUT_MILLIS) { flow.first(condition) }

    private companion object {
        val USER = UserId("user-1")
        val NOW: Instant = Instant.parse("2026-12-27T05:00:00Z")
        const val LONG_AGO = 1_000L
        val SOFA = OwnedItemEntity("furniture", "Sofa", Furniture.Sofa.price)

        /** Things and air only a newer version of the app knows. */
        val PIANO = OwnedItemEntity("furniture", "Piano", 80)
        val NEWER_AIR = AmbienceEntity(effects = "Aurora", strength = "Wild", updatedAt = LONG_AGO)
        val ICE_POP = GivenSnackEntity("id-1", "IcePop", 3)

        const val TIMEOUT_MILLIS = 8_000L

        /** Two seconds of gathering, five before the retry and two of gathering again. */
        const val RETRY_TIMEOUT_MILLIS = 15_000L

        /** Longer than the sync gathers changes, so anything it was going to send is sent. */
        const val SETTLE_MILLIS = 3_000L

        /** Long enough for the sync to have taken in what it was given. */
        const val SHORT_SETTLE_MILLIS = 500L
    }
}

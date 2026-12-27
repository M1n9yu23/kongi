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

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.postcard.PostcardDatabase
import com.debugyu.kongi.data.postcard.PostcardUserDataParticipant
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import com.debugyu.kongi.data.postcard.mapper.toPostcard
import com.debugyu.kongi.data.postcard.repository.RoomPostcardRepository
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
import kotlinx.coroutines.flow.update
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

/**
 * The sync over a real in-memory `postcard.db`. It runs on real time: what the device sends leaves
 * two seconds after the change.
 */
@RunWith(AndroidJUnit4::class)
internal class PostcardCloudSyncTest {

    private val session = FakeCloudBackupSession()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var database: PostcardDatabase
    private lateinit var repository: RoomPostcardRepository
    private lateinit var sync: PostcardCloudSync

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PostcardDatabase::class.java).build()
        repository = RoomPostcardRepository(database.postcardDao())
    }

    @After
    fun tearDown() {
        // A cancelled sync may still be inside a query; closing the database under it would crash
        // the test process.
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        database.close()
    }

    @Test
    fun emptyBackup_receivesThePostcardsThenRecordsTheTime() = runBlocking<Unit> {
        deliver(FIRST)
        deliver(SECOND)
        repository.markRead(setOf(FIRST.firstDay))
        val backup = start(confirmed())

        val upload = await(backup.uploads) { it.isNotEmpty() }.single()

        assertThat(upload.cards).containsExactly(SECOND, FIRST.copy(isRead = true))
        assertThat(upload.readDays).isEqualTo(setOf(FIRST.firstDay))
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = true) }
    }

    @Test
    fun newPhone_getsThePostcardsAndSendsNothing() = runBlocking<Unit> {
        val backup = start(confirmed(FIRST, FROM_THE_MOON, read = setOf(FIRST.firstDay)))

        await(sync.observeSyncState(USER)) { it.isUpToDate }

        assertThat(stored()).containsExactly(FROM_THE_MOON, FIRST.copy(isRead = true))
        delay(SETTLE_MILLIS)
        assertThat(backup.uploads.value).isEmpty()
    }

    @Test
    fun readOneAfterAnother_goesOutTogether() = runBlocking<Unit> {
        deliver(FIRST)
        deliver(SECOND)
        val backup = start(confirmed(FIRST, SECOND))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        repository.markRead(setOf(FIRST.firstDay))
        repository.markRead(setOf(SECOND.firstDay))

        val upload = await(backup.uploads) { it.isNotEmpty() }.single()
        assertThat(upload)
            .isEqualTo(PostcardUpload(readDays = setOf(FIRST.firstDay, SECOND.firstDay)))
        delay(SETTLE_MILLIS)
        assertThat(backup.uploads.value.size).isEqualTo(1)
    }

    @Test
    fun readOnAnotherDevice_becomesReadHere() = runBlocking<Unit> {
        deliver(FIRST)
        val backup = start(confirmed(FIRST))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        backup.postcards.update { it.copy(readDays = setOf(FIRST.firstDay)) }

        await(database.postcardDao().observePostcards()) { it == listOf(FIRST.copy(isRead = true)) }
        assertThat(backup.uploads.value).isEmpty()
    }

    @Test
    fun anotherDeviceSentTheWeekFirst_refusedThenTakesTheirs() = runBlocking<Unit> {
        val theirs = FIRST.copy(place = "RiceFields")
        deliver(FIRST)
        val backup = start(confirmed()) {
            onUpload = {
                onUpload = {}
                postcards.update { it.copy(cards = mapOf(theirs.firstDay to theirs)) }
                error("refused")
            }
        }

        withTimeout(RETRY_TIMEOUT_MILLIS) {
            sync.observeSyncState(USER).first { it.isUpToDate }
        }

        assertThat(stored()).containsExactly(theirs)
        assertThat(backup.uploads.value.size).isEqualTo(1)
    }

    @Test
    fun cachedSnapshotOnly_changesNothing() = runBlocking<Unit> {
        deliver(FIRST)
        val backup = start(confirmed(SECOND).copy(fromServer = false))

        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(stored()).containsExactly(FIRST)
        assertThat(sync.observeSyncState(USER).first()).isEqualTo(BackupSyncState.NEVER_SYNCED)
    }

    @Test
    fun offline_isUpToDateUntilAPostcardArrives() = runBlocking<Unit> {
        val backup = start(confirmed(FIRST))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        backup.postcards.update { it.copy(fromServer = false) }
        delay(SHORT_SETTLE_MILLIS)
        assertThat(sync.observeSyncState(USER).first())
            .isEqualTo(BackupSyncState(NOW, isUpToDate = true))

        deliver(SECOND)
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = false) }
    }

    @Test
    fun signedOut_doesNothing() = runBlocking<Unit> {
        deliver(FIRST)
        val backup = start(confirmed(), user = null)

        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(sync.observeSyncState(USER).first()).isEqualTo(BackupSyncState.NEVER_SYNCED)
    }

    @Test
    fun deleteBackup_waitsForTheSyncToStopThenDeletes() = runBlocking<Unit> {
        val backup = start(confirmed(FIRST))
        await(sync.observeSyncState(USER)) { it.isUpToDate }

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
        start(confirmed(FIRST))
        await(sync.observeSyncState(USER)) { it.isUpToDate }
        session.user.value = null
        val tables = tables()
        assertThat(tables).contains("sync_state")

        val outcome = PostcardUserDataParticipant(sync, database.postcardDao()).clearUserData()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        for (table in tables) assertThat(rowCount(table), table).isEqualTo(0)
    }

    private suspend fun deliver(postcard: PostcardEntity) {
        repository.addPostcard(postcard.toPostcard())
    }

    private suspend fun stored(): List<PostcardEntity> = database.postcardDao().getPostcards()

    private fun start(
        initial: PostcardBackupSnapshot,
        user: UserId? = USER,
        prepare: FakePostcardBackup.() -> Unit = {},
    ): FakePostcardBackup {
        val backup = FakePostcardBackup(initial).apply(prepare)
        val clock = FakeAppClock(NOW, ZoneOffset.UTC)
        sync = PostcardCloudSync(scope, session, backup, database, database.postcardDao(), clock)
        sync.initialize()
        session.user.value = user
        return backup
    }

    private fun confirmed(vararg cards: PostcardEntity, read: Set<LocalDate> = emptySet()) =
        PostcardBackupSnapshot(
            cards = cards.associateBy { it.firstDay },
            readDays = read,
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
        val NOW: Instant = Instant.parse("2026-12-28T05:00:00Z")
        val FIRST = PostcardEntity(
            firstDay = LocalDate.of(2026, 12, 14),
            place = "SnowyVillage",
            stage = "Little",
            keptHabits = """[{"name":"Read","icon":"BOOK","days":5}]""",
            opensBackdrop = true,
            returnedLeaves = 0,
            isRead = false,
        )
        val SECOND = FIRST.copy(firstDay = LocalDate.of(2026, 12, 21), opensBackdrop = false)

        /** From a place only a newer version of the app knows. */
        val FROM_THE_MOON = FIRST.copy(firstDay = LocalDate.of(2027, 1, 4), place = "Moon")

        const val TIMEOUT_MILLIS = 8_000L

        /** Two seconds of gathering, five before the retry. */
        const val RETRY_TIMEOUT_MILLIS = 15_000L

        /** Longer than the sync gathers changes, so anything it was going to send is sent. */
        const val SETTLE_MILLIS = 3_000L

        /** Long enough for the sync to have taken in what it was given. */
        const val SHORT_SETTLE_MILLIS = 500L
    }
}

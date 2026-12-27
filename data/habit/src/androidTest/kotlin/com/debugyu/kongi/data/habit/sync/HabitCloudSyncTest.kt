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

package com.debugyu.kongi.data.habit.sync

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotEmpty
import assertk.assertions.isNull
import assertk.assertions.single
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.getOrNull
import com.debugyu.kongi.data.habit.HabitDatabase
import com.debugyu.kongi.data.habit.HabitUserDataParticipant
import com.debugyu.kongi.data.habit.repository.RoomHabitRepository
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.FakeCloudBackupSession
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitReminderScheduler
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * The sync over a real in-memory `habit.db` and a fake backup. It runs on real threads, as Room
 * does, so each test waits for the state it expects rather than for virtual time.
 */
@RunWith(AndroidJUnit4::class)
internal class HabitCloudSyncTest {

    private val clock = FakeAppClock(NOW, ZoneOffset.UTC)
    private val session = FakeCloudBackupSession()
    private val backup = FakeHabitBackup()
    private val reminders = FakeHabitReminderScheduler()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var database: HabitDatabase
    private lateinit var repository: RoomHabitRepository
    private lateinit var sync: HabitCloudSync

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, HabitDatabase::class.java).build()
        repository = RoomHabitRepository(database, database.habitDao(), clock)
        sync = HabitCloudSync(
            scope,
            session,
            backup,
            database,
            database.habitSyncDao(),
            reminders,
            clock,
        )
        sync.initialize()
    }

    @After
    fun tearDown() {
        // A cancelled sync may still be inside a query; closing the database under it would crash
        // the test process.
        runBlocking { scope.coroutineContext.job.cancelAndJoin() }
        database.close()
    }

    @Test
    fun firstSync_sendsEveryHabitAndDayThenRecordsTheTime() = runBlocking<Unit> {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)

        signInAndCatchUp()

        val upload = awaitUploads(1).single()
        val sent = (upload.change as HabitChange.Saved).habit
        assertThat(sent.name).isEqualTo("Read")
        assertThat(upload.days).containsExactly(DayRecord(TODAY, 1, 1, NOW))
        assertThat(upload.leaves).isEqualTo(setOf(TODAY))
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = true) }
        assertThat(database.habitSyncDao().getPendingHabits()).isEmpty()
        assertThat(database.habitSyncDao().getPendingCheckIns()).isEmpty()
        assertThat(database.habitSyncDao().getPendingLeaves()).isEmpty()
    }

    @Test
    fun anotherUser_isSentWhatTheFirstOnesBackupAlreadyHad() = runBlocking<Unit> {
        val habit = sendOneHabit()
        repository.checkIn(habit.id, TODAY)
        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        session.user.value = null

        signInAndCatchUp(user = OTHER_USER)

        val upload = awaitUploads(3).last()
        assertThat((upload.change as HabitChange.Saved).habit.name).isEqualTo("Read")
        assertThat(upload.days).containsExactly(DayRecord(TODAY, 1, 1, NOW))
        assertThat(upload.leaves).isEqualTo(setOf(TODAY))
        await(sync.observeSyncState(OTHER_USER)) { it.isUpToDate }
    }

    @Test
    fun anotherUser_keepsTheNewerHabitOfTheirBackup() = runBlocking<Unit> {
        val habit = sendOneHabit()
        session.user.value = null

        // Before the sign-in, so that the sync never sees the first user's snapshot.
        backup.emit(snapshot(document(record("Read more"), syncId = syncIdOf(habit), at = LATER)))
        session.user.value = OTHER_USER

        await(repository.observeHabits()) { it.single().name == "Read more" }
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        assertThat(backup.uploads.value.size).isEqualTo(1)
    }

    @Test
    fun sameUserAgain_isNotSentWhatTheirBackupHas() = runBlocking<Unit> {
        sendOneHabit()
        session.user.value = null

        signInAndCatchUp()
        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value.size).isEqualTo(1)
    }

    @Test
    fun cachedSnapshotOnly_sendsNothing() = runBlocking<Unit> {
        repository.addHabit(draft(), TODAY)

        session.user.value = USER
        backup.emit(HabitBackupSnapshot(emptyList(), fromServer = false, newestServerTime = null))
        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
        assertThat(sync.observeSyncState(USER).first()).isEqualTo(BackupSyncState.NEVER_SYNCED)
    }

    @Test
    fun signedOut_sendsNothing() = runBlocking<Unit> {
        repository.addHabit(draft(), TODAY)

        backup.emit(HabitBackupSnapshot(emptyList(), fromServer = true, newestServerTime = null))
        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value).isEmpty()
    }

    @Test
    fun newHabitInTheBackup_isStoredWithItsDaysAndReminderAndMovesTheCursor() = runBlocking<Unit> {
        signInAndCatchUp(
            document(record(reminderTimes = listOf(LocalTime.of(7, 0))), days = listOf(DAY)),
            newestServerTime = SERVER_TIME,
        )

        val habit = await(repository.observeHabits()) { it.isNotEmpty() }.single()
        assertThat(habit.name).isEqualTo("Read")
        assertThat(repository.observeCheckIns(habit.id).first().single().count).isEqualTo(2)
        assertThat(reminders.scheduled).isEqualTo(mapOf(habit.id to listOf(LocalTime.of(7, 0))))
        assertThat(database.habitSyncDao().getServerCursor(USER.value)).isEqualTo(SERVER_TIME)
        assertThat(backup.uploads.value).isEmpty()
    }

    @Test
    fun habitsFromTheBackup_takeTheirPlaceInTheOrderTheyWereMadeIn() = runBlocking<Unit> {
        repository.addHabit(draft(name = "Mine"), TODAY)

        // The backup lists documents by when they were last written, not by when the habits were
        // made: a habit checked off today comes after one that was not.
        signInAndCatchUp(
            document(record(name = "Tea", createdAt = LATER), syncId = "a-made-last"),
            document(record(name = "Read", createdAt = EARLIER), syncId = "b-made-first"),
        )

        val habits = await(repository.observeHabits()) { it.size == 3 }
        assertThat(habits.map { it.name }).containsExactly("Read", "Mine", "Tea")
    }

    @Test
    fun habitMovedOnAnotherDevice_movesHereToo() = runBlocking<Unit> {
        val first = sendOneHabit()
        clock.instant = LATER
        repository.addHabit(draft(name = "Tea"), TODAY)
        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }

        val moved = record().copy(position = LATER.toEpochMilli() + 1)
        backup.emit(snapshot(document(moved, syncId = syncIdOf(first), at = LATER)))

        val habits = await(repository.observeHabits()) { it.first().id != first.id }
        assertThat(habits.map { it.name }).containsExactly("Tea", "Read")
    }

    @Test
    fun habitMovedOnTheDevice_isSentWithItsPosition() = runBlocking<Unit> {
        val first = sendOneHabit()
        clock.instant = LATER
        val second = repository.addHabit(draft(name = "Tea"), TODAY).requireValue()
        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }

        repository.moveHabit(second.id, after = null)

        val sent = (awaitUploads(3).last().change as HabitChange.Saved).habit
        val stored = checkNotNull(database.habitDao().getHabit(second.id.value))
        assertThat(sent.name).isEqualTo("Tea")
        assertThat(sent.position).isEqualTo(stored.position)
        assertThat(repository.observeHabits().first().map { it.id })
            .containsExactly(second.id, first.id)
    }

    @Test
    fun changesInQuickSuccession_areAllSent() = runBlocking<Unit> {
        val first = sendOneHabit()
        repository.addHabit(draft(name = "Tea"), TODAY)

        // Each change comes as soon as the one before is stored, so the sync may see the number of
        // waiting rows go from one to one without the zero in between.
        repeat(QUICK_CHANGES) { i ->
            await(database.habitSyncDao().observePendingCount()) { it == 0 }
            repository.setArchived(first.id, archived = i % 2 == 0)
        }

        await(database.habitSyncDao().observePendingCount()) { it == 0 }
    }

    @Test
    fun newerEditInTheBackup_replacesTheDevicesHabit() = runBlocking<Unit> {
        val habit = sendOneHabit()

        backup.emit(snapshot(document(record(name = "Tea"), syncId = syncIdOf(habit), at = LATER)))

        await(repository.observeHabit(habit.id)) { it?.name == "Tea" }
        assertThat(database.habitSyncDao().getPendingHabits()).isEmpty()
    }

    @Test
    fun olderEditInTheBackup_keepsTheDevicesHabitAndSendsIt() = runBlocking<Unit> {
        val habit = sendOneHabit()
        clock.instant = LATER
        repository.updateHabit(habit.id, draft(name = "Mine"), TODAY)
        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }

        backup.emit(snapshot(document(record(name = "Old"), syncId = syncIdOf(habit), at = NOW)))
        delay(SETTLE_MILLIS)

        assertThat(repository.observeHabit(habit.id).first()?.name).isEqualTo("Mine")
        val last = awaitUploads(3).last().change as HabitChange.Saved
        assertThat(last.habit.name).isEqualTo("Mine")
    }

    @Test
    fun deletionInTheBackup_deletesTheHabitItsDaysAndReminder() = runBlocking<Unit> {
        val habit = sendOneHabit(reminderTimes = listOf(LocalTime.of(7, 0)))
        reminders.schedule(habit)
        val syncId = syncIdOf(habit)

        backup.emit(snapshot(deletionMark(syncId, at = LATER)))

        await(repository.observeHabits()) { it.isEmpty() }
        assertThat(reminders.scheduled).isEqualTo(emptyMap())
        assertThat(database.habitSyncDao().getHabitBySyncId(syncId)).isNull()
    }

    @Test
    fun deletionOnTheDevice_isSentAsAMarkThenForgotten() = runBlocking<Unit> {
        val habit = sendOneHabit()
        val syncId = syncIdOf(habit)
        clock.instant = LATER

        repository.deleteHabit(habit.id)

        val upload = awaitUploads(2).last()
        assertThat(upload.change).isEqualTo(HabitChange.Deleted(LATER))
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        assertThat(database.habitSyncDao().getHabitBySyncId(syncId)).isNull()
    }

    @Test
    fun undoOnTheDevice_isSentAsAZeroDayThenForgotten() = runBlocking<Unit> {
        val habit = sendOneHabit()
        repository.checkIn(habit.id, TODAY)
        awaitUploads(2)
        clock.instant = LATER

        repository.undoCheckIn(habit.id, TODAY)

        assertThat(awaitUploads(3).last().days).containsExactly(DayRecord(TODAY, 0, 1, LATER))
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        assertThat(database.habitSyncDao().getCheckIn(habit.id.value, TODAY)).isNull()
    }

    @Test
    fun ownUndoComingBackFromTheBackup_leavesTheDayForgotten() = runBlocking<Unit> {
        val habit = sendOneHabit()
        repository.checkIn(habit.id, TODAY)
        awaitUploads(2)
        clock.instant = LATER
        repository.undoCheckIn(habit.id, TODAY)
        val sent = awaitUploads(3).last().days.single()
        await(database.habitSyncDao().observePendingCount()) { it == 0 }

        val document =
            document(record(), syncIdOf(habit), NOW, days = listOf(sent), leaves = setOf(TODAY))
        backup.emit(snapshot(document))
        delay(SETTLE_MILLIS)

        assertThat(database.habitSyncDao().getCheckIn(habit.id.value, TODAY)).isNull()
        assertThat(database.habitSyncDao().getPendingCheckIns()).isEmpty()
        assertThat(backup.uploads.value.size).isEqualTo(3)
    }

    @Test
    fun newerUndoInTheBackup_removesTheDevicesDay() = runBlocking<Unit> {
        val habit = sendOneHabit()
        repository.checkIn(habit.id, TODAY)
        awaitUploads(2)
        val undone = DayRecord(TODAY, count = 0, target = 1, updatedAt = LATER)

        backup.emit(snapshot(document(record(), syncIdOf(habit), NOW, days = listOf(undone))))

        await(repository.observeCheckIns(habit.id)) { it.isEmpty() }
        assertThat(database.habitSyncDao().getCheckIn(habit.id.value, TODAY)).isNull()
    }

    @Test
    fun filledDayFromTheBackup_earnsItsLeafAndKeepsItOnceUndoneOrDeleted() = runBlocking<Unit> {
        signInAndCatchUp(document(record(), days = listOf(DAY)))
        await(repository.observeEarnedLeafCount()) { it == 1 }
        val undone = DAY.copy(count = 0, updatedAt = LATER)

        backup.emit(snapshot(document(record(), days = listOf(undone))))
        await(repository.observeCheckIns(TODAY, TODAY)) { it.isEmpty() }
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)

        backup.emit(snapshot(deletionMark("backup-habit", at = LATER)))
        await(repository.observeHabits()) { it.isEmpty() }
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
    }

    @Test
    fun dayFilledOnBothDevices_earnsOneLeaf() = runBlocking<Unit> {
        val habit = sendOneHabit()
        repository.checkIn(habit.id, TODAY)
        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        val theirs = DayRecord(TODAY, count = 1, target = 1, updatedAt = LATER)
        val yesterday = theirs.copy(date = YESTERDAY)

        backup.emit(
            snapshot(document(record(), syncIdOf(habit), NOW, days = listOf(theirs, yesterday))),
        )

        await(repository.observeCheckIns(habit.id)) { it.size == 2 }
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(2)
    }

    @Test
    fun leavesInTheBackup_areEarnedHereToo() = runBlocking<Unit> {
        val undone = DAY.copy(count = 0)
        signInAndCatchUp(
            document(record(), days = listOf(undone), leaves = setOf(TODAY)),
            deletionMark("deleted-habit", at = NOW, leaves = setOf(TODAY, YESTERDAY)),
        )

        await(repository.observeEarnedLeafCount()) { it == 3 }
        delay(SETTLE_MILLIS)

        assertThat(repository.observeCheckIns(TODAY, TODAY).first()).isEmpty()
        assertThat(backup.uploads.value).isEmpty()
    }

    @Test
    fun filledDayInADocumentWithoutLeaves_earnsItsLeafAndSendsIt() = runBlocking<Unit> {
        signInAndCatchUp(document(record(), days = listOf(DAY), leaves = emptySet()))

        val upload = awaitUploads(1).single()

        assertThat(upload)
            .isEqualTo(HabitUpload("backup-habit", change = null, emptyList(), setOf(TODAY)))
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
    }

    @Test
    fun leavesOfADeletedHabit_areSentWithTheDeletion() = runBlocking<Unit> {
        val habit = sendOneHabit()
        repository.checkIn(habit.id, YESTERDAY)
        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        clock.instant = LATER

        repository.deleteHabit(habit.id)

        val upload = awaitUploads(3).last()
        assertThat(upload.change).isEqualTo(HabitChange.Deleted(LATER))
        assertThat(upload.leaves).isEqualTo(setOf(YESTERDAY))
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
    }

    @Test
    fun deletionThatDroppedALeaf_getsItBack() = runBlocking<Unit> {
        val habit = sendOneHabit()
        val syncId = syncIdOf(habit)
        repository.checkIn(habit.id, TODAY)
        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }

        backup.emit(snapshot(deletionMark(syncId, at = LATER, leaves = setOf(YESTERDAY))))

        assertThat(awaitUploads(3).last())
            .isEqualTo(HabitUpload(syncId, change = null, emptyList(), setOf(TODAY)))
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(2)
    }

    @Test
    fun refusedLeaf_staysPendingUntilTheBackupHasIt() = runBlocking<Unit> {
        val habit = sendOneHabit()
        val syncId = syncIdOf(habit)
        backup.refused = setOf(syncId)
        repository.checkIn(habit.id, TODAY)
        awaitUploads(2)
        assertThat(database.habitSyncDao().getPendingLeaves().single().date).isEqualTo(TODAY)

        backup.emit(snapshot(deletionMark(syncId, at = LATER, leaves = setOf(TODAY))))

        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
    }

    @Test
    fun failedUpload_staysPendingAndIsSentAgain() = runBlocking<Unit> {
        backup.uploadFailure = IllegalStateException("offline")
        repository.addHabit(draft(), TODAY)
        signInAndCatchUp()
        delay(SETTLE_MILLIS)
        assertThat(database.habitSyncDao().getPendingHabits()).isNotEmpty()

        backup.uploadFailure = null

        awaitUploads(1, timeoutMillis = RETRY_TIMEOUT_MILLIS)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
    }

    @Test
    fun refusedDocument_staysPendingWhileTheOthersAreStored() = runBlocking<Unit> {
        val refusedHabit = repository.addHabit(draft(name = "Refused"), TODAY).requireValue()
        repository.addHabit(draft(name = "Stored"), TODAY)
        backup.refused = setOf(syncIdOf(refusedHabit))

        signInAndCatchUp()

        awaitUploads(2)
        await(database.habitSyncDao().observePendingCount()) { it == 1 }
        assertThat(database.habitSyncDao().getPendingHabits().single().name).isEqualTo("Refused")
        assertThat(sync.observeSyncState(USER).first()).isEqualTo(BackupSyncState.NEVER_SYNCED)
    }

    @Test
    fun refusedDocument_isSentAgainLater() = runBlocking<Unit> {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        backup.refused = setOf(syncIdOf(habit))
        signInAndCatchUp()
        awaitUploads(1)

        backup.refused = emptySet()

        awaitUploads(2, timeoutMillis = RETRY_TIMEOUT_MILLIS)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
    }

    @Test
    fun refusedEdit_givesWayToTheNewerChangeInTheBackup() = runBlocking<Unit> {
        val habit = sendOneHabit()
        val syncId = syncIdOf(habit)
        backup.refused = setOf(syncId)
        repository.updateHabit(habit.id, draft(name = "Mine"), TODAY)
        awaitUploads(2)

        backup.emit(snapshot(document(record(name = "Theirs"), syncId, at = LATER)))

        await(repository.observeHabit(habit.id)) { it?.name == "Theirs" }
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
    }

    @Test
    fun changesAfterNewerOnesFromAFastClock_areStampedAfterThem() = runBlocking<Unit> {
        val habit = sendOneHabit()
        val theirDay = DayRecord(TODAY, count = 1, target = 1, updatedAt = LATER)
        backup.emit(
            snapshot(document(record(name = "Theirs"), syncIdOf(habit), LATER, listOf(theirDay))),
        )
        await(repository.observeCheckIns(habit.id)) { it.isNotEmpty() }

        repository.updateHabit(habit.id, draft(name = "Mine"), TODAY)
        repository.undoCheckIn(habit.id, TODAY)

        val uploads = awaitUploads(2) { all ->
            all.any { it.change is HabitChange.Saved && it.change.habit.name == "Mine" } &&
                all.any { upload -> upload.days.any { it.count == 0 } }
        }
        val edit = uploads.mapNotNull { it.change as? HabitChange.Saved }.last()
        assertThat(edit.updatedAt).isEqualTo(LATER.plusMillis(1))
        val undo = uploads.flatMap { it.days }.last()
        assertThat(undo).isEqualTo(DayRecord(TODAY, 0, 1, LATER.plusMillis(1)))
    }

    @Test
    fun changeWaitingToBeSent_keepsTheTimeButIsNotUpToDateUntilSent() = runBlocking<Unit> {
        val habit = sendOneHabit()
        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = true) }
        backup.uploadFailure = IllegalStateException("offline")
        clock.instant = LATER

        repository.checkIn(habit.id, TODAY)

        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = false) }
        backup.uploadFailure = null
        await(sync.observeSyncState(USER), RETRY_TIMEOUT_MILLIS) {
            it == BackupSyncState(LATER, isUpToDate = true)
        }
    }

    @Test
    fun offlineWithNothingWaiting_staysUpToDate() = runBlocking<Unit> {
        sendOneHabit()
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        backup.emit(HabitBackupSnapshot(emptyList(), fromServer = false, newestServerTime = null))
        delay(SETTLE_MILLIS)

        assertThat(sync.observeSyncState(USER).first())
            .isEqualTo(BackupSyncState(NOW, isUpToDate = true))
    }

    @Test
    fun backupTurnedOff_isNoLongerUpToDate() = runBlocking<Unit> {
        sendOneHabit()
        await(sync.observeSyncState(USER)) { it.isUpToDate }

        session.user.value = null

        await(sync.observeSyncState(USER)) { it == BackupSyncState(NOW, isUpToDate = false) }
    }

    @Test
    fun backupTurnedOff_stopsSending() = runBlocking<Unit> {
        sendOneHabit()
        session.user.value = null
        delay(SETTLE_MILLIS)

        repository.addHabit(draft(name = "Later"), TODAY)
        delay(SETTLE_MILLIS)

        assertThat(backup.uploads.value.size).isEqualTo(1)
        assertThat(database.habitSyncDao().getPendingHabits().single().name).isEqualTo("Later")
    }

    @Test
    fun deleteBackup_waitsForTheSyncToStopThenDeletes() = runBlocking<Unit> {
        sendOneHabit()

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
    fun deleteBackup_fails_returnsTheError() = runBlocking<Unit> {
        backup.deleteFailure = AccountError.NO_INTERNET

        val outcome = sync.deleteBackup(USER)

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.NO_INTERNET))
    }

    @Test
    fun clearUserData_emptiesEveryTableAndCancelsTheReminders() = runBlocking<Unit> {
        val habit = sendOneHabit(reminderTimes = listOf(LocalTime.of(7, 0)))
        repository.checkIn(habit.id, TODAY)
        val other = repository.addHabit(draft(name = "Tea"), TODAY).requireValue()
        repository.deleteHabit(other.id)
        reminders.schedule(habit)
        session.user.value = null

        val outcome = HabitUserDataParticipant(sync, database.habitDao(), reminders)
            .clearUserData()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        for (table in listOf("habits", "check_ins", "leaves", "sync_state")) {
            assertThat(rowCount(table), table).isEqualTo(0)
        }
        assertThat(reminders.scheduled).isEmpty()
    }

    /** Adds a habit and waits until it is sent and no longer pending. */
    private suspend fun sendOneHabit(reminderTimes: List<LocalTime> = emptyList()): Habit {
        val habit = repository.addHabit(draft(reminderTimes = reminderTimes), TODAY).requireValue()
        signInAndCatchUp()
        awaitUploads(1)
        await(database.habitSyncDao().observePendingCount()) { it == 0 }
        assertThat(
            checkNotNull(database.habitSyncDao().getHabitBySyncId(syncIdOf(habit))).pending,
        ).isFalse()
        return habit
    }

    private suspend fun signInAndCatchUp(
        vararg documents: HabitDocument,
        newestServerTime: Instant? = null,
        user: UserId = USER,
    ) {
        session.user.value = user
        backup.emit(HabitBackupSnapshot(documents.toList(), fromServer = true, newestServerTime))
    }

    private fun rowCount(table: String): Int =
        database.query("SELECT COUNT(*) FROM $table", null).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    private suspend fun syncIdOf(habit: Habit): String =
        checkNotNull(database.habitDao().getHabit(habit.id.value)).syncId

    private suspend fun awaitUploads(
        count: Int,
        timeoutMillis: Long = TIMEOUT_MILLIS,
        condition: (List<HabitUpload>) -> Boolean = { true },
    ): List<HabitUpload> = await(backup.uploads, timeoutMillis) {
        it.size >= count && condition(it)
    }

    private suspend fun <T> await(
        flow: Flow<T>,
        timeoutMillis: Long = TIMEOUT_MILLIS,
        condition: (T) -> Boolean,
    ): T = withTimeout(timeoutMillis) { flow.first(condition) }

    private fun <T> Outcome<T, *>.requireValue(): T =
        checkNotNull(getOrNull()) { "Expected success but was $this" }

    private fun draft(name: String = "Read", reminderTimes: List<LocalTime> = emptyList()) =
        HabitDraft(name, HabitIcon.BOOK, Schedule.Daily, dailyTarget = 1, reminderTimes)

    private fun record(
        name: String = "Read",
        reminderTimes: List<LocalTime> = emptyList(),
        createdAt: Instant = NOW,
    ) = HabitRecord(
        name = name,
        icon = "BOOK",
        scheduleDays = null,
        timesPerWeek = null,
        dailyTarget = 1,
        reminderTimes = reminderTimes,
        archived = false,
        createdOn = TODAY,
        createdAt = createdAt,
        position = createdAt.toEpochMilli(),
    )

    private fun document(
        record: HabitRecord,
        syncId: String = "backup-habit",
        at: Instant = NOW,
        days: List<DayRecord> = emptyList(),
        leaves: Set<LocalDate> = days.filter { it.count >= it.target }.map { it.date }.toSet(),
    ) = HabitDocument(syncId, record, deleted = false, updatedAt = at, days, leaves)

    private fun deletionMark(syncId: String, at: Instant, leaves: Set<LocalDate> = emptySet()) =
        HabitDocument(syncId, habit = null, deleted = true, updatedAt = at, emptyList(), leaves)

    private fun snapshot(vararg documents: HabitDocument) =
        HabitBackupSnapshot(documents.toList(), fromServer = true, newestServerTime = SERVER_TIME)

    private companion object {
        val USER = UserId("user-1")
        val OTHER_USER = UserId("user-2")
        val TODAY: LocalDate = LocalDate.of(2026, 12, 14)
        val YESTERDAY: LocalDate = TODAY.minusDays(1)
        val EARLIER: Instant = Instant.parse("2026-12-14T04:00:00Z")
        val NOW: Instant = Instant.parse("2026-12-14T05:00:00Z")
        val LATER: Instant = Instant.parse("2026-12-14T05:01:00Z")
        val SERVER_TIME: Instant = Instant.parse("2026-12-14T05:02:00Z")
        val DAY = DayRecord(TODAY, count = 2, target = 1, updatedAt = NOW)

        const val TIMEOUT_MILLIS = 5_000L

        /** The first retry waits five seconds. */
        const val RETRY_TIMEOUT_MILLIS = 10_000L

        const val QUICK_CHANGES = 200

        /** Long enough for the sync to have acted, had it been going to. */
        const val SETTLE_MILLIS = 500L
    }
}

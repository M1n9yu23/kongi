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

package com.debugyu.kongi.data.habit.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.getOrNull
import com.debugyu.kongi.data.habit.HabitDatabase
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

/** The repository over a real in-memory `habit.db`, held to the [HabitRepository] contract. */
@RunWith(AndroidJUnit4::class)
internal class RoomHabitRepositoryTest {

    private val clock = FakeAppClock(NOW, ZoneOffset.UTC)
    private lateinit var database: HabitDatabase
    private lateinit var repository: RoomHabitRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, HabitDatabase::class.java).build()
        repository = RoomHabitRepository(database, database.habitDao(), clock)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addHabit_everyField_readsBackAsStored() = runTest {
        val draft = draft(
            schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
            dailyTarget = 3,
            reminderTimes = listOf(LocalTime.of(7, 30), LocalTime.of(21, 5)),
        )

        val added = repository.addHabit(draft, TODAY).requireValue()

        assertThat(added).isEqualTo(
            Habit(
                id = added.id,
                name = draft.name,
                icon = draft.icon,
                schedule = draft.schedule,
                dailyTarget = 3,
                reminderTimes = listOf(LocalTime.of(7, 30), LocalTime.of(21, 5)),
                archived = false,
                createdOn = TODAY,
            ),
        )
        assertThat(repository.observeHabit(added.id).first()).isEqualTo(added)
    }

    @Test
    fun observeHabit_reminderStoredByVersion010_isAListOfOne() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()

        database.openHelper.writableDatabase
            .execSQL("UPDATE habits SET reminder_time = '21:00' WHERE id = ${habit.id.value}")

        assertThat(repository.observeHabit(habit.id).first()?.reminderTimes)
            .isEqualTo(listOf(LocalTime.of(21, 0)))
    }

    @Test
    fun observeHabits_severalHabits_emitsInCreationOrder() = runTest {
        val first = repository.addHabit(draft(name = "B"), TODAY).requireValue()
        val second = repository.addHabit(draft(name = "A"), TODAY).requireValue()

        assertThat(repository.observeHabits().first()).containsExactly(first, second)
    }

    @Test
    fun moveHabit_betweenTwo_changesOnlyTheMovedHabitAndMarksItPending() = runTest {
        val habits = addHabitsAnHourApart("A", "B", "C", "D")
        markEverythingSent()
        clock.instant = clock.instant.plusSeconds(60)

        val result = repository.moveHabit(habits[3].id, after = habits[0].id)

        assertThat(result).isEqualTo(Outcome.Success(Unit))
        assertThat(namesInOrder()).containsExactly("A", "D", "B", "C")
        val pending = database.habitSyncDao().getPendingHabits().single()
        assertThat(pending.name).isEqualTo("D")
        assertThat(pending.updatedAt).isEqualTo(clock.instant)
    }

    @Test
    fun moveHabit_toEitherEnd_leavesTheOthersInOrder() = runTest {
        val habits = addHabitsAnHourApart("A", "B", "C")

        repository.moveHabit(habits[2].id, after = null)
        assertThat(namesInOrder()).containsExactly("C", "A", "B")

        repository.moveHabit(habits[0].id, after = habits[1].id)
        assertThat(namesInOrder()).containsExactly("C", "B", "A")
    }

    @Test
    fun moveHabit_habitsMadeAtTheSameTime_takesThePlaceAskedFor() = runTest {
        val habits = listOf("A", "B", "C", "D").map {
            repository.addHabit(draft(name = it), TODAY).requireValue()
        }
        database.openHelper.writableDatabase.execSQL("UPDATE habits SET position = 500")

        repository.moveHabit(habits[3].id, after = habits[0].id)

        assertThat(namesInOrder()).containsExactly("A", "D", "B", "C")
    }

    @Test
    fun moveHabit_whereItAlreadyIs_changesNothing() = runTest {
        val habits = addHabitsAnHourApart("A", "B")
        markEverythingSent()

        repository.moveHabit(habits[1].id, after = habits[0].id)
        repository.moveHabit(habits[0].id, after = null)
        repository.moveHabit(habits[0].id, after = habits[0].id)

        assertThat(namesInOrder()).containsExactly("A", "B")
        assertThat(database.habitSyncDao().getPendingHabits()).isEmpty()
    }

    @Test
    fun moveHabit_eitherHabitDeleted_failsNotFound() = runTest {
        val habits = addHabitsAnHourApart("A", "B", "C")
        repository.deleteHabit(habits[1].id)

        assertThat(repository.moveHabit(habits[1].id, after = null))
            .isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
        assertThat(repository.moveHabit(habits[2].id, after = habits[1].id))
            .isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
        assertThat(namesInOrder()).containsExactly("A", "C")
    }

    @Test
    fun movedHabit_editedArchivedAndBroughtBack_keepsItsPlace() = runTest {
        val habits = addHabitsAnHourApart("A", "B", "C")
        repository.moveHabit(habits[2].id, after = null)

        repository.updateHabit(habits[2].id, draft(name = "C2"), TODAY)
        repository.setArchived(habits[2].id, archived = true)
        repository.setArchived(habits[2].id, archived = false)

        assertThat(namesInOrder()).containsExactly("C2", "A", "B")
    }

    @Test
    fun addHabit_afterOneWasMovedToTheEnd_comesLast() = runTest {
        val habits = addHabitsAnHourApart("A", "B")
        repository.moveHabit(habits[0].id, after = habits[1].id)

        repository.addHabit(draft(name = "C"), TODAY)

        assertThat(namesInOrder()).containsExactly("B", "A", "C")
    }

    @Test
    fun addHabit_afterNewestWasDeleted_neverReusesItsId() = runTest {
        val deleted = repository.addHabit(draft(), TODAY).requireValue()
        repository.deleteHabit(deleted.id)

        val next = repository.addHabit(draft(), TODAY).requireValue()

        assertThat(next.id.value).isGreaterThan(deleted.id.value)
    }

    @Test
    fun updateHabit_existingHabit_replacesEditableFieldsOnly() = runTest {
        val habit = repository.addHabit(draft(), TODAY.minusDays(5)).requireValue()
        repository.setArchived(habit.id, archived = true)
        repository.checkIn(habit.id, TODAY.minusDays(1))
        val edit = draft(
            name = "Read",
            schedule = Schedule.Weekly(setOf(DayOfWeek.SUNDAY)),
            dailyTarget = 2,
        )
            .copy(icon = HabitIcon.BOOK)

        val updated = repository.updateHabit(habit.id, edit, TODAY).requireValue()

        assertThat(updated).isEqualTo(
            habit.copy(
                name = "Read",
                icon = HabitIcon.BOOK,
                schedule = edit.schedule,
                dailyTarget = 2,
                archived = true,
            ),
        )
        assertThat(repository.observeHabit(habit.id).first()).isEqualTo(updated)
        assertThat(
            repository.observeCheckIns(habit.id).first(),
        ).containsExactly(CheckIn(habit.id, TODAY.minusDays(1), 1, 1))
    }

    @Test
    fun updateHabit_targetChanged_recordsTodayWithNewTargetAndKeepsPastDays() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 2), TODAY).requireValue()
        val pastDay = repository.checkIn(habit.id, TODAY.minusDays(1)).requireValue()
        repository.checkIn(habit.id, TODAY)

        repository.updateHabit(habit.id, draft(dailyTarget = 1), TODAY)

        assertThat(repository.observeCheckIns(habit.id).first())
            .containsExactly(pastDay, CheckIn(habit.id, TODAY, count = 1, target = 1))
    }

    @Test
    fun updateHabit_targetLoweredBelowTodaysCount_recordsTodayAtTheNewTarget() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 3), TODAY).requireValue()
        repeat(3) { repository.checkIn(habit.id, TODAY) }

        repository.updateHabit(habit.id, draft(dailyTarget = 1), TODAY)

        assertThat(repository.observeCheckIns(habit.id).first())
            .containsExactly(CheckIn(habit.id, TODAY, count = 1, target = 1))
    }

    @Test
    fun updateHabit_targetChangedOnSentDay_marksTheDayPendingWithTheNewTime() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 1), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)
        val sent = database.habitSyncDao().getPendingCheckIns().single().checkIn
        database.habitSyncDao().markCheckInSent(sent.habitId, sent.date, sent.updatedAt)
        clock.instant = LATER

        repository.updateHabit(habit.id, draft(dailyTarget = 3), TODAY)

        val day = database.habitSyncDao().getPendingCheckIns().single().checkIn
        assertThat(day.target).isEqualTo(3)
        assertThat(day.count).isEqualTo(1)
        assertThat(day.updatedAt).isEqualTo(LATER)
    }

    @Test
    fun updateHabit_sameTarget_leavesTodaySent() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 1), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)
        val sent = database.habitSyncDao().getPendingCheckIns().single().checkIn
        database.habitSyncDao().markCheckInSent(sent.habitId, sent.date, sent.updatedAt)

        repository.updateHabit(habit.id, draft(name = "Tea", dailyTarget = 1), TODAY)

        assertThat(database.habitSyncDao().getPendingCheckIns()).isEmpty()
    }

    @Test
    fun updateHabit_deletedHabit_failsNotFound() = runTest {
        val outcome = repository.updateHabit(HabitId(99), draft(), TODAY)

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
        assertThat(repository.observeHabits().first()).isEmpty()
    }

    @Test
    fun setArchived_backAndForth_returnsStoredHabit() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()

        assertThat(
            repository.setArchived(habit.id, archived = true).requireValue().archived,
        ).isEqualTo(true)
        assertThat(
            repository.setArchived(habit.id, archived = false).requireValue(),
        ).isEqualTo(habit)
    }

    @Test
    fun setArchived_deletedHabit_failsNotFound() = runTest {
        assertThat(repository.setArchived(HabitId(99), archived = true))
            .isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
    }

    @Test
    fun deleteHabit_withHistory_removesHabitAndEveryCheckIn() = runTest {
        val kept = repository.addHabit(draft(name = "Kept"), TODAY).requireValue()
        val deleted = repository.addHabit(draft(name = "Deleted"), TODAY).requireValue()
        repository.checkIn(kept.id, TODAY)
        repository.checkIn(deleted.id, TODAY)
        repository.checkIn(deleted.id, TODAY.minusDays(1))

        assertThat(repository.deleteHabit(deleted.id)).isEqualTo(Outcome.Success(Unit))

        assertThat(repository.observeHabits().first()).containsExactly(kept)
        assertThat(repository.observeCheckIns(deleted.id).first()).isEmpty()
        assertThat(repository.observeCheckIns(TODAY.minusDays(7), TODAY).first())
            .containsExactly(CheckIn(kept.id, TODAY, 1, 1))
    }

    @Test
    fun deleteHabit_alreadyGone_succeeds() = runTest {
        assertThat(repository.deleteHabit(HabitId(99))).isEqualTo(Outcome.Success(Unit))
    }

    @Test
    fun checkIn_firstTap_storesOneWithCurrentTarget() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 3), TODAY).requireValue()

        val day = repository.checkIn(habit.id, TODAY).requireValue()

        assertThat(day).isEqualTo(CheckIn(habit.id, TODAY, count = 1, target = 3))
        assertThat(repository.observeCheckIns(habit.id).first()).containsExactly(day)
    }

    @Test
    fun checkIn_twoTapsAtOnce_addsTwoCompletions() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 3), TODAY).requireValue()

        listOf(
            async { repository.checkIn(habit.id, TODAY) },
            async { repository.checkIn(habit.id, TODAY) },
        ).awaitAll()

        assertThat(repository.observeCheckIns(habit.id).first().single().count).isEqualTo(2)
    }

    @Test
    fun checkIn_filledDay_staysAtTarget() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 1), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)

        val day = repository.checkIn(habit.id, TODAY).requireValue()

        assertThat(day).isEqualTo(CheckIn(habit.id, TODAY, count = 1, target = 1))
    }

    @Test
    fun checkIn_afterTargetRaised_recordsNewTargetOnThatDayOnly() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 1), TODAY).requireValue()
        val yesterday = repository.checkIn(habit.id, TODAY.minusDays(1)).requireValue()
        repository.updateHabit(habit.id, draft(dailyTarget = 2), TODAY)

        val today = repository.checkIn(habit.id, TODAY).requireValue()

        assertThat(repository.observeCheckIns(habit.id).first())
            .containsExactly(yesterday, CheckIn(habit.id, TODAY, count = 1, target = 2))
        assertThat(today.isFilled).isEqualTo(false)
    }

    @Test
    fun checkIn_pastDayAfterTargetRaised_keepsTheRecordedTargetAndFillsIt() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 2), YESTERDAY).requireValue()
        repository.checkIn(habit.id, YESTERDAY)
        repository.updateHabit(habit.id, draft(dailyTarget = 5), TODAY)

        val day = repository.checkIn(habit.id, YESTERDAY, TODAY).requireValue()

        assertThat(day).isEqualTo(CheckIn(habit.id, YESTERDAY, count = 2, target = 2))
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
    }

    @Test
    fun setCount_emptyPastDay_storesItAtTheCurrentTargetPendingWithItsLeaf() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 8), YESTERDAY).requireValue()

        val day = repository.setCount(habit.id, YESTERDAY, count = 8, today = TODAY).requireValue()

        assertThat(day).isEqualTo(CheckIn(habit.id, YESTERDAY, count = 8, target = 8))
        assertThat(repository.observeCheckIns(habit.id).first()).containsExactly(day)
        assertThat(database.habitSyncDao().getPendingCheckIns().single().checkIn.count).isEqualTo(8)
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
    }

    @Test
    fun setCount_pastDayEmptiedAndFilledAgain_earnsNoSecondLeaf() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 3), YESTERDAY).requireValue()
        listOf(3, 0, 3).forEach { repository.setCount(habit.id, YESTERDAY, it, TODAY) }

        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
    }

    @Test
    fun setCount_zeroOnAnEmptyDay_storesNothing() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 3), YESTERDAY).requireValue()

        repository.setCount(habit.id, YESTERDAY, count = 0, today = TODAY)

        assertThat(database.habitSyncDao().getPendingCheckIns()).isEmpty()
    }

    @Test
    fun setCount_deletedHabit_failsNotFound() = runTest {
        assertThat(repository.setCount(HabitId(99), YESTERDAY, count = 1, today = TODAY))
            .isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
    }

    @Test
    fun checkIn_deletedHabit_failsNotFoundAndStoresNothing() = runTest {
        val outcome = repository.checkIn(HabitId(99), TODAY)

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
        assertThat(repository.observeCheckIns(TODAY, TODAY).first()).isEmpty()
    }

    @Test
    fun undoCheckIn_lastCompletion_removesTheDay() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)

        val day = repository.undoCheckIn(habit.id, TODAY).requireValue()

        assertThat(day).isEqualTo(CheckIn(habit.id, TODAY, count = 0, target = 1))
        assertThat(repository.observeCheckIns(habit.id).first()).isEmpty()
    }

    @Test
    fun undoCheckIn_emptyDay_returnsZeroAndStoresNothing() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 2), TODAY).requireValue()

        val day = repository.undoCheckIn(habit.id, TODAY).requireValue()

        assertThat(day).isEqualTo(CheckIn(habit.id, TODAY, count = 0, target = 2))
        assertThat(repository.observeCheckIns(habit.id).first()).isEmpty()
    }

    @Test
    fun undoCheckIn_countAboveLoweredTarget_leavesDayUnfilled() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 3), TODAY).requireValue()
        repeat(3) { repository.checkIn(habit.id, TODAY) }
        repository.updateHabit(habit.id, draft(dailyTarget = 2), TODAY)

        val day = repository.undoCheckIn(habit.id, TODAY).requireValue()

        assertThat(day).isEqualTo(CheckIn(habit.id, TODAY, count = 1, target = 2))
    }

    @Test
    fun undoCheckIn_deletedHabit_failsNotFound() = runTest {
        assertThat(repository.undoCheckIn(HabitId(99), TODAY))
            .isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
    }

    @Test
    fun observeCheckInsInRange_daysAroundBounds_includesBothBoundsOnly() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        val dates = (-1L..3L).map { TODAY.plusDays(it) }
        dates.forEach { repository.checkIn(habit.id, it) }

        val inRange = repository.observeCheckIns(TODAY, TODAY.plusDays(2)).first()

        assertThat(
            inRange.map {
                it.date
            },
        ).containsExactly(TODAY, TODAY.plusDays(1), TODAY.plusDays(2))
    }

    @Test
    fun observeCheckInsOfHabit_writtenOutOfOrder_emitsOldestFirst() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        listOf(TODAY, TODAY.minusDays(10), TODAY.minusDays(3)).forEach {
            repository.checkIn(habit.id, it)
        }

        val dates = repository.observeCheckIns(habit.id).first().map { it.date }

        assertThat(dates).containsExactly(TODAY.minusDays(10), TODAY.minusDays(3), TODAY)
    }

    @Test
    fun observeCheckIns_checkInAndUndo_reEmitsEachChange() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 2), TODAY).requireValue()

        repository.observeCheckIns(TODAY, TODAY).test {
            assertThat(awaitItem()).isEmpty()

            repository.checkIn(habit.id, TODAY)
            assertThat(awaitItem()).containsExactly(CheckIn(habit.id, TODAY, 1, 2))

            repository.undoCheckIn(habit.id, TODAY)
            assertThat(awaitItem()).isEmpty()
        }
    }

    @Test
    fun earnedLeaves_partialFilledAndLoweredTarget_countsDaysAtTheirTarget() = runTest {
        val single = repository.addHabit(draft(dailyTarget = 1), TODAY).requireValue()
        val double = repository.addHabit(draft(dailyTarget = 2), TODAY).requireValue()
        repository.checkIn(single.id, TODAY)
        // One of two completions on each day: not filled.
        repository.checkIn(double.id, TODAY.minusDays(1))
        repository.checkIn(double.id, TODAY)

        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)

        // Lowering the target fills today, which takes the new target, but no past day.
        repository.updateHabit(double.id, draft(dailyTarget = 1), TODAY)
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(2)
    }

    @Test
    fun earnedLeaves_filledUndoneAndFilledAgain_earnsOneLeafForTheDay() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()

        repository.observeEarnedLeafCount().test {
            assertThat(awaitItem()).isEqualTo(0)

            repository.checkIn(habit.id, TODAY)
            assertThat(awaitItem()).isEqualTo(1)

            repeat(3) {
                repository.undoCheckIn(habit.id, TODAY)
                repository.checkIn(habit.id, TODAY)
            }
            repository.checkIn(habit.id, TODAY.minusDays(1))
            assertThat(awaitItem()).isEqualTo(2)
        }
    }

    @Test
    fun earnedLeaves_targetRaisedAfterTheDayWasFilled_earnsNoSecondLeaf() = runTest {
        val habit = repository.addHabit(draft(dailyTarget = 1), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)

        repository.updateHabit(habit.id, draft(dailyTarget = 2), TODAY)
        repository.checkIn(habit.id, TODAY)

        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(1)
    }

    @Test
    fun earnedLeaves_dayUndoneAndHabitDeleted_stay() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)
        repository.checkIn(habit.id, TODAY.minusDays(1))

        repository.undoCheckIn(habit.id, TODAY)
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(2)

        repository.deleteHabit(habit.id)
        assertThat(repository.observeEarnedLeafCount().first()).isEqualTo(2)
    }

    @Test
    fun observeHabit_habitDeleted_emitsNull() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()

        repository.observeHabit(habit.id).test {
            assertThat(awaitItem()).isEqualTo(habit)

            repository.deleteHabit(habit.id)
            assertThat(awaitItem()).isNull()
        }
    }

    @Test
    fun observeHabit_otherHabitChanges_doesNotReEmit() = runTest {
        val watched = repository.addHabit(draft(name = "Watched"), TODAY).requireValue()
        val other = repository.addHabit(draft(name = "Other"), TODAY).requireValue()

        repository.observeHabit(watched.id).test {
            assertThat(awaitItem()).isEqualTo(watched)

            repository.setArchived(other.id, archived = true)
            repository.setArchived(watched.id, archived = true)
            assertThat(awaitItem()).isEqualTo(watched.copy(archived = true))
        }
    }

    @Test
    fun addHabit_diskFull_failsDiskFullAndStoresNothing() = runTest {
        val existing = repository.addHabit(draft(), TODAY).requireValue()
        database.capAtCurrentSize()

        val outcome = repository.addHabit(draft(name = "x".repeat(LARGER_THAN_A_PAGE)), TODAY)

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
        assertThat(repository.observeHabits().first()).containsExactly(existing)
    }

    @Test
    fun checkIn_diskFull_failsDiskFullAndKeepsEarlierDays() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        database.capAtCurrentSize()

        // Each new day takes a little room until no page has any left.
        var date = TODAY
        var outcome = repository.checkIn(habit.id, date)
        while (outcome is Outcome.Success && date.isBefore(TODAY.plusYears(MAX_YEARS_TO_FILL))) {
            date = date.plusDays(1)
            outcome = repository.checkIn(habit.id, date)
        }

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
        val stored = repository.observeCheckIns(habit.id).first()
        assertThat(stored.size.toLong()).isEqualTo(ChronoUnit.DAYS.between(TODAY, date))
        assertThat(stored.last().date).isEqualTo(date.minusDays(1))
    }

    @Test
    fun addHabit_newHabit_isPendingWithTheTimeAndARandomSyncId() = runTest {
        val first = repository.addHabit(draft(), TODAY).requireValue()
        val second = repository.addHabit(draft(), TODAY).requireValue()

        val rows = database.habitSyncDao().getPendingHabits()

        assertThat(rows.map { it.id }).containsExactly(first.id.value, second.id.value)
        assertThat(rows.map { it.updatedAt }.distinct()).containsExactly(NOW)
        assertThat(rows[0].syncId).isNotEqualTo(rows[1].syncId)
    }

    @Test
    fun updateHabit_sentHabit_keepsItsSyncIdAndIsPendingAgainWithTheNewTime() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        val added = database.habitSyncDao().getPendingHabits().single()
        database.habitSyncDao().markHabitSent(added.id, added.updatedAt)
        clock.instant = LATER

        repository.updateHabit(habit.id, draft(name = "Tea"), TODAY)

        val updated = database.habitSyncDao().getPendingHabits().single()
        assertThat(updated.syncId).isEqualTo(added.syncId)
        assertThat(updated.updatedAt).isEqualTo(LATER)
    }

    @Test
    fun deleteHabit_leavesAPendingMarkWithoutNameOrDays() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)
        clock.instant = LATER

        repository.deleteHabit(habit.id)

        val mark = database.habitSyncDao().getPendingHabits().single()
        assertThat(mark.deleted).isTrue()
        assertThat(mark.name).isEmpty()
        assertThat(mark.updatedAt).isEqualTo(LATER)
        assertThat(database.habitSyncDao().getPendingCheckIns()).isEmpty()
        assertThat(repository.observeHabits().first()).isEmpty()
    }

    @Test
    fun undoCheckIn_lastCompletion_keepsAPendingZeroDayForTheBackup() = runTest {
        val habit = repository.addHabit(draft(), TODAY).requireValue()
        repository.checkIn(habit.id, TODAY)
        clock.instant = LATER

        repository.undoCheckIn(habit.id, TODAY)

        val day = database.habitSyncDao().getPendingCheckIns().single().checkIn
        assertThat(day.count).isEqualTo(0)
        assertThat(day.updatedAt).isEqualTo(LATER)
    }

    /**
     * Stops the database from growing past the pages it has now, which SQLite reports exactly as
     * it reports a full disk.
     */
    private suspend fun addHabitsAnHourApart(vararg names: String): List<Habit> = names.map {
        clock.instant = clock.instant.plusSeconds(3_600)
        repository.addHabit(draft(name = it), TODAY).requireValue()
    }

    private fun markEverythingSent() {
        database.openHelper.writableDatabase.execSQL("UPDATE habits SET pending = 0")
    }

    private suspend fun namesInOrder(): List<String> =
        repository.observeHabits().first().map { it.name }

    private fun HabitDatabase.capAtCurrentSize() {
        val db = openHelper.writableDatabase
        val pages = db.query("PRAGMA page_count").use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }
        db.query("PRAGMA max_page_count = $pages").use { it.moveToFirst() }
    }

    private fun <T> Outcome<T, DataError.Local>.requireValue(): T =
        checkNotNull(getOrNull()) { "Expected success but was $this" }

    private fun draft(
        name: String = "Drink water",
        schedule: Schedule = Schedule.Daily,
        dailyTarget: Int = 1,
        reminderTimes: List<LocalTime> = emptyList(),
    ): HabitDraft = HabitDraft(
        name = name,
        icon = HabitIcon.WATER,
        schedule = schedule,
        dailyTarget = dailyTarget,
        reminderTimes = reminderTimes,
    )

    private companion object {
        /** A Thursday. */
        val TODAY: LocalDate = LocalDate.of(2026, 12, 10)
        val YESTERDAY: LocalDate = TODAY.minusDays(1)
        val NOW: Instant = Instant.parse("2026-12-10T05:00:00Z")
        val LATER: Instant = Instant.parse("2026-12-10T05:01:00Z")

        /** Longer than SQLite's default 4 KiB page, so a row this long always needs a new page. */
        const val LARGER_THAN_A_PAGE = 100_000

        /** A bound on the loop that fills the database; a few pages fill within weeks of rows. */
        const val MAX_YEARS_TO_FILL = 10L
    }
}

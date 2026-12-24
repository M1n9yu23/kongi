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

package com.debugyu.kongi.domain.habit.usecase

import assertk.assertThat
import assertk.assertions.containsOnly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.draft
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

internal class UpdateHabitUseCaseTest {

    private val original =
        habit(id = 7, reminderTimes = listOf(LocalTime.of(8, 0)), createdOn = TODAY)
    private val yesterday = CheckIn(original.id, TODAY.minusDays(1), count = 1, target = 1)
    private val repository = FakeHabitRepository(listOf(original), listOf(yesterday))
    private val reminders = FakeHabitReminderScheduler()
    private val clock = FakeAppClock(Instant.parse("2026-12-10T05:00:00Z"), ZoneOffset.UTC)
    private val updateHabit = UpdateHabitUseCase(repository, reminders, clock)

    @Test
    fun invoke_validDraft_replacesEditableFieldsAndKeepsTheRest() = runTest {
        val weekly = Schedule.Weekly(setOf(DayOfWeek.MONDAY))

        val result =
            updateHabit(original.id, draft(name = " 책 ", schedule = weekly, dailyTarget = 3))

        val expected = original.copy(
            name = "책",
            icon = draft().icon,
            schedule = weekly,
            dailyTarget = 3,
            reminderTimes = emptyList(),
        )
        assertThat(result).isEqualTo(Outcome.Success(expected))
        assertThat(repository.habits.value).containsOnly(expected)
    }

    @Test
    fun invoke_raisedTarget_leavesPastCheckInsAsRecorded() = runTest {
        updateHabit(original.id, draft(dailyTarget = 5))

        assertThat(repository.checkIns.value).containsOnly(yesterday)
    }

    @Test
    fun invoke_loweredTargetWithTodayPartlyDone_recordsTodayWithNewTarget() = runTest {
        val twice = habit(id = 8, dailyTarget = 2, createdOn = TODAY.minusDays(1))
        val pastDay = CheckIn(twice.id, TODAY.minusDays(1), count = 1, target = 2)
        val today = CheckIn(twice.id, TODAY, count = 1, target = 2)
        repository.habits.value = listOf(twice)
        repository.checkIns.value = listOf(pastDay, today)

        updateHabit(twice.id, draft(dailyTarget = 1))

        val todayNow = today.copy(target = 1)
        assertThat(repository.checkIns.value).containsOnly(pastDay, todayNow)
        assertThat(todayNow.isFilled).isEqualTo(true)
    }

    @Test
    fun invoke_loweredTargetBelowTodaysCount_recordsTodayFilledAtTheNewTarget() = runTest {
        val thrice = habit(id = 8, dailyTarget = 3, createdOn = TODAY)
        val today = CheckIn(thrice.id, TODAY, count = 3, target = 3)
        repository.habits.value = listOf(thrice)
        repository.checkIns.value = listOf(today)

        updateHabit(thrice.id, draft(dailyTarget = 1))

        assertThat(
            repository.checkIns.value,
        ).containsOnly(CheckIn(thrice.id, TODAY, count = 1, target = 1))
    }

    @Test
    fun invoke_raisedTargetWithTodayDone_recordsTodayWithNewTarget() = runTest {
        val today = CheckIn(original.id, TODAY, count = 1, target = 1)
        repository.checkIns.value = listOf(yesterday, today)

        updateHabit(original.id, draft(dailyTarget = 3))

        assertThat(repository.checkIns.value).containsOnly(yesterday, today.copy(target = 3))
    }

    @Test
    fun invoke_newReminderTime_reschedules() = runTest {
        updateHabit(original.id, draft(reminderTimes = listOf(LocalTime.of(21, 30))))

        assertThat(reminders.scheduled).containsOnly(original.id to listOf(LocalTime.of(21, 30)))
    }

    @Test
    fun invoke_reminderRemoved_cancelsIt() = runTest {
        reminders.schedule(original)

        updateHabit(original.id, draft(reminderTimes = emptyList()))

        assertThat(reminders.scheduled).isEmpty()
    }

    @Test
    fun invoke_deletedHabit_failsWithNotFound() = runTest {
        assertThat(
            updateHabit(HabitId(99), draft()),
        ).isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
    }

    @Test
    fun invoke_invalidDraft_keepsStoredHabit() = runTest {
        val result = updateHabit(original.id, draft(schedule = Schedule.Weekly(emptySet())))

        assertThat(result).isEqualTo(Outcome.Failure(HabitError.NO_SCHEDULED_DAY))
        assertThat(repository.habits.value).containsOnly(original)
    }
}

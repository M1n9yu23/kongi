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
import assertk.assertions.isInstanceOf
import assertk.assertions.prop
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.draft
import com.debugyu.kongi.domain.habit.repository.FakeHabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

internal class CreateHabitUseCaseTest {

    private val repository = FakeHabitRepository()
    private val reminders = FakeHabitReminderScheduler()

    // 2026-12-10 23:30 in Seoul, still 2026-12-10 14:30 in UTC.
    private val clock = FakeAppClock(Instant.parse("2026-12-10T14:30:00Z"), ZoneId.of("Asia/Seoul"))
    private val createHabit = CreateHabitUseCase(repository, reminders, clock)

    @Test
    fun invoke_validDraft_storesTrimmedUnarchivedHabitCreatedToday() = runTest {
        val result = createHabit(draft(name = " 물 마시기 "))

        assertThat(result).isInstanceOf<Outcome.Success<Habit>>().prop(Outcome.Success<Habit>::data)
            .isEqualTo(repository.habits.value.single())
        val stored = repository.habits.value.single()
        assertThat(stored.name).isEqualTo("물 마시기")
        assertThat(stored.archived).isEqualTo(false)
        assertThat(stored.createdOn).isEqualTo(LocalDate.of(2026, 12, 10))
    }

    @Test
    fun invoke_afterLocalMidnight_createsOnTheNewLocalDate() = runTest {
        clock.instant = Instant.parse("2026-12-10T15:00:00Z") // 00:00 on the 11th in Seoul

        createHabit(draft())

        assertThat(repository.habits.value.single().createdOn).isEqualTo(LocalDate.of(2026, 12, 11))
    }

    @Test
    fun invoke_draftWithReminder_schedulesIt() = runTest {
        createHabit(draft(reminderTimes = listOf(LocalTime.of(8, 0))))

        assertThat(reminders.scheduled).containsOnly(HabitId(1) to listOf(LocalTime.of(8, 0)))
    }

    @Test
    fun invoke_invalidDraft_storesAndSchedulesNothing() = runTest {
        val result = createHabit(draft(name = "", reminderTimes = listOf(LocalTime.of(8, 0))))

        assertThat(result).isEqualTo(Outcome.Failure(HabitError.BLANK_NAME))
        assertThat(repository.habits.value).isEmpty()
        assertThat(reminders.scheduled).isEmpty()
    }

    @Test
    fun invoke_diskFull_failsWithDiskFullAndSchedulesNothing() = runTest {
        repository.writeFailure = DataError.Local.DISK_FULL

        val result = createHabit(draft(reminderTimes = listOf(LocalTime.of(8, 0))))

        assertThat(result).isEqualTo(Outcome.Failure(HabitError.DISK_FULL))
        assertThat(reminders.scheduled).isEmpty()
    }

    @Test
    fun invoke_unknownStorageFailure_failsWithStorage() = runTest {
        repository.writeFailure = DataError.Local.UNKNOWN

        assertThat(createHabit(draft())).isEqualTo(Outcome.Failure(HabitError.STORAGE))
    }
}

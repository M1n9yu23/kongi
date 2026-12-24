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
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalTime

internal class DeleteHabitUseCaseTest {

    private val doomed = habit(id = 1, reminderTimes = listOf(LocalTime.of(9, 0)))
    private val kept = habit(id = 2)
    private val keptDay = CheckIn(kept.id, TODAY, count = 1, target = 1)
    private val repository = FakeHabitRepository(
        initialHabits = listOf(doomed, kept),
        initialCheckIns = listOf(CheckIn(doomed.id, TODAY, count = 1, target = 1), keptDay),
    )
    private val reminders = FakeHabitReminderScheduler()
    private val deleteHabit = DeleteHabitUseCase(repository, reminders)

    @Test
    fun invoke_removesHabitWithItsHistoryAndReminder() = runTest {
        reminders.schedule(doomed)

        val result = deleteHabit(doomed.id)

        assertThat(result).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.habits.value).containsOnly(kept)
        assertThat(repository.checkIns.value).containsOnly(keptDay)
        assertThat(reminders.scheduled).isEmpty()
    }

    @Test
    fun invoke_habitAlreadyGone_succeeds() = runTest {
        deleteHabit(doomed.id)

        assertThat(deleteHabit(doomed.id)).isEqualTo(Outcome.Success(Unit))
    }

    @Test
    fun invoke_diskFull_keepsHabitAndReminder() = runTest {
        reminders.schedule(doomed)
        repository.writeFailure = DataError.Local.DISK_FULL

        val result = deleteHabit(doomed.id)

        assertThat(result).isEqualTo(Outcome.Failure(HabitError.DISK_FULL))
        assertThat(repository.habits.value).containsOnly(doomed, kept)
        assertThat(reminders.scheduled).containsOnly(doomed.id to listOf(LocalTime.of(9, 0)))
    }
}

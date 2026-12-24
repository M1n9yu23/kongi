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
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalTime

internal class SetHabitArchivedUseCaseTest {

    private val original = habit(id = 3, reminderTimes = listOf(LocalTime.of(7, 0)))
    private val history = CheckIn(original.id, TODAY.minusDays(2), count = 1, target = 1)
    private val repository = FakeHabitRepository(listOf(original), listOf(history))
    private val reminders = FakeHabitReminderScheduler()
    private val setArchived = SetHabitArchivedUseCase(repository, reminders)

    @Test
    fun invoke_archive_keepsHistoryAndSilencesReminder() = runTest {
        reminders.schedule(original)

        val result = setArchived(original.id, archived = true)

        assertThat(result).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.habits.value.single().archived).isEqualTo(true)
        assertThat(repository.checkIns.value).containsOnly(history)
        assertThat(reminders.scheduled).isEmpty()
    }

    @Test
    fun invoke_bringBack_schedulesReminderAgain() = runTest {
        setArchived(original.id, archived = true)

        setArchived(original.id, archived = false)

        assertThat(reminders.scheduled).containsOnly(original.id to listOf(LocalTime.of(7, 0)))
    }

    @Test
    fun invoke_deletedHabit_failsWithNotFound() = runTest {
        assertThat(setArchived(HabitId(99), archived = true))
            .isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
    }

    @Test
    fun invoke_storageFailure_keepsReminder() = runTest {
        reminders.schedule(original)
        repository.writeFailure = DataError.Local.UNKNOWN

        val result = setArchived(original.id, archived = true)

        assertThat(result).isEqualTo(Outcome.Failure(HabitError.STORAGE))
        assertThat(reminders.scheduled).containsOnly(original.id to listOf(LocalTime.of(7, 0)))
    }
}

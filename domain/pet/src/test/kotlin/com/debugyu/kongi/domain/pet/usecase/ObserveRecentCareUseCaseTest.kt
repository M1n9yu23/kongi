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

package com.debugyu.kongi.domain.pet.usecase

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.NOON
import com.debugyu.kongi.domain.pet.model.TODAY
import com.debugyu.kongi.domain.pet.model.day
import com.debugyu.kongi.domain.pet.model.habit
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.ZoneOffset

internal class ObserveRecentCareUseCaseTest {

    private val first = habit(id = 1)
    private val second = habit(id = 2)
    private val repository = FakeHabitRepository(initialHabits = listOf(first, second))
    private val clock = FakeAppClock(NOON.toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val observeRecentCare = ObserveRecentCareUseCase(repository, clock)

    @Test
    fun invoke_twoDaysBefore_countsEveryHabitOfEachDay() = runTest {
        repository.checkIns.value =
            listOf(day(first, 1), day(second, 1), day(first, 2), day(second, 3))

        observeRecentCare(TODAY).test {
            assertThat(awaitItem()).isEqualTo(KongiCare(due = 4, filled = 3))
        }
    }

    @Test
    fun invoke_checkInToday_emitsNothingNew() = runTest {
        observeRecentCare(TODAY).test {
            assertThat(awaitItem()).isEqualTo(KongiCare(due = 4, filled = 0))

            repository.checkIn(first.id, TODAY)

            expectNoEvents()
        }
    }

    @Test
    fun invoke_archivedHabit_isLeftOut() = runTest {
        repository.habits.value = listOf(first, second.copy(archived = true))
        repository.checkIns.value = listOf(day(second, 1))

        observeRecentCare(TODAY).test {
            assertThat(awaitItem()).isEqualTo(KongiCare(due = 2, filled = 0))
        }
    }

    @Test
    fun invoke_timesPerWeek_leavesOutDaysTheWeekCanDoWithout() = runTest {
        repository.habits.value = listOf(habit(id = 1, schedule = Schedule.TimesPerWeek(2)))
        clock.firstDayOfWeek = DayOfWeek.MONDAY

        observeRecentCare(TODAY).test {
            assertThat(awaitItem()).isEqualTo(KongiCare(due = 0, filled = 0))
        }
    }
}

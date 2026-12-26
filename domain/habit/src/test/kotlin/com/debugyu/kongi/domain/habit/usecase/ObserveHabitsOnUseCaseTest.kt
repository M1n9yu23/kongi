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

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitProgress
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.ZoneOffset

internal class ObserveHabitsOnUseCaseTest {

    private val daily = habit(id = 1)
    private val thursdays = habit(id = 2, schedule = Schedule.Weekly(setOf(DayOfWeek.THURSDAY)))
    private val fridays = habit(id = 3, schedule = Schedule.Weekly(setOf(DayOfWeek.FRIDAY)))
    private val archived = habit(id = 4, archived = true)
    private val tomorrowsNew = habit(id = 5, createdOn = TODAY.plusDays(1))
    private val repository = FakeHabitRepository(
        listOf(daily, thursdays, fridays, archived, tomorrowsNew),
    )
    private val observeHabitsOn = ObserveHabitsOnUseCase(
        repository,
        FakeAppClock(TODAY.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC),
    )

    @Test
    fun invoke_listsOnlyHabitsDueThatDayInCreationOrder() = runTest {
        observeHabitsOn(TODAY).test {
            assertThat(awaitItem()).containsExactly(
                HabitProgress(daily, count = 0),
                HabitProgress(thursdays, count = 0),
            )
        }
    }

    @Test
    fun invoke_attachesThatDaysCountOnly() = runTest {
        repository.checkIns.value = listOf(
            CheckIn(daily.id, TODAY, count = 1, target = 1),
            CheckIn(thursdays.id, TODAY.minusDays(7), count = 1, target = 1),
        )

        observeHabitsOn(TODAY).test {
            assertThat(awaitItem()).containsExactly(
                HabitProgress(daily, count = 1),
                HabitProgress(thursdays, count = 0),
            )
        }
    }

    @Test
    fun invoke_reEmitsWhenACheckInChanges() = runTest {
        observeHabitsOn(TODAY).test {
            awaitItem()

            repository.checkIn(daily.id, TODAY)

            assertThat(awaitItem().first()).isEqualTo(HabitProgress(daily, count = 1))
        }
    }

    @Test
    fun invoke_noHabits_emitsEmptyList() = runTest {
        repository.habits.value = emptyList()

        observeHabitsOn(TODAY).test { assertThat(awaitItem()).isEmpty() }
    }

    @Test
    fun invoke_timesPerWeek_isListedEveryDayWithItsWeek() = runTest {
        val gym = habit(id = 6, schedule = Schedule.TimesPerWeek(2))
        repository.habits.value = listOf(gym)
        // Sunday counts for this week, the Saturday before it does not.
        repository.checkIns.value = listOf(5, 6).map {
            CheckIn(gym.id, TODAY.withDayOfMonth(it), count = 1, target = 1)
        }

        observeHabitsOn(TODAY).test {
            val before = awaitItem()
            assertThat(before).containsExactly(
                HabitProgress(gym, count = 0, isNeeded = false, WeekProgress(1, target = 2)),
            )
            assertThat(before.single().isExpected).isFalse()

            repository.checkIn(gym.id, TODAY)

            val after = awaitItem()
            assertThat(after).containsExactly(
                HabitProgress(gym, count = 1, isNeeded = false, WeekProgress(2, target = 2)),
            )
            assertThat(after.single().isExpected).isTrue()
        }
    }
}

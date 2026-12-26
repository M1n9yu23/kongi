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
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.NOON
import com.debugyu.kongi.domain.pet.model.TODAY
import com.debugyu.kongi.domain.pet.model.day
import com.debugyu.kongi.domain.pet.model.habit
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.ZoneOffset

internal class ObserveKongiMoodUseCaseTest {

    private val first = habit(id = 1)
    private val second = habit(id = 2)
    private val repository = FakeHabitRepository(initialHabits = listOf(first, second))
    private val clock = FakeAppClock(NOON.toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val observeMood = ObserveKongiMoodUseCase(repository, clock)

    @Test
    fun invoke_eachCheckInToday_reEmitsTheNewMood() = runTest {
        observeMood(NOON).test {
            assertThat(awaitItem()).isEqualTo(KongiMood.Gloomy)

            repository.checkIn(first.id, TODAY)
            assertThat(awaitItem()).isEqualTo(KongiMood.Calm)

            repository.checkIn(second.id, TODAY)
            assertThat(awaitItem()).isEqualTo(KongiMood.Sparkling)

            repository.undoCheckIn(second.id, TODAY)
            assertThat(awaitItem()).isEqualTo(KongiMood.Calm)
        }
    }

    @Test
    fun invoke_changeThatKeepsMood_emitsNothing() = runTest {
        repository.checkIns.value = listOf(day(first, 1), day(second, 1), day(first, 2))

        observeMood(NOON).test {
            assertThat(awaitItem()).isEqualTo(KongiMood.Cheerful)

            // 3 of 4 earlier, then 4 of 5 with today: cheerful either way.
            repository.checkIn(first.id, TODAY)
            repository.checkIn(second.id, TODAY)

            assertThat(awaitItem()).isEqualTo(KongiMood.Sparkling)
        }
    }

    @Test
    fun invoke_checkInBeforeTheWindow_isNotRead() = runTest {
        repository.checkIns.value = listOf(day(first, 3), day(second, 3))

        observeMood(NOON).test {
            assertThat(awaitItem()).isEqualTo(KongiMood.Gloomy)
        }
    }

    @Test
    fun invoke_timesPerWeek_readsTheWeekOfTheEarliestDay() = runTest {
        val twice = habit(id = 1, schedule = Schedule.TimesPerWeek(2))
        repository.habits.value = listOf(twice)
        // Weeks end on Tuesday, two days ago, whose two are the Wednesday and Thursday before.
        clock.firstDayOfWeek = DayOfWeek.WEDNESDAY
        repository.checkIns.value = listOf(day(twice, 7), day(twice, 8))

        // Without them Tuesday would look like a day both were still missing.
        observeMood(NOON).test { assertThat(awaitItem()).isEqualTo(KongiMood.Calm) }
    }
}

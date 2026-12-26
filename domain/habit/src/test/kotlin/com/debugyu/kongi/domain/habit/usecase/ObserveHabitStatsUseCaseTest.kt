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
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.prop
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.HabitStats
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.ZoneOffset

internal class ObserveHabitStatsUseCaseTest {

    private val stored = habit(id = 1, createdOn = TODAY.minusDays(2))
    private val repository = FakeHabitRepository(
        initialHabits = listOf(stored),
        initialCheckIns = listOf(CheckIn(stored.id, TODAY.minusDays(1), count = 1, target = 1)),
    )
    private val observeStats =
        ObserveHabitStatsUseCase(
            repository,
            FakeAppClock(TODAY.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC),
        )

    @Test
    fun invoke_emitsStatsOfTheStoredHistory() = runTest {
        observeStats(stored.id, TODAY).test {
            assertThat(awaitItem()).isEqualTo(
                HabitStats(
                    currentStreak = 1,
                    longestStreak = 1,
                    recentFilledDays = 1,
                    recentDueDays = 2,
                ),
            )
        }
    }

    @Test
    fun invoke_reEmitsAfterCheckIn() = runTest {
        observeStats(stored.id, TODAY).test {
            awaitItem()

            repository.checkIn(stored.id, TODAY)

            assertThat(awaitItem()).isNotNull().prop(HabitStats::currentStreak).isEqualTo(2)
        }
    }

    @Test
    fun invoke_completionShortOfTarget_emitsNothing() = runTest {
        repository.habits.value = listOf(stored.copy(dailyTarget = 2))

        observeStats(stored.id, TODAY).test {
            awaitItem()

            repository.checkIn(stored.id, TODAY)
            repository.checkIn(stored.id, TODAY)

            // Only the second completion fills today.
            assertThat(awaitItem()).isNotNull().prop(HabitStats::currentStreak).isEqualTo(2)
        }
    }

    @Test
    fun invoke_afterDelete_emitsNull() = runTest {
        observeStats(stored.id, TODAY).test {
            awaitItem()

            repository.deleteHabit(stored.id)

            assertThat(awaitItem()).isNull()
        }
    }

    @Test
    fun invoke_unknownId_emitsNull() = runTest {
        observeStats(HabitId(42), TODAY).test { assertThat(awaitItem()).isNull() }
    }
}

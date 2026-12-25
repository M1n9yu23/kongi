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
import assertk.assertions.isNull
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class ObserveHabitDayUseCaseTest {

    private val stored = habit(id = 1, dailyTarget = 4, createdOn = TODAY.minusDays(5))
    private val other = habit(id = 2, createdOn = TODAY.minusDays(5))
    private val yesterday = TODAY.minusDays(1)
    private val repository = FakeHabitRepository(
        initialHabits = listOf(stored, other),
        initialCheckIns = listOf(CheckIn(other.id, yesterday, count = 1, target = 1)),
    )
    private val observeDay = ObserveHabitDayUseCase(repository)

    @Test
    fun invoke_emptyDay_emitsZeroAtTheCurrentTarget_thenEachChange() = runTest {
        observeDay(stored.id, yesterday, TODAY).test {
            assertThat(awaitItem()).isEqualTo(CheckIn(stored.id, yesterday, 0, 4))

            repository.checkIn(stored.id, yesterday, TODAY)

            assertThat(awaitItem()).isEqualTo(CheckIn(stored.id, yesterday, 1, 4))
        }
    }

    @Test
    fun invoke_recordedDay_keepsItsTarget() = runTest {
        val recorded = CheckIn(stored.id, yesterday, count = 2, target = 2)
        repository.checkIns.value = listOf(recorded)

        observeDay(stored.id, yesterday, TODAY).test {
            assertThat(awaitItem()).isEqualTo(recorded)
        }
    }

    @Test
    fun invoke_dayBeforeCreationOrAfterToday_emitsNull() = runTest {
        listOf(TODAY.minusDays(6), TODAY.plusDays(1)).forEach { date ->
            observeDay(stored.id, date, TODAY).test { assertThat(awaitItem()).isNull() }
        }
    }

    @Test
    fun invoke_unknownOrDeletedHabit_emitsNull() = runTest {
        observeDay(HabitId(42), yesterday, TODAY).test { assertThat(awaitItem()).isNull() }
        observeDay(stored.id, yesterday, TODAY).test {
            awaitItem()

            repository.deleteHabit(stored.id)

            assertThat(awaitItem()).isNull()
        }
    }
}

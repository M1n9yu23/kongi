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
import com.debugyu.kongi.domain.habit.model.HabitDayStatus
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.HabitMonth
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.YearMonth

internal class ObserveHabitMonthUseCaseTest {

    private val stored = habit(id = 1, createdOn = TODAY.minusDays(2))
    private val repository = FakeHabitRepository(initialHabits = listOf(stored))
    private val observeMonth = ObserveHabitMonthUseCase(repository)
    private val december = YearMonth.from(TODAY)

    @Test
    fun invoke_emitsTheMonthOfTheStoredHistory() = runTest {
        observeMonth(stored.id, december, TODAY).test {
            val month = awaitItem()

            assertThat(month).isNotNull().transform { it.month }.isEqualTo(december)
            assertThat(month!!.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.MISSED)
            assertThat(month.on(TODAY)).isEqualTo(HabitDayStatus.DUE)
        }
    }

    @Test
    fun invoke_reEmitsAfterCheckIn() = runTest {
        observeMonth(stored.id, december, TODAY).test {
            awaitItem()

            repository.checkIn(stored.id, TODAY)

            assertThat(awaitItem()!!.on(TODAY)).isEqualTo(HabitDayStatus.FILLED)
        }
    }

    @Test
    fun invoke_checkInOutsideTheMonth_emitsNothing() = runTest {
        repository.habits.value = listOf(stored.copy(createdOn = TODAY.minusDays(60)))
        observeMonth(stored.id, december.minusMonths(1), TODAY).test {
            awaitItem()

            repository.checkIn(stored.id, TODAY)

            expectNoEvents()
        }
    }

    @Test
    fun invoke_afterDelete_emitsNull() = runTest {
        observeMonth(stored.id, december, TODAY).test {
            awaitItem()

            repository.deleteHabit(stored.id)

            assertThat(awaitItem()).isNull()
        }
    }

    @Test
    fun invoke_unknownId_emitsNull() = runTest {
        observeMonth(HabitId(42), december, TODAY).test { assertThat(awaitItem()).isNull() }
    }

    private fun HabitMonth.on(date: LocalDate): HabitDayStatus = days[date.dayOfMonth - 1]
}

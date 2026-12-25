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
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.ZoneOffset

internal class SetHabitCountUseCaseTest {

    private val stored = habit(id = 1, dailyTarget = 8)
    private val repository = FakeHabitRepository(listOf(stored))

    // Noon of TODAY in UTC.
    private val clock = FakeAppClock(TODAY.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val setCount = SetHabitCountUseCase(repository, clock)
    private val yesterday = TODAY.minusDays(1)

    @Test
    fun invoke_emptyEarlierDay_recordsTheCountAtTheCurrentTarget() = runTest {
        val result = setCount(stored.id, yesterday, count = 6)

        val day = CheckIn(stored.id, yesterday, count = 6, target = 8)
        assertThat(result).isEqualTo(Outcome.Success(day))
        assertThat(repository.checkIns.value).containsOnly(day)
    }

    @Test
    fun invoke_aboveTheDaysOwnTarget_stopsThere() = runTest {
        repository.checkIns.value = listOf(CheckIn(stored.id, yesterday, count = 1, target = 3))

        setCount(stored.id, yesterday, count = 6)

        assertThat(repository.checkIns.value)
            .containsOnly(CheckIn(stored.id, yesterday, count = 3, target = 3))
    }

    @Test
    fun invoke_zero_removesTheDay() = runTest {
        repository.checkIns.value = listOf(CheckIn(stored.id, yesterday, count = 8, target = 8))

        setCount(stored.id, yesterday, count = 0)

        assertThat(repository.checkIns.value).isEmpty()
    }

    @Test
    fun invoke_dateAfterToday_recordsToday() = runTest {
        setCount(stored.id, TODAY.plusDays(1), count = 2)

        assertThat(repository.checkIns.value)
            .containsOnly(CheckIn(stored.id, TODAY, count = 2, target = 8))
    }

    @Test
    fun invoke_deletedHabit_failsWithNotFound() = runTest {
        assertThat(setCount(HabitId(99), yesterday, count = 1))
            .isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
    }

    @Test
    fun invoke_diskFull_failsWithDiskFull() = runTest {
        repository.writeFailure = DataError.Local.DISK_FULL

        assertThat(setCount(stored.id, yesterday, count = 1))
            .isEqualTo(Outcome.Failure(HabitError.DISK_FULL))
    }
}

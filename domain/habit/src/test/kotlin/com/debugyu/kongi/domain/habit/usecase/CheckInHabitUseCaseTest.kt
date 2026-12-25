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
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

internal class CheckInHabitUseCaseTest {

    private val single = habit(id = 1, dailyTarget = 1)
    private val triple = habit(id = 2, dailyTarget = 3)
    private val repository = FakeHabitRepository(listOf(single, triple))

    // Noon of TODAY in UTC.
    private val clock = FakeAppClock(TODAY.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val checkIn = CheckInHabitUseCase(repository, clock)
    private val undo = UndoCheckInUseCase(repository, clock)

    @Test
    fun checkIn_firstTap_fillsSingleTargetHabitToday() = runTest {
        val result = checkIn(single.id)

        val day = CheckIn(single.id, TODAY, count = 1, target = 1)
        assertThat(result).isEqualTo(Outcome.Success(day))
        assertThat(repository.checkIns.value).containsOnly(day)
    }

    @Test
    fun checkIn_repeatedTaps_countUpToTargetAndStop() = runTest {
        repeat(5) { checkIn(triple.id) }

        assertThat(repository.checkIns.value)
            .containsOnly(CheckIn(triple.id, TODAY, count = 3, target = 3))
    }

    @Test
    fun checkIn_usesDateInDevicesCurrentZone() = runTest {
        // 2026-12-10 20:00 UTC is already 2026-12-11 in Seoul.
        clock.instant = Instant.parse("2026-12-10T20:00:00Z")
        clock.zone = ZoneId.of("Asia/Seoul")

        checkIn(single.id)

        assertThat(repository.checkIns.value.single().date).isEqualTo(TODAY.plusDays(1))
    }

    @Test
    fun checkIn_deletedHabit_failsWithNotFound() = runTest {
        assertThat(checkIn(HabitId(99))).isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
    }

    @Test
    fun checkIn_earlierDate_recordsThatDay() = runTest {
        val yesterday = TODAY.minusDays(1)

        val result = checkIn(single.id, yesterday)

        val day = CheckIn(single.id, yesterday, count = 1, target = 1)
        assertThat(result).isEqualTo(Outcome.Success(day))
        assertThat(repository.checkIns.value).containsOnly(day)
    }

    @Test
    fun checkIn_earlierDateRecordedAtAnotherTarget_keepsThatTarget() = runTest {
        val yesterday = TODAY.minusDays(1)
        repository.checkIns.value = listOf(CheckIn(triple.id, yesterday, count = 1, target = 2))

        checkIn(triple.id, yesterday)

        assertThat(repository.checkIns.value)
            .containsOnly(CheckIn(triple.id, yesterday, count = 2, target = 2))
    }

    @Test
    fun checkIn_dateAfterToday_recordsToday() = runTest {
        checkIn(single.id, TODAY.plusDays(1))

        assertThat(repository.checkIns.value)
            .containsOnly(CheckIn(single.id, TODAY, count = 1, target = 1))
    }

    @Test
    fun checkIn_diskFull_failsWithDiskFull() = runTest {
        repository.writeFailure = DataError.Local.DISK_FULL

        assertThat(checkIn(single.id)).isEqualTo(Outcome.Failure(HabitError.DISK_FULL))
        assertThat(repository.checkIns.value).isEmpty()
    }

    @Test
    fun undo_filledSingleTargetDay_removesTheDay() = runTest {
        checkIn(single.id)

        val result = undo(single.id)

        assertThat(
            result,
        ).isEqualTo(Outcome.Success(CheckIn(single.id, TODAY, count = 0, target = 1)))
        assertThat(repository.checkIns.value).isEmpty()
    }

    @Test
    fun undo_partOfMultiTargetDay_takesBackOne() = runTest {
        repeat(3) { checkIn(triple.id) }

        undo(triple.id)

        assertThat(repository.checkIns.value)
            .containsOnly(CheckIn(triple.id, TODAY, count = 2, target = 3))
    }

    @Test
    fun undo_emptyDay_staysEmpty() = runTest {
        val result = undo(single.id)

        assertThat(
            result,
        ).isEqualTo(Outcome.Success(CheckIn(single.id, TODAY, count = 0, target = 1)))
        assertThat(repository.checkIns.value).isEmpty()
    }

    @Test
    fun undo_dayFilledBeforeTargetWasLowered_becomesUnfilled() = runTest {
        repository.checkIns.value = listOf(CheckIn(triple.id, TODAY, count = 3, target = 3))
        repository.habits.value = listOf(single, triple.copy(dailyTarget = 2))

        val result = undo(triple.id)

        assertThat(
            result,
        ).isEqualTo(Outcome.Success(CheckIn(triple.id, TODAY, count = 1, target = 2)))
    }

    @Test
    fun undo_earlierDate_takesBackFromThatDay() = runTest {
        val yesterday = TODAY.minusDays(1)
        repository.checkIns.value = listOf(
            CheckIn(triple.id, yesterday, count = 2, target = 3),
            CheckIn(triple.id, TODAY, count = 1, target = 3),
        )

        undo(triple.id, yesterday)

        assertThat(repository.checkIns.value).containsOnly(
            CheckIn(triple.id, TODAY, count = 1, target = 3),
            CheckIn(triple.id, yesterday, count = 1, target = 3),
        )
    }

    @Test
    fun undo_dateAfterToday_takesBackFromToday() = runTest {
        repository.checkIns.value = listOf(CheckIn(single.id, TODAY, count = 1, target = 1))

        undo(single.id, TODAY.plusDays(1))

        assertThat(repository.checkIns.value).isEmpty()
    }

    @Test
    fun undo_deletedHabit_failsWithNotFound() = runTest {
        assertThat(undo(HabitId(99))).isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
    }
}

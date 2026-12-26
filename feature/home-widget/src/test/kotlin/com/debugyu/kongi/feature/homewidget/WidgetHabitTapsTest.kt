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

package com.debugyu.kongi.feature.homewidget

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.usecase.CheckInHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.UndoCheckInUseCase
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal class WidgetHabitTapsTest {

    // Thursday 2026-12-10, noon in Seoul.
    private val today = LocalDate.of(2026, 12, 10)
    private val clock = FakeAppClock(Instant.parse("2026-12-10T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val once = habit(id = 1, dailyTarget = 1)
    private val twice = habit(id = 2, dailyTarget = 2)
    private val habits = FakeHabitRepository(initialHabits = listOf(once, twice))
    private val taps = WidgetHabitTaps(
        checkInHabit = CheckInHabitUseCase(habits, clock),
        undoCheckIn = UndoCheckInUseCase(habits, clock),
        clock = clock,
    )

    private fun habit(id: Long, dailyTarget: Int) = Habit(
        id = HabitId(id),
        name = "습관 $id",
        icon = HabitIcon.WATER,
        schedule = Schedule.Daily,
        dailyTarget = dailyTarget,
        reminderTimes = emptyList(),
        archived = false,
        createdOn = today.minusDays(3),
    )

    @Test
    fun onTap_rowNotFilled_addsOneCompletion() = runTest {
        taps.onTap(twice.id, shownFilled = false, shownOn = today)

        assertThat(habits.checkIns.value)
            .containsExactly(CheckIn(twice.id, today, count = 1, target = 2))
    }

    @Test
    fun onTap_rowFilled_takesOneCompletionBack() = runTest {
        habits.checkIns.value = listOf(CheckIn(twice.id, today, count = 2, target = 2))

        taps.onTap(twice.id, shownFilled = true, shownOn = today)

        assertThat(habits.checkIns.value)
            .containsExactly(CheckIn(twice.id, today, count = 1, target = 2))
    }

    @Test
    fun onTap_twiceBeforeTheWidgetIsDrawnAgain_leavesTheDayFilled() = runTest {
        repeat(2) { taps.onTap(once.id, shownFilled = false, shownOn = today) }

        assertThat(habits.checkIns.value)
            .containsExactly(CheckIn(once.id, today, count = 1, target = 1))
    }

    @Test
    fun onTap_rowStillShowsYesterday_recordsNothing() = runTest {
        val outcome = taps.onTap(once.id, shownFilled = false, shownOn = today.minusDays(1))

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(habits.checkIns.value).isEmpty()
    }

    @Test
    fun onTap_habitDeletedMeanwhile_returnsNotFound() = runTest {
        habits.habits.value = listOf(twice)

        assertThat(taps.onTap(once.id, shownFilled = false, shownOn = today))
            .isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
    }

    @Test
    fun onTap_diskFull_returnsTheFailure() = runTest {
        habits.writeFailure = DataError.Local.DISK_FULL

        assertThat(taps.onTap(once.id, shownFilled = false, shownOn = today))
            .isEqualTo(Outcome.Failure(HabitError.DISK_FULL))
    }
}

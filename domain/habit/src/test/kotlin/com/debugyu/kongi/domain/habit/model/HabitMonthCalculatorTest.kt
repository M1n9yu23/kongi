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

package com.debugyu.kongi.domain.habit.model

import assertk.assertThat
import assertk.assertions.containsOnly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

internal class HabitMonthCalculatorTest {

    private val december: YearMonth = YearMonth.from(TODAY)

    @Test
    fun calculate_oneStatusPerDayOfTheMonth() {
        assertThat(calculate(habit(), month = YearMonth.of(2027, 2)).days).hasSize(28)
        assertThat(calculate(habit(), month = december).days).hasSize(31)
    }

    @Test
    fun calculate_filledDay_isFilled() {
        val month = calculate(habit(), filled(TODAY.minusDays(1)))

        assertThat(month.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.FILLED)
    }

    @Test
    fun calculate_dayShortOfItsTarget_isPartial() {
        val month = calculate(
            habit(dailyTarget = 3),
            listOf(CheckIn(HabitId(1), TODAY.minusDays(1), count = 2, target = 3)),
        )

        assertThat(month.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.PARTIAL)
    }

    @Test
    fun calculate_dayFilledAtAnOlderTarget_staysFilledAfterTheTargetRises() {
        val month = calculate(
            habit(dailyTarget = 3),
            listOf(CheckIn(HabitId(1), TODAY.minusDays(1), count = 1, target = 1)),
        )

        assertThat(month.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.FILLED)
    }

    @Test
    fun calculate_todayStarted_isPartialAndTodayOpen_isDue() {
        val started = calculate(
            habit(dailyTarget = 2),
            listOf(CheckIn(HabitId(1), TODAY, count = 1, target = 2)),
        )
        val open = calculate(habit())

        assertThat(started.on(TODAY)).isEqualTo(HabitDayStatus.PARTIAL)
        assertThat(open.on(TODAY)).isEqualTo(HabitDayStatus.DUE)
    }

    @Test
    fun calculate_pastScheduledDayWithoutCompletion_isMissed() {
        assertThat(calculate(habit()).on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.MISSED)
    }

    @Test
    fun calculate_checkInWithNoCompletionLeft_isMissed() {
        val month = calculate(
            habit(),
            listOf(CheckIn(HabitId(1), TODAY.minusDays(1), count = 0, target = 1)),
        )

        assertThat(month.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.MISSED)
    }

    @Test
    fun calculate_weeklySchedule_marksSkippedDaysNotDue() {
        // TODAY is a Thursday: Wednesday 12-09 is due, Tuesday 12-08 and Friday 12-11 are not.
        val month = calculate(habit(schedule = Schedule.Weekly(setOf(DayOfWeek.WEDNESDAY))))

        assertThat(month.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.MISSED)
        assertThat(month.on(TODAY.minusDays(2))).isEqualTo(HabitDayStatus.NOT_DUE)
        assertThat(month.on(TODAY.plusDays(1))).isEqualTo(HabitDayStatus.NOT_DUE)
        assertThat(month.on(TODAY.plusDays(6))).isEqualTo(HabitDayStatus.DUE)
    }

    @Test
    fun calculate_completionOnASkippedDay_isStillShown() {
        val month = calculate(
            habit(schedule = Schedule.Weekly(setOf(DayOfWeek.WEDNESDAY))),
            filled(TODAY.minusDays(2)),
        )

        assertThat(month.on(TODAY.minusDays(2))).isEqualTo(HabitDayStatus.FILLED)
    }

    @Test
    fun calculate_futureDays_areDueEvenWithAStrayCheckIn() {
        val month = calculate(habit(), filled(TODAY.plusDays(1)))

        assertThat(month.on(TODAY.plusDays(1))).isEqualTo(HabitDayStatus.DUE)
    }

    @Test
    fun calculate_daysBeforeCreation_areBeforeStartEvenWithACheckIn() {
        val month = calculate(habit(createdOn = TODAY.minusDays(2)), filled(TODAY.minusDays(3)))

        assertThat(month.on(TODAY.minusDays(3))).isEqualTo(HabitDayStatus.BEFORE_START)
        assertThat(month.on(december.atDay(1))).isEqualTo(HabitDayStatus.BEFORE_START)
        assertThat(month.on(TODAY.minusDays(2))).isEqualTo(HabitDayStatus.MISSED)
    }

    @Test
    fun calculate_archivedHabit_keepsItsPastAndExpectsNothingFromToday() {
        val month = calculate(habit(archived = true), filled(TODAY.minusDays(2)))

        assertThat(month.on(TODAY.minusDays(2))).isEqualTo(HabitDayStatus.FILLED)
        assertThat(month.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.MISSED)
        assertThat(month.on(TODAY)).isEqualTo(HabitDayStatus.NOT_DUE)
        assertThat(month.on(TODAY.plusDays(1))).isEqualTo(HabitDayStatus.NOT_DUE)
    }

    @Test
    fun calculate_monthBeforeCreation_isAllBeforeStart() {
        val month = calculate(habit(createdOn = TODAY), month = december.minusMonths(1))

        assertThat(month.days).containsOnly(HabitDayStatus.BEFORE_START)
    }

    @Test
    fun calculate_futureMonth_isAllDueForADailyHabit() {
        val month = calculate(habit(), month = december.plusMonths(1))

        assertThat(month.days).containsOnly(HabitDayStatus.DUE)
    }

    @Test
    fun calculate_ignoresOtherHabitsAndOtherMonths() {
        val month = calculate(
            habit(id = 1, createdOn = TODAY.minusDays(60)),
            listOf(
                CheckIn(HabitId(2), TODAY.minusDays(1), count = 1, target = 1),
                CheckIn(HabitId(1), december.minusMonths(1).atDay(1), count = 1, target = 1),
            ),
        )

        assertThat(month.on(TODAY.minusDays(1))).isEqualTo(HabitDayStatus.MISSED)
        assertThat(month.on(december.atDay(1))).isEqualTo(HabitDayStatus.MISSED)
    }

    private fun calculate(
        habit: Habit,
        checkIns: List<CheckIn> = emptyList(),
        month: YearMonth = december,
    ): HabitMonth = HabitMonthCalculator.calculate(habit, checkIns, month, TODAY)

    private fun filled(vararg dates: LocalDate): List<CheckIn> =
        dates.map { CheckIn(HabitId(1), it, count = 1, target = 1) }

    private fun HabitMonth.on(date: LocalDate): HabitDayStatus = days[date.dayOfMonth - 1]

    @Test
    fun calculate_timesPerWeek_showsWhatWasDoneAndNoDayMissedOrDue() {
        val habit = habit(schedule = Schedule.TimesPerWeek(3))
        val filled = TODAY.minusDays(2)
        val checkIns = listOf(CheckIn(habit.id, filled, count = 1, target = 1))

        val days =
            HabitMonthCalculator.calculate(habit, checkIns, YearMonth.from(TODAY), TODAY).days

        assertThat(days[filled.dayOfMonth - 1]).isEqualTo(HabitDayStatus.FILLED)
        assertThat(days.filterNot { it == HabitDayStatus.FILLED }.toSet())
            .isEqualTo(setOf(HabitDayStatus.NOT_DUE))
    }
}

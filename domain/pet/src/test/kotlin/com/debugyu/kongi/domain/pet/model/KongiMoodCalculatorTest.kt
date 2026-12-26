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

package com.debugyu.kongi.domain.pet.model

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.Schedule
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.DayOfWeek
import java.time.LocalTime

internal class KongiMoodCalculatorTest {

    private val first = habit(id = 1)
    private val second = habit(id = 2)

    private fun mood(
        vararg checkIns: CheckIn,
        habits: List<Habit> = listOf(first, second),
        time: LocalTime = LocalTime.NOON,
    ): KongiMood = KongiMoodCalculator.calculate(
        habits,
        checkIns.toList(),
        TODAY.atTime(time),
        DayOfWeek.SUNDAY,
    )

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(
        "22:59, Gloomy",
        "23:00, Asleep",
        "02:00, Asleep",
        "05:59, Asleep",
        "06:00, Gloomy",
    )
    fun calculate_aroundBedtimeAndWakeUp_sleepsOnlyAtNight(time: LocalTime, expected: KongiMood) {
        assertThat(mood(time = time)).isEqualTo(expected)
    }

    @Test
    fun calculate_everythingDoneButNight_isAsleep() {
        assertThat(mood(day(first, 0), day(second, 0), time = LocalTime.of(23, 30)))
            .isEqualTo(KongiMood.Asleep)
    }

    @Test
    fun calculate_everyHabitDueTodayFilled_isSparkling() {
        assertThat(mood(day(first, 0), day(second, 0))).isEqualTo(KongiMood.Sparkling)
    }

    @Test
    fun calculate_todayFilledByCurrentTargetAfterTargetLowered_isSparkling() {
        val lowered = first.copy(dailyTarget = 1)
        // Recorded while the target was 2.
        val checkIn = day(first.copy(dailyTarget = 2), 0, count = 1)

        assertThat(mood(checkIn, habits = listOf(lowered))).isEqualTo(KongiMood.Sparkling)
    }

    @Test
    fun calculate_nothingDueAtAll_isCalm() {
        assertThat(mood(habits = emptyList())).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_nothingDueTodayAndNoHistory_isCalmNotSparkling() {
        val weekly = habit(
            schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY)),
            createdOn = TODAY.minusDays(1),
        )

        assertThat(mood(habits = listOf(weekly))).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_morningWithNothingCheckedAfterTwoFullDays_isCheerful() {
        // 4 of 4 earlier slots; today's open habits do not count yet.
        val checkIns = arrayOf(day(first, 1), day(second, 1), day(first, 2), day(second, 2))

        assertThat(mood(*checkIns)).isEqualTo(KongiMood.Cheerful)
    }

    @Test
    fun calculate_rateExactlySixtyPercent_isCheerful() {
        // Earlier days: 2 of 4 filled. Today: 1 filled out of 2 due. Rate 3 / 5 = 60%.
        val checkIns = arrayOf(day(first, 1), day(first, 2), day(first, 0))

        assertThat(mood(*checkIns)).isEqualTo(KongiMood.Cheerful)
    }

    @Test
    fun calculate_rateJustUnderSixtyPercent_isCalm() {
        // 2 of 4 earlier slots, none today: 50%.
        val checkIns = arrayOf(day(first, 1), day(first, 2))

        assertThat(mood(*checkIns)).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_rateExactlyThirtyPercent_isCalm() {
        // Five habits over the two earlier days: 3 of 10 slots filled, none yet today.
        val habits = (1L..5L).map { habit(id = it) }
        val checkIns = arrayOf(day(habits[0], 1), day(habits[1], 1), day(habits[2], 2))

        assertThat(mood(*checkIns, habits = habits)).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_rateJustUnderThirtyPercent_isGloomy() {
        // 1 of 4 earlier slots: 25%.
        assertThat(mood(day(first, 2))).isEqualTo(KongiMood.Gloomy)
    }

    @Test
    fun calculate_gloomyThenOneCheckInToday_liftsToCalm() {
        val habits = (1L..5L).map { habit(id = it) }

        // 0 of 10 earlier slots, then 1 of 5 today: 1 / 11, still under 30%.
        assertThat(mood(habits = habits)).isEqualTo(KongiMood.Gloomy)
        assertThat(mood(day(habits[0], 0), habits = habits)).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_partialCountToday_doesNotLiftGloomy() {
        val twice = habit(id = 1, dailyTarget = 2)

        assertThat(mood(day(twice, 0, count = 1), habits = listOf(twice)))
            .isEqualTo(KongiMood.Gloomy)
    }

    @Test
    fun calculate_earlierDayAtRecordedTarget_countsByRecordedTarget() {
        // Filled at the target of 1 recorded then, although the habit now asks for 3.
        val raised = first.copy(dailyTarget = 3)
        // 1 of 2 earlier slots: 50%. By the current target it would be 0%.
        assertThat(mood(day(first, 1), habits = listOf(raised))).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_daysBeforeCreationAndUnscheduled_areNotMissed() {
        val newToday = habit(id = 1, createdOn = TODAY)
        val notThursday = habit(id = 2, schedule = Schedule.Weekly(setOf(DayOfWeek.FRIDAY)))

        // Nothing was due on the earlier days and today nothing is filled yet.
        assertThat(mood(habits = listOf(newToday, notThursday))).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_archivedHabit_isLeftOut() {
        val archived = second.copy(archived = true)

        assertThat(mood(day(first, 0), habits = listOf(first, archived)))
            .isEqualTo(KongiMood.Sparkling)
    }

    @Test
    fun calculate_checkInOlderThanWindow_isIgnored() {
        // Three days ago is outside the three days ending today.
        assertThat(mood(day(first, 3), day(second, 3))).isEqualTo(KongiMood.Gloomy)
    }

    /** The week began on Sunday the 6th, so on Thursday three days are left. */
    @Test
    fun calculate_timesPerWeekWithDaysToSpare_doesNotKeepTheDayFromSparkling() {
        val twice = habit(id = 2, schedule = Schedule.TimesPerWeek(2))
        val thrice = habit(id = 2, schedule = Schedule.TimesPerWeek(3))

        assertThat(mood(day(first, 0), habits = listOf(first, twice)))
            .isEqualTo(KongiMood.Sparkling)
        assertThat(mood(day(first, 0), habits = listOf(first, thrice)))
            .isNotEqualTo(KongiMood.Sparkling)
    }

    @Test
    fun calculate_timesPerWeekFilledToday_isSparkling() {
        val twice = habit(schedule = Schedule.TimesPerWeek(2))

        assertThat(mood(day(twice, 0), habits = listOf(twice))).isEqualTo(KongiMood.Sparkling)
    }

    @Test
    fun calculate_timesPerWeekLeftForLater_missesNothing() {
        val twice = habit(schedule = Schedule.TimesPerWeek(2))

        assertThat(mood(habits = listOf(twice))).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun calculate_timesPerWeekNeededDayPassed_countsAsMissed() {
        // Four a week, none done: Wednesday was the last day all four still fitted.
        val four = habit(schedule = Schedule.TimesPerWeek(4))

        assertThat(mood(habits = listOf(four))).isEqualTo(KongiMood.Gloomy)
    }
}

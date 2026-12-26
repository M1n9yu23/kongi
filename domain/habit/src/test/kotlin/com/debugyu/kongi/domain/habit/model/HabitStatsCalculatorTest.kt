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
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate

internal class HabitStatsCalculatorTest {

    private val daily = habit(id = 1, createdOn = TODAY.minusDays(DAYS_BEFORE_WINDOW))

    // TODAY is a Thursday, so the latest due days are Wed 12-09, Mon 12-07, Fri 12-04.
    private val monWedFri = habit(
        id = 1,
        schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)),
        createdOn = TODAY.minusDays(DAYS_BEFORE_WINDOW),
    )

    private val twiceAWeek = habit(
        id = 1,
        schedule = Schedule.TimesPerWeek(2),
        createdOn = TODAY.minusDays(DAYS_BEFORE_WINDOW),
    )

    @Test
    fun calculate_noCheckIns_hasNoStreaksAndCountsPastDueDays() {
        val stats = calculate(daily, emptyList())

        assertThat(stats).isEqualTo(
            HabitStats(
                currentStreak = 0,
                longestStreak = 0,
                recentFilledDays = 0,
                recentDueDays = 29,
            ),
        )
    }

    @Test
    fun calculate_filledUntilYesterdayAndTodayOpen_keepsStreak() {
        val stats =
            calculate(daily, filled(TODAY.minusDays(3), TODAY.minusDays(2), TODAY.minusDays(1)))

        assertThat(stats.currentStreak).isEqualTo(3)
        assertThat(stats.longestStreak).isEqualTo(3)
    }

    @Test
    fun calculate_filledToday_extendsStreak() {
        val stats = calculate(daily, filled(TODAY.minusDays(2), TODAY.minusDays(1), TODAY))

        assertThat(stats.currentStreak).isEqualTo(3)
    }

    @Test
    fun calculate_missedYesterday_resetsStreakToZero() {
        val stats = calculate(daily, filled(TODAY.minusDays(3), TODAY.minusDays(2)))

        assertThat(stats.currentStreak).isEqualTo(0)
        assertThat(stats.longestStreak).isEqualTo(2)
    }

    @Test
    fun calculate_filledTodayAfterMissedYesterday_startsNewStreak() {
        val stats = calculate(daily, filled(TODAY.minusDays(3), TODAY.minusDays(2), TODAY))

        assertThat(stats.currentStreak).isEqualTo(1)
        assertThat(stats.longestStreak).isEqualTo(2)
    }

    @Test
    fun calculate_brokenStreak_keepsLongestRun() {
        val longRun = (10L downTo 6L).map { TODAY.minusDays(it) }
        val stats =
            calculate(
                daily,
                filled(*longRun.toTypedArray(), TODAY.minusDays(2), TODAY.minusDays(1)),
            )

        assertThat(stats.currentStreak).isEqualTo(2)
        assertThat(stats.longestStreak).isEqualTo(5)
    }

    @Test
    fun calculate_weeklySchedule_skipsDaysThatAreNotDue() {
        val stats = calculate(monWedFri, filled(date(4), date(7), date(9)))

        assertThat(stats.currentStreak).isEqualTo(3)
    }

    @Test
    fun calculate_weeklySchedule_missedDueDayBreaksStreak() {
        // Friday 12-04 was due and left empty.
        val stats = calculate(monWedFri, filled(date(2), date(7), date(9)))

        assertThat(stats.currentStreak).isEqualTo(2)
        assertThat(stats.longestStreak).isEqualTo(2)
    }

    @Test
    fun calculate_checkInOnDayNotDue_neitherExtendsNorBreaksStreak() {
        // Tuesday 12-08 is not due.
        val stats = calculate(monWedFri, filled(date(7), date(8), date(9)))

        assertThat(stats.currentStreak).isEqualTo(2)
        assertThat(stats.recentFilledDays).isEqualTo(2)
    }

    @Test
    fun calculate_dayBelowRecordedTarget_isNotFilled() {
        val checkIns = listOf(
            CheckIn(daily.id, TODAY.minusDays(2), count = 2, target = 2),
            CheckIn(daily.id, TODAY.minusDays(1), count = 1, target = 2),
        )

        assertThat(calculate(daily, checkIns).currentStreak).isEqualTo(0)
    }

    @Test
    fun calculate_judgesPastDaysByRecordedTargetNotTheCurrentOne() {
        // Both days were filled at target 1; the target is 3 now.
        val raised = daily.copy(dailyTarget = 3)
        val checkIns = listOf(
            CheckIn(raised.id, TODAY.minusDays(2), count = 1, target = 1),
            CheckIn(raised.id, TODAY.minusDays(1), count = 1, target = 1),
        )

        assertThat(calculate(raised, checkIns).currentStreak).isEqualTo(2)
    }

    @Test
    fun calculate_ignoresDaysBeforeCreation() {
        val young = habit(id = 1, createdOn = TODAY.minusDays(2))
        val checkIns =
            filled(TODAY.minusDays(4), TODAY.minusDays(3), TODAY.minusDays(2), TODAY.minusDays(1))

        assertThat(calculate(young, checkIns)).isEqualTo(
            HabitStats(
                currentStreak = 2,
                longestStreak = 2,
                recentFilledDays = 2,
                recentDueDays = 2,
            ),
        )
    }

    @Test
    fun calculate_createdTodayAndOpen_hasNoDueDays() {
        val stats = calculate(habit(id = 1, createdOn = TODAY), emptyList())

        assertThat(stats).isEqualTo(
            HabitStats(
                currentStreak = 0,
                longestStreak = 0,
                recentFilledDays = 0,
                recentDueDays = 0,
            ),
        )
    }

    @Test
    fun calculate_createdTodayAndFilled_countsToday() {
        val stats = calculate(habit(id = 1, createdOn = TODAY), filled(TODAY))

        assertThat(stats).isEqualTo(
            HabitStats(
                currentStreak = 1,
                longestStreak = 1,
                recentFilledDays = 1,
                recentDueDays = 1,
            ),
        )
    }

    @Test
    fun calculate_createdAfterToday_hasNothing() {
        // The device clock went back after the habit was created.
        val stats = calculate(habit(id = 1, createdOn = TODAY.plusDays(1)), filled(TODAY))

        assertThat(stats).isEqualTo(
            HabitStats(
                currentStreak = 0,
                longestStreak = 0,
                recentFilledDays = 0,
                recentDueDays = 0,
            ),
        )
    }

    @Test
    fun calculate_ignoresCheckInsAfterToday() {
        // Written in a time zone ahead of the current one.
        val stats = calculate(daily, filled(TODAY.minusDays(1), TODAY.plusDays(1)))

        assertThat(stats.currentStreak).isEqualTo(1)
        assertThat(stats.recentFilledDays).isEqualTo(1)
    }

    @Test
    fun calculate_ignoresCheckInsOfOtherHabits() {
        val other = CheckIn(HabitId(2), TODAY.minusDays(1), count = 1, target = 1)

        assertThat(calculate(daily, listOf(other)).currentStreak).isEqualTo(0)
    }

    @Test
    fun calculate_archivedHabit_keepsItsStats() {
        val archived = daily.copy(archived = true)
        val stats = calculate(archived, filled(TODAY.minusDays(2), TODAY.minusDays(1)))

        assertThat(stats.currentStreak).isEqualTo(2)
        assertThat(stats.recentDueDays).isEqualTo(29)
    }

    @Test
    fun calculate_recentWindow_coversTheLastThirtyDaysWithToday() {
        val firstInWindow = TODAY.minusDays(HabitStats.RECENT_DAYS - 1L)
        val stats = calculate(daily, filled(firstInWindow.minusDays(1), firstInWindow))

        assertThat(stats.recentFilledDays).isEqualTo(1)
        assertThat(stats.recentDueDays).isEqualTo(29)
    }

    @Test
    fun calculate_recentWindow_countsTodayOnceFilled() {
        val stats = calculate(daily, filled(TODAY))

        assertThat(stats.recentFilledDays).isEqualTo(1)
        assertThat(stats.recentDueDays).isEqualTo(30)
    }

    @Test
    fun calculate_recentWindow_countsOnlyDueDays() {
        // Mon, Wed and Fri from 11-11 to 12-09: 13 due days, today (Thursday) is not due.
        val stats = calculate(monWedFri, filled(date(7), date(9)))

        assertThat(stats.recentFilledDays).isEqualTo(2)
        assertThat(stats.recentDueDays).isEqualTo(13)
    }

    @Test
    fun calculate_longHistory_findsLongestRun() {
        val old = habit(id = 1, createdOn = TODAY.minusDays(800))
        val run = (700L downTo 301L).map { TODAY.minusDays(it) }

        val stats = calculate(old, filled(*run.toTypedArray()))

        assertThat(stats.currentStreak).isEqualTo(0)
        assertThat(stats.longestStreak).isEqualTo(400)
    }

    /** Weeks run from Sunday; this one began on 6 December. */
    @Test
    fun calculate_timesPerWeek_countsWeeksInARowThatHadThemAll() {
        // Two each in the weeks of 22 and 29 November, one so far in this one.
        val stats = calculate(
            twiceAWeek,
            filled(november(23), november(27), november(30), date(5), date(7)),
        )

        assertThat(stats.currentStreak).isEqualTo(2)
        assertThat(stats.longestStreak).isEqualTo(2)
        assertThat(stats.thisWeek).isEqualTo(WeekProgress(filledDays = 1, target = 2))
    }

    @Test
    fun calculate_timesPerWeek_countsThisWeekOnceItIsDone() {
        val stats = calculate(twiceAWeek, filled(november(30), date(5), date(7), TODAY))

        assertThat(stats.currentStreak).isEqualTo(2)
    }

    @Test
    fun calculate_timesPerWeek_weekShortOfItsNumberBreaksTheStreak() {
        val stats = calculate(
            twiceAWeek,
            filled(november(16), november(17), november(23), november(24), date(1)),
        )

        assertThat(stats.currentStreak).isEqualTo(0)
        assertThat(stats.longestStreak).isEqualTo(2)
    }

    @Test
    fun calculate_timesPerWeek_rateIsOverFiveWeeksWithoutDaysBeyondTheNumber() {
        // The window starts on 8 November; 7 is outside it. Four in one week count as two.
        val stats = calculate(
            twiceAWeek,
            filled(november(7), november(9), november(10), november(11), november(12), date(7)),
        )

        assertThat(stats.recentFilledDays).isEqualTo(3)
        // Two for each of the four weeks that are over, and the one day of this week.
        assertThat(stats.recentDueDays).isEqualTo(9)
    }

    @Test
    fun calculate_timesPerWeekCreatedMidWeek_firstWeekCountsOnlyWhatWasFilled() {
        // Created on Friday 27 November, in the week of the 22nd.
        val young = twiceAWeek.copy(createdOn = november(27))

        val stats = calculate(young, filled(november(28), november(30), date(1)))

        assertThat(stats).isEqualTo(
            HabitStats(
                currentStreak = 1,
                longestStreak = 1,
                recentFilledDays = 3,
                recentDueDays = 3,
                thisWeek = WeekProgress(filledDays = 0, target = 2),
            ),
        )
    }

    @Test
    fun calculate_timesPerWeekCreatedToday_hasNoRateYet() {
        val stats = calculate(twiceAWeek.copy(createdOn = TODAY), emptyList())

        assertThat(stats.recentCompletionPercent).isNull()
    }

    @Test
    fun calculate_timesPerWeek_weeksFollowTheFirstDay() {
        // Sunday 6 and Monday 7: one week from Sunday on, two from Monday on.
        val days = filled(date(6), date(7))

        val fromSunday =
            HabitStatsCalculator.calculate(twiceAWeek, days, TODAY, DayOfWeek.SUNDAY)
        val fromMonday =
            HabitStatsCalculator.calculate(twiceAWeek, days, TODAY, DayOfWeek.MONDAY)

        assertThat(fromSunday.currentStreak).isEqualTo(1)
        assertThat(fromMonday.currentStreak).isEqualTo(0)
    }

    private fun calculate(habit: Habit, checkIns: List<CheckIn>): HabitStats =
        HabitStatsCalculator.calculate(habit, checkIns, TODAY, DayOfWeek.SUNDAY)

    private fun filled(vararg dates: LocalDate): List<CheckIn> =
        dates.map { CheckIn(HabitId(1), it, count = 1, target = 1) }

    /** Returns a date in December 2026, the month of [TODAY]. */
    private fun date(dayOfMonth: Int): LocalDate = TODAY.withDayOfMonth(dayOfMonth)

    private fun november(dayOfMonth: Int): LocalDate = LocalDate.of(2026, 11, dayOfMonth)

    private companion object {
        /** Old enough that the whole recent window lies after creation. */
        const val DAYS_BEFORE_WINDOW = 60L
    }
}

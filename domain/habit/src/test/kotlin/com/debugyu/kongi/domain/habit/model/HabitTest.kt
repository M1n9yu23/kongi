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

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.DayOfWeek

internal class HabitTest {

    @Test
    fun isDueOn_dailyHabit_isDueEveryDay() {
        val habit = habit(schedule = Schedule.Daily)

        (0L..6L).forEach { offset -> assertThat(habit.isDueOn(TODAY.plusDays(offset))).isTrue() }
    }

    @Test
    fun isDueOn_weeklyHabit_isDueOnlyOnChosenDays() {
        val habit = habit(schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)))

        assertThat(habit.isDueOn(TODAY)).isTrue() // Thursday
        assertThat(habit.isDueOn(TODAY.plusDays(1))).isFalse() // Friday
        assertThat(habit.isDueOn(TODAY.plusDays(4))).isTrue() // Monday
    }

    @Test
    fun isDueOn_dayItWasCreated_isDue() {
        assertThat(habit(createdOn = TODAY).isDueOn(TODAY)).isTrue()
    }

    @Test
    fun isDueOn_dayBeforeItWasCreated_isNotDue() {
        assertThat(habit(createdOn = TODAY).isDueOn(TODAY.minusDays(1))).isFalse()
    }

    @Test
    fun isDueOn_archivedHabit_isNeverDue() {
        assertThat(habit(archived = true).isDueOn(TODAY)).isFalse()
    }

    @Test
    fun isRecordableOn_fromCreationToToday_whateverTheScheduleOrArchive() {
        val habit = habit(
            schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY)),
            archived = true,
            createdOn = TODAY.minusDays(3),
        )

        assertThat(habit.isRecordableOn(TODAY.minusDays(4), TODAY)).isFalse()
        assertThat(habit.isRecordableOn(TODAY.minusDays(3), TODAY)).isTrue()
        assertThat(habit.isRecordableOn(TODAY, TODAY)).isTrue()
        assertThat(habit.isRecordableOn(TODAY.plusDays(1), TODAY)).isFalse()
    }

    @Test
    fun dayOn_nothingRecorded_isEmptyAtTheCurrentTarget() {
        val habit = habit(dailyTarget = 3)
        val yesterday = TODAY.minusDays(1)

        assertThat(habit.dayOn(yesterday, recorded = null, today = TODAY))
            .isEqualTo(CheckIn(habit.id, yesterday, count = 0, target = 3))
    }

    @Test
    fun dayOn_earlierDayWithCompletions_keepsItsRecordedTarget() {
        val habit = habit(dailyTarget = 5)
        val recorded = CheckIn(habit.id, TODAY.minusDays(1), count = 2, target = 2)

        assertThat(habit.dayOn(recorded.date, recorded, TODAY)).isEqualTo(recorded)
    }

    @Test
    fun dayOn_earlierDayUndoneToZero_takesTheCurrentTarget() {
        val habit = habit(dailyTarget = 5)
        val recorded = CheckIn(habit.id, TODAY.minusDays(1), count = 0, target = 2)

        assertThat(habit.dayOn(recorded.date, recorded, TODAY)).isEqualTo(recorded.copy(target = 5))
    }

    @Test
    fun dayOn_today_takesTheCurrentTarget() {
        val habit = habit(dailyTarget = 5)
        val recorded = CheckIn(habit.id, TODAY, count = 2, target = 2)

        assertThat(habit.dayOn(TODAY, recorded, TODAY)).isEqualTo(recorded.copy(target = 5))
    }

    @Test
    fun isExpectedOn_habitWithDaysOfItsOwn_isEveryDayItIsDue() {
        val habit = habit(schedule = Schedule.Weekly(setOf(DayOfWeek.THURSDAY)))

        assertThat(habit.isExpectedOn(TODAY, emptySet(), DayOfWeek.SUNDAY)).isTrue()
        assertThat(habit.isExpectedOn(TODAY.plusDays(1), emptySet(), DayOfWeek.SUNDAY)).isFalse()
    }

    /** The week runs from Sunday 6 to Saturday 12 December. */
    @Test
    fun isExpectedOn_timesPerWeek_isOnlyTheDaysTheWeekCannotDoWithout() {
        val habit = habit(schedule = Schedule.TimesPerWeek(3))
        fun expected(vararg filled: Int) = (6..12).filter { day ->
            habit.isExpectedOn(
                TODAY.withDayOfMonth(day),
                filled.map { TODAY.withDayOfMonth(it) }.toSet(),
                DayOfWeek.SUNDAY,
            )
        }

        // Nothing done: Thursday is the last day to start on, and after it three no longer fit.
        assertThat(expected()).containsExactly(10)
        // One done leaves two to do, so Friday is the last chance.
        assertThat(expected(7)).containsExactly(7, 11)
        // All three done: the rest is free, and a day beyond them still counts as done.
        assertThat(expected(6, 7, 8)).containsExactly(6, 7, 8)
        assertThat(expected(6, 7, 8, 12)).containsExactly(6, 7, 8, 12)
    }

    @Test
    fun isExpectedOn_sevenTimesPerWeek_isEveryDayUntilOneIsMissed() {
        val habit = habit(schedule = Schedule.TimesPerWeek(7))
        val sunday = TODAY.withDayOfMonth(6)

        assertThat(habit.isExpectedOn(sunday, emptySet(), DayOfWeek.SUNDAY)).isTrue()
        assertThat(habit.isExpectedOn(sunday.plusDays(1), setOf(sunday), DayOfWeek.SUNDAY)).isTrue()
        assertThat(habit.isExpectedOn(sunday.plusDays(1), emptySet(), DayOfWeek.SUNDAY)).isFalse()
    }

    @Test
    fun isExpectedOn_daysOfTheWeekBefore_doNotCountTowardsThisOne() {
        val habit = habit(schedule = Schedule.TimesPerWeek(3))
        val lastWeek = setOf(3, 4, 5).map { TODAY.withDayOfMonth(it) }.toSet()

        assertThat(habit.isExpectedOn(TODAY, lastWeek, DayOfWeek.SUNDAY)).isTrue()
    }

    @Test
    fun isExpectedOn_weekTheHabitWasCreatedIn_asksForNothing() {
        val tuesday = TODAY.withDayOfMonth(8)
        val habit = habit(schedule = Schedule.TimesPerWeek(3), createdOn = tuesday)

        assertThat(habit.isExpectedOn(TODAY, emptySet(), DayOfWeek.SUNDAY)).isFalse()
        assertThat(habit.isExpectedOn(TODAY, setOf(TODAY), DayOfWeek.SUNDAY)).isTrue()
        // With weeks from Tuesday on, it was there from the first day and Sunday 13 is needed.
        assertThat(habit.isExpectedOn(TODAY.plusDays(2), emptySet(), DayOfWeek.TUESDAY)).isTrue()
    }

    @Test
    fun isExpectedOn_archivedTimesPerWeek_isNever() {
        val habit = habit(schedule = Schedule.TimesPerWeek(3), archived = true)

        assertThat(habit.isExpectedOn(TODAY, setOf(TODAY), DayOfWeek.SUNDAY)).isFalse()
    }

    @Test
    fun isNeededOn_timesPerWeek_isTheSameBeforeAndAfterTheDayIsFilled() {
        val habit = habit(schedule = Schedule.TimesPerWeek(3))
        fun needed(vararg filled: Int) = (6..12).filter { day ->
            habit.isNeededOn(
                TODAY.withDayOfMonth(day),
                filled.map { TODAY.withDayOfMonth(it) }.toSet(),
                DayOfWeek.SUNDAY,
            )
        }

        // Thursday is the last day to start on, filled or not.
        assertThat(needed()).containsExactly(10)
        assertThat(needed(10)).containsExactly(10, 11)
        // Monday was the user's choice, so filling it does not make it needed.
        assertThat(needed(7)).containsExactly(11)
    }

    @Test
    fun weekProgressOn_countsTheFilledDaysOfThatWeek() {
        val habit = habit(schedule = Schedule.TimesPerWeek(2))
        val filled = setOf(5, 6, 8, 12, 13).map { TODAY.withDayOfMonth(it) }.toSet()

        val progress = habit.weekProgressOn(TODAY, filled, DayOfWeek.SUNDAY)

        assertThat(progress).isEqualTo(WeekProgress(filledDays = 3, target = 2))
        assertThat(progress?.isDone).isEqualTo(true)
    }

    @Test
    fun weekProgressOn_habitWithDaysOfItsOwn_isNull() {
        assertThat(habit().weekProgressOn(TODAY, setOf(TODAY), DayOfWeek.SUNDAY)).isNull()
    }

    @ParameterizedTest
    @ValueSource(ints = [0, 8])
    fun timesPerWeek_outsideAWeek_isRefused(times: Int) {
        assertFailure { Schedule.TimesPerWeek(times) }
            .isInstanceOf(IllegalArgumentException::class)
    }
}

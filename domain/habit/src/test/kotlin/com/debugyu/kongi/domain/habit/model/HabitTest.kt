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
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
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

    @ParameterizedTest(name = "target {0}, count {1} -> {2}")
    @CsvSource("1, 0, 1", "1, 1, 1", "3, 0, 1", "3, 2, 3", "3, 3, 3", "3, 5, 3")
    fun countAfterCheckIn_stopsAtDailyTarget(target: Int, current: Int, expected: Int) {
        assertThat(habit(dailyTarget = target).countAfterCheckIn(current)).isEqualTo(expected)
    }

    @ParameterizedTest(name = "target {0}, count {1} -> {2}")
    @CsvSource("1, 0, 0", "1, 1, 0", "3, 3, 2", "3, 1, 0", "3, 5, 2", "10, 10, 9")
    fun countAfterUndo_neverBelowZeroAndAlwaysUnfillsTheDay(
        target: Int,
        current: Int,
        expected: Int,
    ) {
        assertThat(habit(dailyTarget = target).countAfterUndo(current)).isEqualTo(expected)
    }
}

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

internal class CheckInTest {

    @Test
    fun isFilled_countBelowRecordedTarget_isFalse() {
        assertThat(CheckIn(HabitId(1), TODAY, count = 2, target = 3).isFilled).isFalse()
    }

    @Test
    fun isFilled_countAtRecordedTarget_isTrue() {
        assertThat(CheckIn(HabitId(1), TODAY, count = 3, target = 3).isFilled).isTrue()
    }

    @Test
    fun isFilled_judgedByRecordedTargetNotTheHabitsCurrentOne() {
        // Filled at target 1; the habit's target was raised to 3 later.
        val day = CheckIn(HabitId(1), TODAY.minusDays(1), count = 1, target = 1)

        assertThat(day.isFilled).isTrue()
    }

    @Test
    fun progressIsFilled_judgedByHabitsCurrentTarget() {
        assertThat(HabitProgress(habit(dailyTarget = 3), count = 1).isFilled).isFalse()
        assertThat(HabitProgress(habit(dailyTarget = 3), count = 3).isFilled).isTrue()
    }

    @ParameterizedTest(name = "{0}/{1} -> target {2} -> {3}/{2}")
    @CsvSource("1, 2, 1, 1", "1, 1, 3, 1", "3, 3, 1, 1", "3, 3, 2, 2", "0, 1, 3, 0")
    fun retargeted_keepsTheCountUpToTheNewTarget(
        count: Int,
        target: Int,
        newTarget: Int,
        expectedCount: Int,
    ) {
        val day = CheckIn(HabitId(1), TODAY, count, target)

        assertThat(
            day.retargeted(newTarget),
        ).isEqualTo(day.copy(count = expectedCount, target = newTarget))
    }

    @ParameterizedTest(name = "{0}/{1} -> {2}")
    @CsvSource("0, 1, 1", "1, 1, 1", "0, 3, 1", "2, 3, 3", "3, 3, 3", "5, 3, 3")
    fun plusOne_stopsAtTheTarget(count: Int, target: Int, expected: Int) {
        assertThat(CheckIn(HabitId(1), TODAY, count, target).plusOne().count).isEqualTo(expected)
    }

    @ParameterizedTest(name = "{0}/{1} -> {2}")
    @CsvSource("0, 1, 0", "1, 1, 0", "3, 3, 2", "1, 3, 0", "5, 3, 2", "10, 10, 9")
    fun minusOne_neverBelowZeroAndAlwaysUnfillsTheDay(count: Int, target: Int, expected: Int) {
        assertThat(CheckIn(HabitId(1), TODAY, count, target).minusOne().count).isEqualTo(expected)
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource("-1, 0", "0, 0", "7, 7", "99, 99", "100, 99")
    fun withCount_staysBetweenZeroAndTheTarget(newCount: Int, expected: Int) {
        val day = CheckIn(HabitId(1), TODAY, count = 5, target = 99)

        assertThat(day.withCount(newCount)).isEqualTo(day.copy(count = expected))
    }
}

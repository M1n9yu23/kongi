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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class HabitStatsTest {

    @Test
    fun recentCompletionPercent_noDueDays_isNull() {
        assertThat(stats(filled = 0, due = 0).recentCompletionPercent).isNull()
    }

    @ParameterizedTest(name = "{0}/{1} -> {2}%")
    @CsvSource(
        "0, 30, 0",
        "1, 30, 3",
        "15, 30, 50",
        "29, 30, 96",
        "30, 30, 100",
        "1, 1, 100",
        "2, 3, 66",
    )
    fun recentCompletionPercent_roundsDown(filled: Int, due: Int, percent: Int) {
        assertThat(stats(filled, due).recentCompletionPercent).isEqualTo(percent)
    }

    private fun stats(filled: Int, due: Int): HabitStats = HabitStats(
        currentStreak = 0,
        longestStreak = 0,
        recentFilledDays = filled,
        recentDueDays = due,
    )
}

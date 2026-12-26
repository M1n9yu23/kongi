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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.LocalTime

internal class KongiMoodAtTest {

    @ParameterizedTest(name = "{0}, today {2}/{1}, before {4}/{3} -> {5}")
    @CsvSource(
        // Nothing to judge, then everything done.
        "12:00, 0, 0, 0, 0, Calm",
        "12:00, 2, 2, 4, 0, Sparkling",
        // The rate counts what is filled today, but not what is still open.
        "12:00, 3, 0, 5, 3, Cheerful",
        "12:00, 3, 0, 10, 5, Calm",
        "12:00, 3, 0, 4, 1, Gloomy",
        "12:00, 3, 1, 4, 0, Calm",
        "12:00, 3, 2, 1, 0, Cheerful",
        // The night comes before all of it.
        "22:59, 2, 2, 4, 4, Sparkling",
        "23:00, 2, 2, 4, 4, Asleep",
        "05:59, 2, 0, 4, 0, Asleep",
        "06:00, 2, 0, 4, 0, Gloomy",
    )
    fun kongiMoodAt_counts_followTheRules(
        time: LocalTime,
        dueToday: Int,
        filledToday: Int,
        dueBefore: Int,
        filledBefore: Int,
        expected: KongiMood,
    ) {
        val mood = kongiMoodAt(
            time = time,
            today = KongiCare(due = dueToday, filled = filledToday),
            recentDays = KongiCare(due = dueBefore, filled = filledBefore),
        )

        assertThat(mood).isEqualTo(expected)
        assertThat(isKongiAsleepAt(time)).isEqualTo(expected == KongiMood.Asleep)
    }
}

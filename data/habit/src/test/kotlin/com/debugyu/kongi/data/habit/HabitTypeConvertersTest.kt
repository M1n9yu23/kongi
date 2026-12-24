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

package com.debugyu.kongi.data.habit

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import java.time.LocalTime

internal class HabitTypeConvertersTest {

    @Test
    fun textToTimes_oneTimeStoredByVersion010_isAListOfOne() {
        assertThat(HabitTypeConverters.textToTimes("21:00")).isEqualTo(listOf(LocalTime.of(21, 0)))
    }

    @Test
    fun times_severalOrNone_readBackAsWritten() {
        val times = listOf(LocalTime.of(7, 3), LocalTime.of(12, 0), LocalTime.of(23, 59))

        assertThat(HabitTypeConverters.timesToText(times)).isEqualTo("07:03,12:00,23:59")
        assertThat(HabitTypeConverters.textToTimes("07:03,12:00,23:59")).isEqualTo(times)
        assertThat(HabitTypeConverters.textToTimes(HabitTypeConverters.timesToText(null))).isNull()
    }
}

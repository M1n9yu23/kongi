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

package com.debugyu.kongi.feature.today.impl

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class KeepMonthWithDayTest {

    @Test
    fun keepMonthWithDay_monthBeforeDay_joinsThemWithNoBreakSpace() {
        assertThat(keepMonthWithDay("EEEE, MMMM d")).isEqualTo("EEEE, MMMM\u00A0d")
    }

    @Test
    fun keepMonthWithDay_dayBeforeMonth_joinsThemWithNoBreakSpace() {
        assertThat(keepMonthWithDay("EEEE d MMMM")).isEqualTo("EEEE d\u00A0MMMM")
    }

    @Test
    fun keepMonthWithDay_dayWithPeriodBeforeMonth_keepsThePeriod() {
        assertThat(keepMonthWithDay("EEEE, d. MMMM")).isEqualTo("EEEE, d.\u00A0MMMM")
    }

    @Test
    fun keepMonthWithDay_koreanPattern_joinsMonthAndDayOnly() {
        assertThat(keepMonthWithDay("MMMM d일 EEEE")).isEqualTo("MMMM\u00A0d일 EEEE")
    }

    @Test
    fun keepMonthWithDay_standaloneMonth_joinsThemWithNoBreakSpace() {
        assertThat(keepMonthWithDay("LLLL d")).isEqualTo("LLLL\u00A0d")
    }

    @Test
    fun keepMonthWithDay_textBetweenDayAndMonth_returnsPatternUnchanged() {
        assertThat(keepMonthWithDay("EEEE, d 'de' MMMM")).isEqualTo("EEEE, d 'de' MMMM")
    }

    @Test
    fun keepMonthWithDay_numericMonth_returnsPatternUnchanged() {
        assertThat(keepMonthWithDay("EEEE M d")).isEqualTo("EEEE M d")
    }
}

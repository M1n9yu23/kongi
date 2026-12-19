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

package com.debugyu.kongi.feature.homewidget

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import org.junit.jupiter.api.Test

internal class TodayWidgetProgressTest {

    @Test
    fun `the fraction is the share of due habits filled`() {
        assertThat(TodayWidgetProgress(filled = 1, due = 4).fraction).isEqualTo(0.25f)
        assertThat(TodayWidgetProgress(filled = 0, due = 3).fraction).isEqualTo(0f)
        assertThat(TodayWidgetProgress(filled = 3, due = 3).fraction).isEqualTo(1f)
    }

    @Test
    fun `progress needs a habit due`() {
        assertFailure { TodayWidgetProgress(filled = 0, due = 0) }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun `cannot fill more than is due`() {
        assertFailure { TodayWidgetProgress(filled = 3, due = 2) }
            .isInstanceOf<IllegalArgumentException>()
        assertFailure { TodayWidgetProgress(filled = -1, due = 2) }
            .isInstanceOf<IllegalArgumentException>()
    }
}

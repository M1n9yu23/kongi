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

package com.debugyu.kongi.feature.weartile

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThan
import org.junit.jupiter.api.Test

internal class TodayTileFitTest {

    private fun heightFor(vararg below: BelowRoom) =
        roomHeightOnRoundScreen(diameterPx = 454f, topPx = 28f, below = below.toList())

    @Test
    fun roomHeight_nothingWide_reachesTheBottomOfTheScreen() {
        assertThat(heightFor(BelowRoom(widthPx = 0f, bottomPx = 40f))).isEqualTo(454 - 28 - 40)
    }

    @Test
    fun roomHeight_wideLine_endsWhereTheScreenIsStillThatWide() {
        // 2 * sqrt(227² - 150²) of the screen is 340 px wide, 150 px below the middle.
        val height = heightFor(BelowRoom(widthPx = 340.7f, bottomPx = 41f))

        assertThat(28 + height + 41 - 227).isBetween(149, 150)
    }

    @Test
    fun roomHeight_secondLine_takesItsPlaceFromTheRoom() {
        val line = BelowRoom(widthPx = 300f, bottomPx = 41f)

        assertThat(heightFor(line, line.copy(bottomPx = 76f))).isEqualTo(heightFor(line) - 35)
    }

    @Test
    fun roomHeight_widerThanTheScreen_endsAtTheMiddle() {
        val height = heightFor(BelowRoom(widthPx = 900f, bottomPx = 41f))

        assertThat(height).isLessThan(227)
        assertThat(28 + height + 41).isEqualTo(227)
    }
}

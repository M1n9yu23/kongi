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

package com.debugyu.kongi.core.pixelart

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import assertk.assertThat
import assertk.assertions.isCloseTo
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class PixelFontTest {

    @ParameterizedTest(name = "{0} sp at {1}x, font scale {2}, is {3} px")
    @CsvSource(
        "16, 2.625, 1.0, 48", // Pixel 6a: 42 px is halfway, rounds up
        "14, 2.625, 1.0, 36", // 36.75 px
        "12, 2.625, 1.0, 36", // 31.5 px
        "24, 2.625, 1.0, 60", // 63 px
        "16, 3.0, 1.0, 48", // already on the grid
        "16, 2.0, 1.0, 36", // 32 px
        "15, 2.0, 1.0, 36", // the watch: 30 px is halfway, rounds up
        "4, 1.0, 1.0, 12", // never smaller than one font pixel per device pixel
    )
    fun snappedToFontGrid_defaultFontSize_movesToNearestMultipleOf12Px(
        sizeSp: Float,
        density: Float,
        fontScale: Float,
        expectedPx: Float,
    ) {
        val screen = Density(density, fontScale)

        val snapped = TextStyle(fontSize = sizeSp.sp).snappedToFontGrid(screen)

        assertThat(with(screen) { snapped.fontSize.toPx() }).isCloseTo(expectedPx, PX_TOLERANCE)
    }

    @ParameterizedTest(name = "{0} sp at {1}x, font scale {2}, is {3} px")
    @CsvSource(
        "16, 2.0, 1.24, 48", // the watch's largest text: nearest would stay at 36, the default
        "12, 2.0, 1.24, 36", // nearest would stay at 24
        "10, 2.0, 1.24, 36", // nearest would stay at 24
        "16, 3.0, 1.5, 72", // already on the grid, so no extra cell
    )
    fun snappedToFontGrid_largerFontSetting_roundsUp(
        sizeSp: Float,
        density: Float,
        fontScale: Float,
        expectedPx: Float,
    ) {
        val screen = Density(density, fontScale)

        val snapped = TextStyle(fontSize = sizeSp.sp).snappedToFontGrid(screen)

        assertThat(with(screen) { snapped.fontSize.toPx() }).isCloseTo(expectedPx, PX_TOLERANCE)
    }

    /** Sizes are asked for through [Density], which scales large sizes less, as Android 14 does. */
    @ParameterizedTest(name = "at {0}x")
    @ValueSource(floats = [2.0f, 2.625f, 3.0f])
    fun snappedToFontGrid_largerFontSetting_isNeverSmallerThanAsked(density: Float) {
        val sizes = 10..24
        val scales = listOf(1.06f, 1.12f, 1.15f, 1.24f, 1.3f, 1.5f, 1.8f, 2f)

        val tooSmall = sizes.flatMap { sizeSp ->
            scales.mapNotNull { fontScale ->
                val screen = Density(density, fontScale)
                val asked = with(screen) { sizeSp.sp.toPx() }
                val snapped = with(screen) {
                    TextStyle(fontSize = sizeSp.sp).snappedToFontGrid(screen).fontSize.toPx()
                }
                "$sizeSp sp at $fontScale".takeIf { snapped < asked - PX_TOLERANCE }
            }
        }

        assertThat(tooSmall).isEmpty()
    }

    @Test
    fun snappedToFontGrid_largerFontSetting_staysLarger() {
        val normal = Density(2.625f, fontScale = 1f)
        val large = Density(2.625f, fontScale = 2f)
        val style = TextStyle(fontSize = 16.sp)

        val normalPx = with(normal) { style.snappedToFontGrid(normal).fontSize.toPx() }
        val largePx = with(large) { style.snappedToFontGrid(large).fontSize.toPx() }

        assertThat(largePx).isGreaterThan(normalPx)
    }

    @Test
    fun style_lineHeight_followsTheSnappedSize() {
        val screen = Density(2.625f)

        val body = PixelFont.style(16.sp).snappedToFontGrid(screen)

        // 1.5 em of 48 px: 72 px, so the 2 spare font pixels above and below stay whole.
        val lineHeightPx = with(screen) { body.fontSize.toPx() } * body.lineHeight.value
        assertThat(lineHeightPx).isCloseTo(72f, PX_TOLERANCE)
        assertThat(body.lineHeight.isEm).isEqualTo(true)
    }

    @ParameterizedTest(name = "weight {0} is drawn at {1}")
    @CsvSource("100, 400", "400, 400", "499, 400", "500, 700", "600, 700", "700, 700", "900, 700")
    fun style_weight_snapsToTheTwoFaces(weight: Int, expected: Int) {
        val style = PixelFont.style(16.sp, FontWeight(weight))

        assertThat(style.fontWeight).isEqualTo(FontWeight(expected))
    }

    private companion object {
        const val PX_TOLERANCE = 0.01f
    }
}

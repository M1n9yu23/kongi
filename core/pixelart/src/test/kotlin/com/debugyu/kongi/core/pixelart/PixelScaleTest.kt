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

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class PixelScaleTest {

    @ParameterizedTest(name = "{0} dp at {1}x is {2} px")
    @CsvSource(
        "2, 2.625, 5", // Pixel 6a: 5.25 px rounds down
        "4, 2.625, 10", // 10.5 px
        "2, 3.0, 6", // exactly 6, must not become 5
        "2, 3.5, 7",
        "2, 1.0, 2",
        "1, 0.75, 1", // 0.75 px is still at least one device pixel
        "0, 2.0, 1",
    )
    fun unitPx_roundsDownToWholeDevicePixels(sizeDp: Float, density: Float, expected: Int) {
        assertThat(PixelScale.unitPx(sizeDp.dp, Density(density))).isEqualTo(expected)
    }

    @Test
    fun fit_roomForPreferred_returnsPreferred() {
        val scale = PixelScale.fit(32, 32, preferred = 10, maxWidth = 1080, maxHeight = 2400)

        assertThat(scale).isEqualTo(10)
    }

    @Test
    fun fit_narrowSpace_stepsDownWholeScales() {
        // 32 x 10 = 320 px does not fit in 300; 9 x 32 = 288 does.
        val scale = PixelScale.fit(32, 32, preferred = 10, maxWidth = 300, maxHeight = 2400)

        assertThat(scale).isEqualTo(9)
    }

    @Test
    fun fit_heightIsTheLimit_usesHeight() {
        val scale = PixelScale.fit(16, 32, preferred = 10, maxWidth = 1000, maxHeight = 100)

        assertThat(scale).isEqualTo(3)
    }

    @Test
    fun fit_tooSmallForScaleOne_returnsOne() {
        val scale = PixelScale.fit(32, 32, preferred = 4, maxWidth = 10, maxHeight = 10)

        assertThat(scale).isEqualTo(1)
    }

    @Test
    fun fit_unboundedConstraints_returnsPreferred() {
        val scale = PixelScale.fit(32, 32, preferred = 5, Int.MAX_VALUE, Int.MAX_VALUE)

        assertThat(scale).isEqualTo(5)
    }

    @Test
    fun fit_emptyArt_throws() {
        assertFailure { PixelScale.fit(0, 32, preferred = 1, maxWidth = 10, maxHeight = 10) }
            .isInstanceOf<IllegalArgumentException>()
    }

    @ParameterizedTest(name = "{0} px snaps to {2} with a {1} px unit")
    @CsvSource(
        "0.0, 5, 0",
        "2.4, 5, 0",
        "2.6, 5, 5",
        "12.4, 5, 10",
        "-7.6, 5, -10",
    )
    fun snap_roundsToNearestUnit(px: Float, unitPx: Int, expected: Int) {
        assertThat(PixelScale.snap(px, unitPx)).isEqualTo(expected)
    }

    @Test
    fun snap_zeroUnit_throws() {
        assertFailure { PixelScale.snap(1f, 0) }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun fillPx_zero_isEmpty() {
        assertThat(PixelScale.fillPx(progress = 0f, widthPx = 100, unitPx = 5)).isEqualTo(0)
    }

    @Test
    fun fillPx_done_isTheWholeWidthEvenOffTheGrid() {
        // 103 px is 20 cells and 3 px; a finished bar fills the 3 px too.
        assertThat(PixelScale.fillPx(progress = 1f, widthPx = 103, unitPx = 5)).isEqualTo(103)
    }

    @Test
    fun fillPx_half_isHalfTheCells() {
        assertThat(PixelScale.fillPx(progress = 0.5f, widthPx = 100, unitPx = 5)).isEqualTo(50)
    }

    @Test
    fun fillPx_roundsToWholeCells() {
        // 0.33 of 20 cells is 6.6 cells, shown as 7.
        assertThat(PixelScale.fillPx(progress = 0.33f, widthPx = 100, unitPx = 5)).isEqualTo(35)
    }

    @Test
    fun fillPx_barelyStarted_showsOneCell() {
        assertThat(PixelScale.fillPx(progress = 0.001f, widthPx = 100, unitPx = 5)).isEqualTo(5)
    }

    @Test
    fun fillPx_almostDone_leavesOneCellEmpty() {
        assertThat(PixelScale.fillPx(progress = 0.999f, widthPx = 100, unitPx = 5)).isEqualTo(95)
    }

    @Test
    fun fillPx_narrowerThanACell_isEmpty() {
        assertThat(PixelScale.fillPx(progress = 0.5f, widthPx = 4, unitPx = 5)).isEqualTo(0)
    }

    @Test
    fun fillPx_oneCell_fillsFromHalfway() {
        assertThat(PixelScale.fillPx(progress = 0.4f, widthPx = 5, unitPx = 5)).isEqualTo(0)
        assertThat(PixelScale.fillPx(progress = 0.5f, widthPx = 5, unitPx = 5)).isEqualTo(5)
    }

    @Test
    fun fillPx_notANumber_isEmpty() {
        assertThat(PixelScale.fillPx(progress = Float.NaN, widthPx = 100, unitPx = 5)).isEqualTo(0)
    }
}

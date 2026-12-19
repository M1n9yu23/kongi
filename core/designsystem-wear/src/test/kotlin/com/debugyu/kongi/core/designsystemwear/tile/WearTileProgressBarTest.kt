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

package com.debugyu.kongi.core.designsystemwear.tile

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.pixelart.PixelGrid
import org.junit.jupiter.api.Test

internal class WearTileProgressBarTest {

    @Test
    fun grid_halfDone_fillsHalfTheInsideFromTheLeft() {
        val grid = progressBarGrid(progress = 0.5f, widthUnits = 6)

        assertThat(grid.rows()).containsExactly(
            ".oooo.",
            "offtto",
            "offtto",
            "offtto",
            "offtto",
            ".oooo.",
        )
    }

    @Test
    fun grid_justStarted_fillsOneUnit() {
        val grid = progressBarGrid(progress = 0.01f, widthUnits = 12)

        assertThat(grid.rows()[1]).isEqualTo("ofttttttttto")
    }

    @Test
    fun grid_almostDone_leavesOneUnit() {
        val grid = progressBarGrid(progress = 0.99f, widthUnits = 12)

        assertThat(grid.rows()[1]).isEqualTo("offfffffffto")
    }

    @Test
    fun grid_done_fillsTheInside() {
        val grid = progressBarGrid(progress = 1f, widthUnits = 5)

        assertThat(grid.rows()[1]).isEqualTo("offfo")
    }

    @Test
    fun grid_nothingDone_isAllTrack() {
        val grid = progressBarGrid(progress = 0f, widthUnits = 5)

        assertThat(grid.rows()[1]).isEqualTo("ottto")
    }

    private fun PixelGrid.rows(): List<String> =
        List(height) { y -> String(CharArray(width) { x -> this[x, y] }) }
}

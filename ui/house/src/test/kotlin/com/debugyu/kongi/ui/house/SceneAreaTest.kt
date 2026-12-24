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

package com.debugyu.kongi.ui.house

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThan
import assertk.assertions.isNull
import com.debugyu.kongi.core.pixelart.PixelGrid
import org.junit.jupiter.api.Test

internal class SceneAreaTest {

    @Test
    fun paintedAreas_blanket_coverEachPaintedPixelOnce() {
        val blanket = FurnitureArt.Blanket

        val canvas = SceneCanvas(columns = 0..60, rows = -20..20)
        canvas.draw(blanket, left = 3, top = -13)

        val areas = canvas.paintedAreas()

        val covered = areas.flatMap { area ->
            area.rows.flatMap { row -> area.columns.map { column -> column to row } }
        }
        val painted = (0 until blanket.height).flatMap { y ->
            (0 until blanket.width)
                .filter { x -> blanket[x, y] != PixelGrid.TRANSPARENT }
                .map { x -> 3 + x to -13 + y }
        }
        assertThat(covered.sortedWith(ByRow)).isEqualTo(painted.sortedWith(ByRow))
        assertThat(areas.size).isLessThan(blanket.height)
    }

    @Test
    fun paintedAreas_sameColumnsAfterAGap_areTwo() {
        val grid = PixelGrid.parse(
            """
                oo.
                oo.
                ...
                oo.
            """,
        )

        val canvas = SceneCanvas(columns = 0..2, rows = 0..3)
        canvas.draw(grid, left = 0, top = 0)

        assertThat(canvas.paintedAreas()).containsExactly(
            SceneArea(columns = 0..1, rows = 0..1),
            SceneArea(columns = 0..1, rows = 3..3),
        )
    }

    @Test
    fun within_elsewhere_isNull() {
        val area = SceneArea(columns = 3..9, rows = -5..2)

        assertThat(area.within(columns = 0..4, rows = 0..40))
            .isEqualTo(SceneArea(columns = 3..4, rows = 0..2))
        assertThat(area.within(columns = 0..4, rows = 3..40)).isNull()
    }

    /** The last column of the canvas closes a rectangle that nothing else would. */
    @Test
    fun paintedAreas_upToTheEdge_areWhole() {
        val canvas = SceneCanvas(columns = -2..3, rows = 5..6)
        canvas.paint { column, _ -> if (column == 0) PixelGrid.TRANSPARENT else 'o' }

        assertThat(canvas.paintedAreas()).containsExactly(
            SceneArea(columns = -2..-1, rows = 5..6),
            SceneArea(columns = 1..3, rows = 5..6),
        )
    }

    private companion object {
        val ByRow = compareBy<Pair<Int, Int>>({ it.second }, { it.first })
    }
}

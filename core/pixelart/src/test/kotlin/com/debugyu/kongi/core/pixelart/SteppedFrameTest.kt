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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

class SteppedFrameTest {

    @Test
    fun insideBox_twoSteps_isOneUnitInWithOneStepFewer() {
        val box = insideBox(Size(40f, 30f), steps = 2, unitPx = 5)

        val expected = InsideBox(topLeft = Offset(5f, 5f), size = Size(30f, 20f), steps = 1)
        assertThat(box).isEqualTo(expected)
    }

    @Test
    fun insideBox_oneStep_isASquareCorneredBox() {
        val box = insideBox(Size(20f, 10f), steps = 1, unitPx = 2)

        val expected = InsideBox(topLeft = Offset(2f, 2f), size = Size(16f, 6f), steps = 0)
        assertThat(box).isEqualTo(expected)
    }

    @Test
    fun insideBox_noSteps_staysSquare() {
        val box = insideBox(Size(20f, 10f), steps = 0, unitPx = 2)

        assertThat(box?.steps).isEqualTo(0)
    }

    @Test
    fun insideBox_twoUnitsAcross_isNull() {
        assertThat(insideBox(Size(10f, 40f), steps = 1, unitPx = 5)).isNull()
    }

    @Test
    fun insideBox_innerStairs_meetTheBorderStairsDiagonally() {
        // Each inner stair corner sits one unit right of the matching outer one, so every row of
        // the stairs has exactly one unit of border.
        val outer = steppedCornerOutline(Size(40f, 40f), steps = 2, unitPx = 5)
        val box = insideBox(Size(40f, 40f), steps = 2, unitPx = 5)!!
        val inner = steppedCornerOutline(box.size, box.steps, unitPx = 5).map { it + box.topLeft }

        assertThat(outer.take(3)).containsExactly(Offset(0f, 10f), Offset(5f, 10f), Offset(5f, 5f))
        assertThat(
            inner.take(3),
        ).containsExactly(Offset(5f, 10f), Offset(10f, 10f), Offset(10f, 5f))
    }

    @Test
    fun border_twoSteps_isOneUnitThinAlongTheStairs() {
        val drawn = paint(SteppedFrame.border(Size(8f, 6f), steps = 2, unitPx = 1))

        assertThat(drawn).containsExactly(
            "..####..",
            ".#....#.",
            "#......#",
            "#......#",
            ".#....#.",
            "..####..",
        )
    }

    @Test
    fun fill_isTheBorderAndTheInsideWithoutOverlap() {
        for (steps in 0..3) {
            for (height in 1..9) {
                val size = Size(12f, height.toFloat())
                val parts = SteppedFrame.border(size, steps, unitPx = 1) +
                    SteppedFrame.inside(size, steps, unitPx = 1)

                assertThat(
                    paint(parts),
                ).isEqualTo(paint(SteppedFrame.fill(size, steps, unitPx = 1)))
            }
        }
    }

    @Test
    fun fill_topLeft_movesEveryRectangle() {
        val moved = SteppedFrame.fill(Size(20f, 20f), steps = 1, unitPx = 5, Offset(3f, 7f))

        assertThat(moved.first()).isEqualTo(Rect(8f, 7f, 18f, 12f))
    }

    @Test
    fun fill_noSpace_isEmpty() {
        assertThat(SteppedFrame.fill(Size.Zero, steps = 2, unitPx = 5)).isEmpty()
    }

    /** Draws [rects] on a grid of whole pixels, failing where two of them overlap. */
    private fun paint(rects: List<Rect>): List<String> {
        val width = rects.maxOf { it.right }.toInt()
        val height = rects.maxOf { it.bottom }.toInt()
        return List(height) { y ->
            List(width) { x ->
                val covering = rects.count { it.contains(Offset(x + HALF, y + HALF)) }
                check(covering <= 1) { "$covering rectangles cover ($x, $y)" }
                if (covering == 1) '#' else '.'
            }.joinToString("")
        }
    }

    private companion object {
        /** From a pixel's corner to its middle. */
        const val HALF = 0.5f
    }
}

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

package com.debugyu.kongi.feature.decorate.impl.component

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test

internal class ToolboxPlacementTest {

    private val bounds = IntRect(20, 60, 1060, 950)
    private val size = IntSize(400, 120)

    private fun place(
        target: IntRect,
        others: List<IntRect> = emptyList(),
        box: IntSize = size,
        face: IntRect? = null,
        controls: IntRect? = null,
    ) = placeToolbox(box, target, face, others, bounds, gap = 20, tailMargin = 40, controls)

    private fun ToolboxPlacement.box(size: IntSize) = IntRect(offset, size)

    @Test
    fun place_nothingAround_goesAboveTheMiddleOfTheTarget() {
        val placement = place(IntRect(500, 400, 600, 500))

        assertThat(placement.isAbove).isTrue()
        assertThat(placement.box(size)).isEqualTo(IntRect(350, 260, 750, 380))
        assertThat(placement.tailX).isEqualTo(200)
    }

    @Test
    fun place_somethingAbove_goesBelow() {
        val above = IntRect(0, 200, 1080, 390)

        val placement = place(IntRect(500, 400, 600, 500), others = listOf(above))

        assertThat(placement.isAbove).isFalse()
        assertThat(placement.offset.y).isEqualTo(520)
    }

    @Test
    fun place_somethingAboveOnOneSide_slidesToTheOther() {
        val aboveRight = IntRect(620, 200, 1080, 390)
        val below = IntRect(0, 510, 1080, 900)

        val placement = place(IntRect(500, 400, 600, 500), others = listOf(aboveRight, below))

        assertThat(placement.isAbove).isTrue()
        assertThat(placement.box(size).overlaps(aboveRight)).isFalse()
        assertThat(placement.offset.x + placement.tailX).isEqualTo(550)
    }

    @Test
    fun place_faceAbove_goesBelowOverSomethingLarger() {
        val face = IntRect(520, 300, 580, 380)
        val below = IntRect(0, 510, 1080, 900)

        val placement = place(IntRect(500, 400, 600, 500), others = listOf(below), face = face)

        assertThat(placement.isAbove).isFalse()
    }

    /** What is under them cannot be tapped, which is worse than hiding a face. */
    @Test
    fun place_controlsAboveAndFaceBelow_goesBelow() {
        val controls = IntRect(400, 200, 700, 390)
        val face = IntRect(480, 520, 620, 640)

        val placement = place(IntRect(500, 400, 600, 500), face = face, controls = controls)

        assertThat(placement.box(size).overlaps(controls)).isFalse()
    }

    /** On something at the very front there is no room below, and the face is right behind it. */
    @Test
    fun place_faceAboveAndNoRoomBelow_pointsAtASideOfTheTarget() {
        val target = IntRect(420, 800, 680, 940)
        val face = IntRect(480, 650, 620, 780)

        val placement = place(target, face = face)

        val box = placement.box(size)
        assertThat(box.overlaps(face)).isFalse()
        assertThat(bounds.intersect(box)).isEqualTo(box)
        assertThat(placement.offset.x + placement.tailX).isBetween(target.left, target.right)
    }

    @Test
    fun place_targetAtAnyEdge_staysInBoundsOffTheTargetAndPointsAtIt() {
        for (x in 0..1000 step 40) {
            for (y in 60..850 step 40) {
                val target = IntRect(x, y, x + 80, y + 100)
                val placement = place(target)
                val box = placement.box(size)

                assertThat(bounds.intersect(box), "$target").isEqualTo(box)
                assertThat(box.overlaps(target), "$target").isFalse()
                assertThat(placement.offset.x + placement.tailX, "$target")
                    .isBetween(target.left, target.right)
            }
        }
    }

    /** A tall piece in a low window leaves no room on either side; the box is still on the screen. */
    @Test
    fun place_noRoomAboveOrBelow_staysInBounds() {
        val placement = place(IntRect(500, 70, 600, 940))

        assertThat(placement.offset.y).isEqualTo(bounds.top)
    }

    @Test
    fun place_boxWiderThanTheScene_startsAtTheLeftEdge() {
        val placement = place(IntRect(500, 400, 600, 500), box = IntSize(1200, 200))

        assertThat(placement.offset.x).isEqualTo(bounds.left)
    }
}

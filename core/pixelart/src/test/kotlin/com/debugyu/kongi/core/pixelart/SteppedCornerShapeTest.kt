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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import org.junit.jupiter.api.Test

class SteppedCornerShapeTest {

    @Test
    fun outline_oneStep_cutsOneUnitFromEachCorner() {
        val points = steppedCornerOutline(Size(20f, 10f), steps = 1, unitPx = 2)

        assertThat(points).containsExactly(
            Offset(0f, 2f), Offset(2f, 2f), Offset(2f, 0f),
            Offset(18f, 0f), Offset(18f, 2f), Offset(20f, 2f),
            Offset(20f, 8f), Offset(18f, 8f), Offset(18f, 10f),
            Offset(2f, 10f), Offset(2f, 8f), Offset(0f, 8f),
        )
    }

    @Test
    fun outline_twoSteps_climbsOneUnitAtATime() {
        val points = steppedCornerOutline(Size(40f, 40f), steps = 2, unitPx = 5)

        // Top-left corner only: up the left edge to 10, then stairs of 5 x 5 to the top edge.
        assertThat(points.take(5)).containsExactly(
            Offset(0f, 10f),
            Offset(5f, 10f),
            Offset(5f, 5f),
            Offset(10f, 5f),
            Offset(10f, 0f),
        )
    }

    @Test
    fun outline_everyEdgeIsHorizontalOrVertical() {
        val points = steppedCornerOutline(Size(57f, 31f), steps = 3, unitPx = 5)

        (points + points.first()).zipWithNext().forEach { (a, b) ->
            assertThat(a.x == b.x || a.y == b.y).isEqualTo(true)
        }
    }

    @Test
    fun outline_tooSmallForAllSteps_keepsTheStepsThatFit() {
        // 12 px tall holds one 5 px stair top and bottom, not two.
        val points = steppedCornerOutline(Size(100f, 12f), steps = 2, unitPx = 5)

        assertThat(points.size).isEqualTo(12)
    }

    @Test
    fun outline_noRoomForAStep_isTheFourCorners() {
        val points = steppedCornerOutline(Size(9f, 30f), steps = 2, unitPx = 5)

        assertThat(points).containsExactly(
            Offset(0f, 0f),
            Offset(9f, 0f),
            Offset(9f, 30f),
            Offset(0f, 30f),
        )
    }

    @Test
    fun outline_zeroSteps_isTheFourCorners() {
        val points = steppedCornerOutline(Size(20f, 20f), steps = 0, unitPx = 5)

        assertThat(points.size).isEqualTo(4)
    }

    @Test
    fun init_negativeSteps_throws() {
        assertFailure { SteppedCornerShape(steps = -1, unit = 2.dp) }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun equals_sameStepsAndUnit_isEqual() {
        assertThat(SteppedCornerShape(2, 2.dp)).isEqualTo(SteppedCornerShape(2, 2.dp))
        assertThat(SteppedCornerShape(2, 2.dp)).isNotEqualTo(SteppedCornerShape(1, 2.dp))
    }
}

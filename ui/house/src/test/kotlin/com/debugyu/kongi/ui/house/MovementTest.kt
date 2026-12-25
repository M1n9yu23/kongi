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
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test

internal class MovementTest {

    private val movement = Movement(columns = 10..20, rows = -5..5, ticks = 3)

    @Test
    fun hasMoved_ticksOfTheSamePicture_isFalse() {
        assertThat(movement.hasMoved(earlier = 3, tick = 5)).isFalse()
    }

    @Test
    fun hasMoved_ticksSkipped_isTrue() {
        assertThat(movement.hasMoved(earlier = 2, tick = 30)).isTrue()
    }

    @Test
    fun nextChangeAfter_anyTick_isTheFirstOneThatMoved() {
        for (tick in 0..12) {
            val next = setOf(movement.ticks).nextChangeAfter(tick)!!

            assertThat(movement.hasMoved(tick, next)).isTrue()
            assertThat(movement.hasMoved(tick, next - 1)).isFalse()
        }
    }

    @Test
    fun nextChangeAfter_severalRhythms_isTheSoonest() {
        assertThat(setOf(15, 4, 6).nextChangeAfter(5)).isEqualTo(6)
        assertThat(setOf(15, 4, 6).nextChangeAfter(6)).isEqualTo(8)
        assertThat(emptySet<Int>().nextChangeAfter(0)).isNull()
    }

    @Test
    fun within_partlyInside_isCut() {
        val visible = movement.within(columns = 0..15, rows = 0..50)

        assertThat(visible).isEqualTo(Movement(columns = 10..15, rows = 0..5, ticks = 3))
    }

    @Test
    fun within_outside_isNull() {
        assertThat(movement.within(columns = 21..50, rows = 0..50)).isNull()
    }
}

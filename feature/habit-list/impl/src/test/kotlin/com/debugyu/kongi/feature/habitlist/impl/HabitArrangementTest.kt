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

package com.debugyu.kongi.feature.habitlist.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test

internal class HabitArrangementTest {

    private val arrangement = HabitArrangement(stored = listOf(1, 2, 3, 4))

    @Test
    fun moved_belowOrAbove_landsNextToTheOther() {
        assertThat(arrangement.moved(1, other = 3, isBelow = true).shown)
            .containsExactly(2L, 3L, 1L, 4L)
        assertThat(arrangement.moved(4, other = 2, isBelow = false).shown)
            .containsExactly(1L, 4L, 2L, 3L)
    }

    @Test
    fun moved_sameMoveTwice_changesNothingMore() {
        val once = arrangement.moved(1, other = 2, isBelow = true)

        assertThat(once.moved(1, other = 2, isBelow = true)).isEqualTo(once)
    }

    @Test
    fun moved_ontoItselfOrAnUnknownHabit_changesNothing() {
        assertThat(arrangement.moved(1, other = 1, isBelow = true)).isEqualTo(arrangement)
        assertThat(arrangement.moved(1, other = 9, isBelow = true)).isEqualTo(arrangement)
        assertThat(arrangement.moved(9, other = 1, isBelow = true)).isEqualTo(arrangement)
    }

    @Test
    fun isFor_onlyTheOrderItStartedFrom() {
        val moved = arrangement.moved(1, other = 2, isBelow = true)

        assertThat(moved.isFor(listOf(1, 2, 3, 4))).isTrue()
        assertThat(moved.isFor(moved.shown)).isFalse()
        assertThat(moved.isFor(listOf(1, 2, 3))).isFalse()
    }
}

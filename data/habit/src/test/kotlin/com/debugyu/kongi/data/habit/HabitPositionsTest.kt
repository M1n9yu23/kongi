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

package com.debugyu.kongi.data.habit

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import org.junit.jupiter.api.Test

internal class HabitPositionsTest {

    @Test
    fun withPositionAt_betweenTwo_isHalfwayAndLeavesTheOthers() {
        assertThat(listOf(100L, 200L, 300L).withPositionAt(1))
            .containsExactly(100L, 150L, 200L, 300L)
    }

    @Test
    fun withPositionAt_eitherEnd_goesPastTheOthers() {
        val positions = listOf(1_000_000L, 2_000_000L)

        val atStart = positions.withPositionAt(0)
        val atEnd = positions.withPositionAt(2)

        assertThat(atStart.drop(1)).isEqualTo(positions)
        assertThat(atStart[1]).isGreaterThan(atStart[0])
        assertThat(atEnd.dropLast(1)).isEqualTo(positions)
        assertThat(atEnd[2]).isGreaterThan(atEnd[1])
    }

    @Test
    fun withPositionAt_noRoom_movesOnlyAsManyAsItTakes() {
        val far = 1_000_000_000L

        val positions = listOf(100L, 101L, 101L, far).withPositionAt(1)

        assertThat(positions).isEqualTo(positions.distinct().sorted())
        assertThat(positions.first()).isEqualTo(100L)
        assertThat(positions.last()).isEqualTo(far)
    }

    @Test
    fun withPositionAt_sharedPosition_separatesTheNewOneFromBoth() {
        // Habits made on one day before creation times were kept share the start of that day.
        val positions = listOf(500L, 500L, 500L).withPositionAt(2)

        assertThat(positions.take(2)).containsExactly(500L, 500L)
        assertThat(positions[2]).isGreaterThan(positions[1])
        assertThat(positions[3]).isGreaterThan(positions[2])
    }

    @Test
    fun withPositionAt_sameGapOverAndOver_staysInOrder() {
        var positions = listOf(0L, 60_000L)

        repeat(100) { positions = positions.withPositionAt(1) }

        assertThat(positions).isEqualTo(positions.distinct().sorted())
    }

    @Test
    fun positionAtEnd_isTheCreationTimeUnlessTheLastIsPastIt() {
        assertThat(positionAtEnd(createdAtMillis = 500, last = null)).isEqualTo(500L)
        assertThat(positionAtEnd(createdAtMillis = 500, last = 400)).isEqualTo(500L)
        assertThat(positionAtEnd(createdAtMillis = 500, last = 500)).isGreaterThan(500L)
        assertThat(positionAtEnd(createdAtMillis = 500, last = 900)).isGreaterThan(900L)
    }
}

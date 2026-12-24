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
import assertk.assertions.isNotEmpty
import assertk.assertions.isNotEqualTo
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.jupiter.api.Test

internal class SceneCoverTest {

    /** A flame covers other pixels from one picture to the next. */
    @Test
    fun at_closerThingMoves_followsItAndElseKeepsTheParts() {
        val fire = PlacedYardItem(YardItem.Campfire, column = 60, depth = 28)
        val yard = Yard.Default.copy(items = Yard.Default.items + fire)
        val cover = coverOf(yard)

        val first = cover.at(0)

        assertThat(cover.at(1)).isSameInstanceAs(first)
        assertThat(cover.at(2)).isNotEqualTo(first)
        (3..12).forEach { tick ->
            assertThat(cover.at(tick), name = "tick $tick").isEqualTo(coverOf(yard).at(tick))
        }
    }

    /** The parts are cut from the picture, which has nothing outside the frame. */
    @Test
    fun at_lowScreen_staysInThePicture() {
        val cabin = Cabin.Default
        val low = SceneFrame(WIDTH, SceneFrame.CABIN_FLOOR_ROWS, SceneFrame.CABIN_FLOOR_ROWS)
        val cover = SceneCover(low, movements = emptyList()) { tick ->
            drawInFrontOf(cabin.bedSpot!!, cabin, tick)
        }

        val areas = cover.at(0)

        assertThat(areas).isNotEmpty()
        assertThat(areas.all { it.within(low.columns, low.rows) == it }).isTrue()
    }

    private fun coverOf(yard: Yard): SceneCover {
        val frame = SceneFrame(WIDTH, SceneFrame.DEFAULT_ROWS, SceneFrame.YARD_FLOOR_ROWS)
        val spot = yard.floorSpot
        return SceneCover(frame, yard.movementsInFrontOf(spot)) { tick ->
            drawInFrontOf(spot, yard, SceneConditions(SceneLight.Day), tick)
        }
    }

    private companion object {
        const val WIDTH = 165
    }
}

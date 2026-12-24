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
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.jupiter.api.Test

internal class SceneSpotTest {

    @Test
    fun floorSpot_rugMoved_goesWithIt() {
        val before = Cabin.Default.floorSpot

        val after = Cabin.Default.moved(Furniture.Rug, columns = -20, rows = 6).floorSpot

        assertThat(after.column).isEqualTo(before.column - 20)
        assertThat(after.depth).isEqualTo(before.depth + 6)
    }

    /** Putting the rug away leaves Kongi where the rug everyone starts with was. */
    @Test
    fun floorSpot_rugPutAway_staysOnTheBareFloor() {
        assertThat(Cabin.Default.without(Furniture.Rug).floorSpot.place)
            .isEqualTo(Cabin.Default.floorSpot.place)
    }

    @Test
    fun seatSpot_withASofa_isOnItAndElseOnTheFloor() {
        val sofa = PlacedFurniture(Furniture.Sofa, column = 100, row = 30)

        val seated = Cabin.Default.copy(furniture = Cabin.Default.furniture + sofa)

        assertThat(seated.seatSpot.place).isEqualTo(116 to 25)
        assertThat(seated.floorSpot).isNotEqualTo(seated.seatSpot)
        assertThat(Cabin.Default.seatSpot).isEqualTo(Cabin.Default.floorSpot)
    }

    @Test
    fun bedSpot_flippedBed_isMirroredInTheSameBox() {
        val bed = PlacedFurniture(Furniture.Bed, column = 50, row = 10)
        val spot = Cabin.Default.copy(furniture = listOf(bed)).bedSpot
        val flipped = Cabin.Default.copy(furniture = listOf(bed.copy(flipped = true))).bedSpot

        // The two middles are as far from the two ends of the bed.
        val ends = 2 * bed.column + FurnitureArt.Bed.width
        assertThat(spot!!.column + flipped!!.column).isEqualTo(ends)
        assertThat(flipped.depth).isEqualTo(spot.depth)
    }

    @Test
    fun bedSpot_withoutABed_isNull() {
        assertThat(Cabin.Default.without(Furniture.Bed).bedSpot).isNull()
    }

    @Test
    fun yardFloorSpot_deckMovedOrPutAway_goesWithItOrStays() {
        val start = Yard.Default.floorSpot
        val moved = Yard.Default.items.map {
            if (it.item == YardItem.Deck) it.copy(column = it.column + 9) else it
        }
        val bare = Yard.Default.items.filter { it.item != YardItem.Deck }

        assertThat(Yard.Default.copy(items = moved).floorSpot)
            .isEqualTo(start.copy(column = start.column + 9))
        assertThat(Yard.Default.copy(items = bare).floorSpot.place).isEqualTo(start.place)
    }

    private val SceneSpot.place: Pair<Int, Int> get() = column to depth

    private fun Cabin.moved(item: Furniture, columns: Int, rows: Int) = copy(
        furniture = furniture.map {
            if (it.item == item) it.copy(column = it.column + columns, row = it.row + rows) else it
        },
    )

    private fun Cabin.without(item: Furniture) =
        copy(furniture = furniture.filter { it.item != item })
}

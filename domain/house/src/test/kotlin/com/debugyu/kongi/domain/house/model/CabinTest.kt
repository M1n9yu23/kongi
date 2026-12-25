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

package com.debugyu.kongi.domain.house.model

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

internal class CabinTest {

    private val rug = PlacedFurniture(Furniture.Rug, column = 49, row = 31)
    private val bed = PlacedFurniture(Furniture.Bed, column = 3, row = 8)
    private val cabin = Cabin(YardBackdrop.SummerSea, listOf(rug, bed))

    @Test
    fun get_itemInTheRoomOrNot_returnsItsPlaceOrNull() {
        assertThat(cabin[Furniture.Bed]).isEqualTo(bed)
        assertThat(cabin[Furniture.Sofa]).isNull()
    }

    @Test
    fun put_newItem_addsItAndKeepsTheRest() {
        val sofa = PlacedFurniture(Furniture.Sofa, column = 9, row = 30)

        val after = cabin.put(sofa)

        assertThat(after.furniture).containsExactly(rug, bed, sofa)
        assertThat(after.view).isEqualTo(cabin.view)
    }

    /** Pieces that stand equally close are painted in this order. */
    @Test
    fun put_itemAlreadyThere_movesItAndPutsItLast() {
        val moved = rug.copy(column = 21)

        assertThat(cabin.put(moved).furniture).containsExactly(bed, moved)
    }

    @Test
    fun putAway_item_leavesTheOthers() {
        assertThat(cabin.putAway(Furniture.Rug).furniture).containsExactly(bed)
        assertThat(cabin.putAway(Furniture.Sofa)).isEqualTo(cabin)
    }

    @Test
    fun flip_item_mirrorsOnlyThatOneAndTwiceIsNothing() {
        val flipped = cabin.flip(Furniture.Rug)

        assertThat(flipped.furniture).containsExactly(rug.copy(flipped = true), bed)
        assertThat(flipped.flip(Furniture.Rug)).isEqualTo(cabin)
    }

    @Test
    fun recolor_everyPiece_goesThroughItsColoursBackToTheFirst() {
        Furniture.entries.forEach { item ->
            val rooms = generateSequence(cabin) { it.recolor(item) }
                .take(item.colors.size + 1)
                .toList()

            assertThat(rooms.dropLast(1).mapNotNull { it.colorOf(item) }, item.name)
                .isEqualTo(item.colors)
            assertThat(rooms.last(), item.name).isEqualTo(cabin)
        }
    }

    @Test
    fun recolor_pieceInOneLookOnly_changesNothing() {
        assertThat(cabin.recolor(Furniture.Stove)).isEqualTo(cabin)
        assertThat(cabin.colorOf(Furniture.Stove)).isNull()
    }

    @Test
    fun putAway_recoloredPiece_comesBackInThatColour() {
        val blue = cabin.recolor(Furniture.Rug).recolor(Furniture.Rug)

        val back = blue.putAway(Furniture.Rug).put(rug)

        assertThat(back.colorOf(Furniture.Rug)).isEqualTo(ItemColor.Blue)
        assertThat(back.colorOf(Furniture.Bed)).isEqualTo(ItemColor.Blue)
        assertThat(cabin.colorOf(Furniture.Rug)).isEqualTo(ItemColor.Red)
    }
}

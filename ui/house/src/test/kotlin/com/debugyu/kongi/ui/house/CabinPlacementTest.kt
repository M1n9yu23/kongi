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

import assertk.all
import assertk.assertThat
import assertk.assertions.each
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThan
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.YardBackdrop
import org.junit.jupiter.api.Test

internal class CabinPlacementTest {

    private val cushion = PlacedFurniture(Furniture.Cushion, column = 18, row = 25)

    @Test
    fun movedNear_anywhereAtAll_staysWholeOnTheScreenAndWhereItBelongs() {
        Furniture.entries.forEach { item ->
            val piece = Cabin.Default.placeFor(item)
            for (column in -FAR..FAR step 7) {
                for (row in -FAR..FAR step 7) {
                    assertThat(piece.movedNear(column, row), "$item").isWhereItBelongs()
                }
            }
        }
    }

    @Test
    fun movedNear_betweenPlaces_takesTheClosestOne() {
        val moved = cushion.movedNear(column = 58, row = 34)

        assertThat(moved).isEqualTo(cushion.copy(column = 57, row = 36))
    }

    /** The room everyone starts with is not on the grid, and must not change by a wobble. */
    @Test
    fun movedNear_backToItsOwnPlace_putsItExactlyThere() {
        assertThat(cushion.movedNear(column = 19, row = 25)).isEqualTo(cushion)
    }

    @Test
    fun movedOnto_floor_standsPieceOnThePixelWithItsMiddle() {
        val moved = cushion.movedOnto(column = 69, row = 36)

        assertThat(moved).isEqualTo(cushion.copy(column = 57, row = 36))
    }

    @Test
    fun movedOnto_wall_hangsPieceAroundThePixel() {
        val clock = PlacedFurniture(Furniture.Clock, column = 108, row = -41)

        val area = clock.movedOnto(column = 21, row = -30)!!.area

        assertThat(area.contains(21, -30)).isTrue()
    }

    @Test
    fun movedOnto_partOfTheRoomItDoesNotBelongTo_returnsNull() {
        val clock = PlacedFurniture(Furniture.Clock, column = 108, row = -41)

        assertThat(cushion.movedOnto(column = 60, row = -30)).isNull()
        assertThat(clock.movedOnto(column = 60, row = 20)).isNull()
    }

    @Test
    fun movedTo_everyWay_goesToTheNextPlace() {
        val at = cushion.copy(column = 57, row = 24)

        assertThat(at.movedTo(SceneDirection.Left)).isEqualTo(at.copy(column = 51))
        assertThat(at.movedTo(SceneDirection.Right)).isEqualTo(at.copy(column = 63))
        assertThat(at.movedTo(SceneDirection.Up)).isEqualTo(at.copy(row = 18))
        assertThat(at.movedTo(SceneDirection.Down)).isEqualTo(at.copy(row = 30))
    }

    @Test
    fun movedTo_overAndOver_endsAtTheEdgeOfTheRoom() {
        SceneDirection.entries.forEach { direction ->
            Furniture.entries.forEach { item ->
                val steps = generateSequence<PlacedItem>(Cabin.Default.placeFor(item)) {
                    it.movedTo(direction)
                }.toList()

                assertThat(steps.size, "$item $direction").isLessThan(MOST_STEPS)
                assertThat(steps.last(), "$item $direction").isWhereItBelongs()
            }
        }
    }

    @Test
    fun placeFor_pieceOfTheFirstRoom_goesBackWhereItStood() {
        Cabin.Default.furniture.forEach { piece ->
            val room = Cabin.Default.putAway(piece.item)

            assertThat(room.placeFor(piece.item)).isEqualTo(piece)
        }
    }

    @Test
    fun placeFor_ownPlaceTakenByNow_goesSomewhereElse() {
        val taken = Cabin.Default.putAway(Furniture.Cushion)
            .put(PlacedFurniture(Furniture.Sofa, column = 15, row = 25))

        val place = taken.placeFor(Furniture.Cushion)

        assertThat(place.area.overlapWith(taken[Furniture.Sofa]!!.area)).isEqualTo(0)
    }

    /** Something just brought home has to be seen, and must not hide Kongi or the rest. */
    @Test
    fun placeFor_somethingNewInTheFirstRoom_hidesNothing() {
        listOf(Furniture.Sofa, Furniture.Desk, Furniture.FloorLamp).forEach { item ->
            val place = Cabin.Default.placeFor(item)

            val standing = Cabin.Default.furniture.filter { it.item.spot == FurnitureSpot.Floor }
            val hidden = standing.sumOf { it.area.overlapWith(place.area) }
            assertThat(hidden, "$item").isLessThan(place.area.width * place.area.height / 8)
            assertThat(place, "$item").isWhereItBelongs()
        }
    }

    @Test
    fun placeFor_everyPieceIntoAnEmptyRoom_hasAPlace() {
        val room = Furniture.entries.fold(Cabin(YardBackdrop.BambooGrove, emptyList())) {
                room,
                it,
            ->
            room.put(room.placeFor(it))
        }

        assertThat(room.furniture).each { it.isWhereItBelongs() }
    }

    /** The home screen would hide it at once, whatever took its own place. */
    @Test
    fun placeFor_anyPieceWithItsPlaceTaken_staysClearOfTheHomeScreensButtons() {
        Furniture.entries.forEach { item ->
            val start = Cabin.Default[item]
            Furniture.entries.filter { it != item }.forEach { other ->
                val room = Cabin.Default.putAway(item).put(
                    PlacedFurniture(other, start?.column ?: 0, start?.row ?: 0),
                )

                val place = room.placeFor(item)

                val covered = ItemPlaces.UnderCabinButtons.sumOf { it.overlapWith(place.area) }
                val isClear = place == start || covered == 0
                assertThat(isClear, "$item with $other in its place: $place").isTrue()
            }
        }
    }

    @Test
    fun pieceAt_piecesOverEachOther_returnsTheClosest() {
        val lamp = PlacedFurniture(Furniture.FloorLamp, column = 20, row = 30)
        val room = Cabin.Default.put(lamp)
        val middle = lamp.column + lamp.area.width / 2

        assertThat(room.pieceAt(middle, 28, reach = 0)?.item).isEqualTo(Furniture.FloorLamp)
        assertThat(room.putAway(Furniture.FloorLamp).pieceAt(middle, 20, reach = 0)?.item)
            .isEqualTo(Furniture.Cushion)
    }

    /** A piece picked from the list may be behind another, and is drawn in front while it is. */
    @Test
    fun pieceAt_pickedPieceBehindAnother_returnsThePickedOne() {
        val room = Cabin.Default.put(PlacedFurniture(Furniture.Sofa, column = 15, row = 27))

        assertThat(room.pieceAt(30, 18, reach = 0)?.item).isEqualTo(Furniture.Sofa)
        assertThat(room.pieceAt(30, 18, reach = 0, picked = Furniture.Cushion)?.item)
            .isEqualTo(Furniture.Cushion)
    }

    @Test
    fun pieceAt_besideSomethingSmall_returnsItWithinReachOnly() {
        val room = Cabin.Default
        val clock = room[Furniture.Clock]!!.area
        val beside = clock.columns.last + 2

        assertThat(room.pieceAt(beside, -46, reach = 0)).isNull()
        assertThat(room.pieceAt(beside, -46, reach = 18)?.item).isEqualTo(Furniture.Clock)
        assertThat(room.pieceAt(beside + 5, -46, reach = 18)).isNull()
    }

    @Test
    fun pieceAt_bareWall_isNull() {
        assertThat(Cabin.Default.pieceAt(75, -10, reach = 18)).isNull()
        assertThat(Cabin.Default.pieceAt(18, -30, reach = 18)).isNotNull()
    }
}

/** Every screen shows the piece whole, below the status bar and in the part of the room it is for. */
private fun assertk.Assert<PlacedItem>.isWhereItBelongs() = given { piece ->
    val area = piece.area
    assertThat(area.columns.first).isGreaterThanOrEqualTo(0)
    assertThat(area.columns.last).isLessThan(Cabin.COLUMNS)
    assertThat(area.rows.first).isGreaterThanOrEqualTo(-76)
    when ((piece.item as Furniture).spot) {
        FurnitureSpot.Wall, FurnitureSpot.Ceiling -> assertThat(piece.row).isLessThan(-5)

        FurnitureSpot.FloorCovering -> assertThat(area).all {
            transform { it.rows.first }.isBetween(0, 43)
            transform { it.rows.last }.isBetween(0, 43)
        }

        FurnitureSpot.Floor -> assertThat(piece.row).isBetween(0, 43)
    }
}

private const val FAR = 300
private const val MOST_STEPS = 40

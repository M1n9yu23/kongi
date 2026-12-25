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
import assertk.assertions.each
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThan
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.jupiter.api.Test

internal class YardPlacementTest {

    private val bare = Yard.Default.copy(items = emptyList())

    @Test
    fun movedNear_anywhereAtAll_staysWholeOnTheScreenAndOnTheGround() {
        YardItem.entries.forEach { item ->
            val placed = Yard.Default.placeFor(item)
            for (column in -FAR..FAR step 7) {
                for (row in -FAR..FAR step 7) {
                    assertThat(placed.movedNear(column, row), "$item").isWhereItBelongs()
                }
            }
        }
    }

    /** The yard is deeper than the room. */
    @Test
    fun movedNear_farToTheFront_reachesTheClosestRowOfTheYard() {
        val deck = Yard.Default[YardItem.Deck]!!

        assertThat(deck.movedNear(deck.column, FAR)).isEqualTo(deck.copy(row = 49))
    }

    @Test
    fun movedOnto_groundOrWhatIsBehindIt_movesThereOrReturnsNull() {
        val jars = Yard.Default[YardItem.Jars]!!

        val moved = jars.movedOnto(column = 77, row = 30)!!

        assertThat(moved.row).isEqualTo(30)
        assertThat(moved.area.contains(77, 30)).isTrue()
        assertThat(jars.movedOnto(column = 77, row = -20)).isNull()
    }

    @Test
    fun placeFor_itemOfTheFirstYard_goesBackWhereItStood() {
        Yard.Default.items.forEach { placed ->
            val yard = Yard.Default.putAway(placed.item)

            assertThat(yard.placeFor(placed.item)).isEqualTo(placed)
        }
    }

    @Test
    fun placeFor_ownPlaceTakenByNow_goesSomewhereElse() {
        val taken = Yard.Default.putAway(YardItem.Pond)
            .put(PlacedYardItem(YardItem.Swing, column = 100, row = 33))

        val place = taken.placeFor(YardItem.Pond)

        assertThat(place.area.overlapWith(taken[YardItem.Swing]!!.area)).isEqualTo(0)
    }

    /** Something just brought home has to be seen, and must not hide Kongi or the rest. */
    @Test
    fun placeFor_anyOneNewItemInTheFirstYard_hidesAlmostNothing() {
        YardItem.entries.filter { it.price > 0 }.forEach { item ->
            val place = Yard.Default.placeFor(item)

            val hidden = Yard.Default.items.sumOf { it.area.overlapWith(place.area) } +
                Yard.Default.floorSpot.area.overlapWith(place.area)
            assertThat(hidden, "$item").isLessThan(place.area.width * place.area.height / 8)
            assertThat(place, "$item").isWhereItBelongs()
        }
    }

    /** Also once there is little room left, with each one put in front of the rest at first. */
    @Test
    fun placeFor_everyNewItemOneAfterAnother_neverHidesKongi() {
        var yard = Yard.Default
        YardItem.entries.filter { it.price > 0 }.forEach { item ->
            val place = yard.placeFor(item)

            assertThat(place.area.overlapWith(yard.floorSpot.area), "$item").isEqualTo(0)
            yard = yard.put(place)
        }
    }

    @Test
    fun placeFor_everyItemIntoAnEmptyYard_hasAPlace() {
        val yard = YardItem.entries.fold(bare) { yard, item -> yard.put(yard.placeFor(item)) }

        assertThat(yard.items).each { it.isWhereItBelongs() }
    }

    /** The home screen would hide it at once, whatever took its own place. */
    @Test
    fun placeFor_anyItemWithItsPlaceTaken_staysClearOfTheHomeScreensButtons() {
        YardItem.entries.forEach { item ->
            val start = Yard.Default[item]
            YardItem.entries.filter { it != item }.forEach { other ->
                val yard = Yard.Default.putAway(item).put(
                    PlacedYardItem(other, start?.column ?: 0, start?.row ?: 0),
                )

                val place = yard.placeFor(item)

                val covered = ItemPlaces.UnderYardButtons.sumOf { it.overlapWith(place.area) }
                val isClear = place == start || covered == 0
                assertThat(isClear, "$item with $other in its place: $place").isTrue()
            }
        }
    }

    @Test
    fun pieceAt_itemsOverEachOther_returnsTheClosestOrThePicked() {
        val yard = bare
            .put(PlacedYardItem(YardItem.Campfire, column = 60, row = 30))
            .put(PlacedYardItem(YardItem.Jars, column = 55, row = 20))

        assertThat(yard.pieceAt(72, 18, reach = 0)?.item).isEqualTo(YardItem.Campfire)
        assertThat(yard.pieceAt(72, 18, reach = 0, picked = YardItem.Jars)?.item)
            .isEqualTo(YardItem.Jars)
        assertThat(yard.pieceAt(20, 40, reach = 18)).isNull()
    }
}

/** Every screen shows the item whole. It stands on the ground, and a pond lies on it. */
private fun assertk.Assert<PlacedItem>.isWhereItBelongs() = given { placed ->
    val area = placed.area
    assertThat(area.columns.first).isGreaterThanOrEqualTo(0)
    assertThat(area.columns.last).isLessThan(Yard.COLUMNS)
    assertThat(area.rows.first).isGreaterThanOrEqualTo(-70)
    assertThat(placed.row).isBetween(0, 49)
    if (placed.item == YardItem.Pond) assertThat(area.rows.first).isGreaterThanOrEqualTo(0)
}

private const val FAR = 300

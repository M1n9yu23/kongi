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

import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * The places an item can be put at: every one of [columns] for its left edge with every one of [rows]
 * for its lowest row, both in rising order.
 *
 * They are on a grid, which makes it easy to line things up, and always so that every screen shows
 * the item whole. Two items may cover each other.
 */
internal class ItemPlaces private constructor(val columns: List<Int>, val rows: List<Int>) {

    /** Returns what [place] makes of every one of them, row by row. */
    inline fun <P> all(place: (column: Int, row: Int) -> P): List<P> =
        rows.flatMap { row -> columns.map { column -> place(column, row) } }

    companion object {
        /**
         * The rows of the cabin's wall, down to the skirting board. The ones above are behind the
         * status bar on a phone.
         */
        val WallRows = -76..CabinArt.WoodenFloor.top - 1

        val CabinFloorRows = 0 until SceneFrame.CABIN_FLOOR_ROWS
        val YardFloorRows = 0 until SceneFrame.YARD_FLOOR_ROWS

        /**
         * What of the cabin the home screen covers on a phone: the two buttons in the top corner,
         * below the status bar, and the tabs for the room and the yard in the bottom one.
         */
        val UnderCabinButtons = listOf(
            SceneArea(columns = 97 until Cabin.COLUMNS, rows = WallRows.first..-50),
            SceneArea(columns = 0..44, rows = 28..CabinFloorRows.last),
        )

        /** The same for the yard, which is as high but has more floor. */
        val UnderYardButtons = UnderCabinButtons.map {
            it.movedBy(columns = 0, rows = YardFloorRows.last - CabinFloorRows.last)
        }

        /** How far apart the places are, and where the first one is from the left edge. */
        private const val STEP = 6
        private const val FIRST_COLUMN = 3

        /** The columns the places are marked at. */
        val DotColumns = FIRST_COLUMN until Cabin.COLUMNS step STEP

        /** Returns the rows the places in [rows] are marked at. Row 0 is under the back edge. */
        fun dotRows(rows: IntRange): List<Int> = rows.filter { it % STEP == 0 && it != 0 }

        private val places =
            HouseItem.all.filterIsInstance<PlaceableItem>().associateWith { item ->
                val grid = item.look.gridAt(tick = 0, flipped = false, snowy = false)
                val part = partFor(item)
                ItemPlaces(
                    columns = (0..Cabin.COLUMNS - grid.width)
                        .placesAt { (it - FIRST_COLUMN).mod(STEP) == 0 },
                    // On the floor only what lies flat has to fit with all of its height.
                    rows = (if (item.hangs || item.isFlat) part.drop(grid.height - 1) else part)
                        .placesAt { it.mod(STEP) == 0 },
                )
            }

        fun of(item: PlaceableItem): ItemPlaces = places.getValue(item)

        /** Returns the rows of the part of the scene [item] belongs to. */
        fun partFor(item: PlaceableItem): IntRange = when {
            item.hangs -> WallRows
            item is Furniture -> CabinFloorRows
            else -> YardFloorRows
        }

        /** Returns both ends of this range and everything between them that [isPlace]. */
        private fun IntRange.placesAt(isPlace: (Int) -> Boolean): List<Int> =
            filter { it == first || it == last || isPlace(it) }

        private fun IntRange.drop(count: Int): IntRange = first + count..last
    }
}

/** Whether it lies on the floor, so that none of it can be up against the wall or the fence. */
private val PlaceableItem.isFlat: Boolean
    get() = when (this) {
        is Furniture -> spot == FurnitureSpot.FloorCovering
        is YardItem -> this == YardItem.Pond
    }

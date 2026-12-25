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

import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import kotlin.math.abs

// Where the furniture of the cabin can go. Pieces are put on a grid of places, which makes it easy
// to line them up, and always so that every screen shows them whole. They may cover each other.

/**
 * Returns this piece at the place closest to one with its left edge at [column] and its lowest row
 * at [row]. Where it is now counts as a place too, so that it can be put back exactly.
 */
fun PlacedFurniture.movedNear(column: Int, row: Int): PlacedFurniture {
    val places = CabinPlaces.of(item)
    return copy(
        column = (places.columns + this.column).minBy { abs(it - column) },
        row = (places.rows + this.row).minBy { abs(it - row) },
    )
}

/**
 * Returns this piece moved to the place closest to the pixel at [column] and [row]: standing on it,
 * or on a wall with its middle there. Returns null if the pixel is in a part of the room the piece
 * does not belong to.
 */
fun PlacedFurniture.movedOnto(column: Int, row: Int): PlacedFurniture? {
    val area = area
    val left = column - area.width / 2
    return when (item.spot) {
        FurnitureSpot.Wall, FurnitureSpot.Ceiling ->
            if (row in CabinPlaces.WallRows) movedNear(left, row + area.height / 2) else null

        FurnitureSpot.FloorCovering, FurnitureSpot.Floor ->
            if (row in CabinPlaces.FloorRows) movedNear(left, row) else null
    }
}

/**
 * Returns this piece at the next place in [direction], or null if there is none. Going back the way
 * it came does not always lead to where it started, because that may be between two places.
 */
fun PlacedFurniture.movedTo(direction: SceneDirection): PlacedFurniture? {
    val places = CabinPlaces.of(item)
    return when (direction) {
        SceneDirection.Left -> places.columns.lastOrNull { it < column }?.let { copy(column = it) }
        SceneDirection.Right -> places.columns.find { it > column }?.let { copy(column = it) }
        SceneDirection.Up -> places.rows.lastOrNull { it < row }?.let { copy(row = it) }
        SceneDirection.Down -> places.rows.find { it > row }?.let { copy(row = it) }
    }
}

/** Where this piece is in the part of the room it can go, for saying it in words. */
val PlacedFurniture.position: ScenePosition
    get() {
        val places = CabinPlaces.of(item)
        return ScenePosition(places.columns.fractionAt(column), places.rows.fractionAt(row))
    }

private fun List<Int>.fractionAt(place: Int): Float =
    ((place - first()).toFloat() / (last() - first())).coerceIn(0f, 1f)

/**
 * Returns [item] at a good place in this room, which does not have it yet: where it stands in the
 * room everyone starts with, unless something else is there by now, and otherwise where it hides and
 * is hidden the least. Of equally good places, it takes the one closest to the middle of the room.
 *
 * It stays clear of what the home screen covers with its buttons. The user can still put it there.
 */
fun Cabin.placeFor(item: Furniture): PlacedFurniture {
    val taken = furniture.filter { it.item.spot.isWith(item.spot) }.map { it.area } +
        listOfNotNull(floorSpot.area.takeIf { item.spot == FurnitureSpot.Floor })
    fun hiddenAt(place: PlacedFurniture): Int = taken.sumOf { it.overlapWith(place.area) }

    val start = Cabin.Default[item]
    if (start != null) {
        val area = start.area
        if (hiddenAt(start) * FREE_ENOUGH <= area.width * area.height) return start
    }
    val places = CabinPlaces.of(item)
    return places.rows.flatMap { row ->
        places.columns.map { column -> PlacedFurniture(item, column, row) }
    }.minWith(
        compareBy(
            { place -> CabinPlaces.UnderButtons.sumOf { it.overlapWith(place.area) } },
            { hiddenAt(it) },
            { abs(it.column + it.area.width / 2 - MIDDLE) },
        ),
    )
}

/**
 * Returns the piece at the pixel at [column] and [row], the closest of several, or null if there is
 * none. A pixel next to a piece counts as part of it as long as nothing else is there, so that every
 * piece is at least [reach] pixels wide and high. [picked] is looked for first, as it is in front of
 * all others.
 */
fun Cabin.pieceAt(column: Int, row: Int, reach: Int, picked: Furniture? = null): Furniture? {
    val pieces = backToFront().reversed().sortedByDescending { it.item == picked }
    val piece = pieces.find { it.covers(column, row) }
        ?: pieces.find { it.area.atLeast(reach).contains(column, row) }
    return piece?.item
}

private fun PlacedFurniture.covers(column: Int, row: Int): Boolean {
    val area = area
    return row in area.rows &&
        gridAt(tick = 0).filledColumns(row - area.rows.first)?.contains(column - this.column) ==
        true
}

private fun SceneArea.atLeast(size: Int): SceneArea {
    val columns = (size - width + 1).coerceAtLeast(0) / 2
    val rows = (size - height + 1).coerceAtLeast(0) / 2
    return SceneArea(
        columns = this.columns.first - columns..this.columns.last + columns,
        rows = this.rows.first - rows..this.rows.last + rows,
    )
}

/** Whether a piece that belongs to [other] would hide one that belongs here. A rug hides nothing. */
private fun FurnitureSpot.isWith(other: FurnitureSpot): Boolean = when (this) {
    FurnitureSpot.Wall, FurnitureSpot.Ceiling ->
        other == FurnitureSpot.Wall || other == FurnitureSpot.Ceiling

    FurnitureSpot.FloorCovering -> other == FurnitureSpot.FloorCovering

    FurnitureSpot.Floor -> other == FurnitureSpot.Floor
}

/**
 * The places a piece of furniture can be put at: every one of [columns] for its left edge with every
 * one of [rows] for its lowest row, both in rising order.
 */
internal class CabinPlaces private constructor(val columns: List<Int>, val rows: List<Int>) {

    companion object {
        /**
         * The rows of the wall, down to the skirting board. The ones above are behind the status
         * bar on a phone.
         */
        val WallRows = -76..CabinArt.WoodenFloor.top - 1

        val FloorRows = 0 until SceneFrame.CABIN_FLOOR_ROWS

        /**
         * What the home screen covers on a phone: the two buttons in the top corner, below the
         * status bar, and the tabs for the room and the yard in the bottom one.
         */
        val UnderButtons = listOf(
            SceneArea(columns = 97 until Cabin.COLUMNS, rows = WallRows.first..-50),
            SceneArea(columns = 0..44, rows = 28..FloorRows.last),
        )

        /** How far apart the places are, and where the first one is from the left edge. */
        private const val STEP = 6
        private const val FIRST_COLUMN = 3

        /** The columns the places are marked at. */
        val DotColumns = FIRST_COLUMN until Cabin.COLUMNS step STEP

        /** Returns the rows the places in [rows] are marked at. Row 0 is under the skirting board. */
        fun dotRows(rows: IntRange): List<Int> = rows.filter { it % STEP == 0 && it != 0 }

        private val places = Furniture.entries.associateWith { item ->
            val grid = PlacedFurniture(item, column = 0, row = 0).gridAt(tick = 0)
            val room = when (item.spot) {
                FurnitureSpot.Wall, FurnitureSpot.Ceiling ->
                    WallRows.first + grid.height - 1..WallRows.last

                // Flat on the floor, so none of it can be against the wall.
                FurnitureSpot.FloorCovering -> grid.height - 1..FloorRows.last

                FurnitureSpot.Floor -> FloorRows
            }
            CabinPlaces(
                columns = (0..Cabin.COLUMNS - grid.width)
                    .placesAt { (it - FIRST_COLUMN).mod(STEP) == 0 },
                rows = room.placesAt { it.mod(STEP) == 0 },
            )
        }

        fun of(item: Furniture): CabinPlaces = places.getValue(item)

        /** Returns both ends of this range and everything between them that [isPlace]. */
        private fun IntRange.placesAt(isPlace: (Int) -> Boolean): List<Int> =
            filter { it == first || it == last || isPlace(it) }
    }
}

/** A place is free enough for a piece if less than one part in this many of it is hidden. */
private const val FREE_ENOUGH = 4
private const val MIDDLE = Cabin.COLUMNS / 2

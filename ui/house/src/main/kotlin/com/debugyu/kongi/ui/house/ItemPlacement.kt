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
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import kotlin.math.abs

/**
 * Returns this item at the place closest to one with its left edge at [column] and its lowest row at
 * [row]. Where it is now counts as a place too, so that it can be put back exactly.
 */
fun PlacedItem.movedNear(column: Int, row: Int): PlacedItem {
    val places = ItemPlaces.of(item)
    return at(
        column = (places.columns + this.column).minBy { abs(it - column) },
        row = (places.rows + this.row).minBy { abs(it - row) },
    )
}

/**
 * Returns this item moved to the place closest to the pixel at [column] and [row]: standing on it, or
 * on a wall with its middle there. Returns null if the pixel is in a part of the scene the item does
 * not belong to.
 */
fun PlacedItem.movedOnto(column: Int, row: Int): PlacedItem? {
    if (row !in ItemPlaces.partFor(item)) return null
    val area = area
    return movedNear(
        column = column - area.width / 2,
        row = if (item.hangs) row + area.height / 2 else row,
    )
}

/**
 * Returns this item at the next place in [direction], or null if there is none. Going back the way it
 * came does not always lead to where it started, because that may be between two places.
 */
fun PlacedItem.movedTo(direction: SceneDirection): PlacedItem? {
    val places = ItemPlaces.of(item)
    return when (direction) {
        SceneDirection.Left -> places.columns.lastOrNull { it < column }?.let { at(it, row) }
        SceneDirection.Right -> places.columns.find { it > column }?.let { at(it, row) }
        SceneDirection.Up -> places.rows.lastOrNull { it < row }?.let { at(column, it) }
        SceneDirection.Down -> places.rows.find { it > row }?.let { at(column, it) }
    }
}

/** Where this item is in the part of the scene it can go, for saying it in words. */
val PlacedItem.position: ScenePosition
    get() {
        val places = ItemPlaces.of(item)
        return ScenePosition(places.columns.fractionAt(column), places.rows.fractionAt(row))
    }

private fun List<Int>.fractionAt(place: Int): Float =
    ((place - first()).toFloat() / (last() - first())).coerceIn(0f, 1f)

/**
 * Returns [item] at a good place in this room, which does not have it yet: where it stands in the
 * room everyone starts with, unless something else is there by now, and otherwise where it hides
 * Kongi the least, and then where it hides and is hidden by other things the least. Of equally good
 * places, it takes the one closest to the middle of the room.
 *
 * It stays clear of what the home screen covers with its buttons. The user can still put it there.
 */
fun Cabin.placeFor(item: Furniture): PlacedFurniture = bestPlace(
    places = ItemPlaces.of(item).all { column, row -> PlacedFurniture(item, column, row) },
    start = Cabin.Default[item],
    taken = furniture.filter { it.item.spot.isWith(item.spot) }.map { it.area },
    kongi = setOf(floorSpot.area, seatSpot.area).filter { item.spot == FurnitureSpot.Floor },
    covered = ItemPlaces.UnderCabinButtons,
)

/** Returns [item] at a good place in this yard, which does not have it yet, as in a [Cabin]. */
fun Yard.placeFor(item: YardItem): PlacedYardItem = bestPlace(
    places = ItemPlaces.of(item).all { column, row -> PlacedYardItem(item, column, row) },
    start = Yard.Default[item],
    taken = items.map { it.area },
    // Kongi sits on the deck, wherever it goes.
    kongi = listOf(floorSpot.area).filter { item != YardItem.Deck },
    covered = ItemPlaces.UnderYardButtons,
)

/**
 * Returns [start] unless too much of it is [taken] or in front of [kongi], and otherwise the one of
 * [places] with the least of it [covered], then in front of [kongi], and then [taken].
 */
private fun <P : PlacedItem> bestPlace(
    places: List<P>,
    start: P?,
    taken: List<SceneArea>,
    kongi: List<SceneArea>,
    covered: List<SceneArea>,
): P {
    fun List<SceneArea>.hiddenAt(place: PlacedItem): Int = sumOf { it.overlapWith(place.area) }
    if (start != null) {
        val area = start.area
        if ((taken + kongi).hiddenAt(start) * FREE_ENOUGH <= area.width * area.height) return start
    }
    return places.minWith(
        compareBy(
            { covered.hiddenAt(it) },
            { kongi.hiddenAt(it) },
            { taken.hiddenAt(it) },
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
fun Cabin.pieceAt(column: Int, row: Int, reach: Int, picked: Furniture? = null): PlacedFurniture? =
    backToFront().closestAt(column, row, reach, picked)

/** Returns the item at the pixel at [column] and [row], or null, as in a [Cabin]. */
fun Yard.pieceAt(column: Int, row: Int, reach: Int, picked: YardItem? = null): PlacedYardItem? =
    backToFront().closestAt(column, row, reach, picked)

private fun <P : PlacedItem> List<P>.closestAt(
    column: Int,
    row: Int,
    reach: Int,
    picked: PlaceableItem?,
): P? {
    val pieces = reversed().sortedByDescending { it.item == picked }
    return pieces.find { it.covers(column, row) }
        ?: pieces.find { it.area.atLeast(reach).contains(column, row) }
}

private fun PlacedItem.covers(column: Int, row: Int): Boolean {
    val grid = gridAt(tick = 0)
    val y = row - (this.row + 1 - grid.height)
    if (y !in 0 until grid.height) return false
    val filled = (0 until grid.width).spanWhere { x -> grid[x, y] != PixelGrid.TRANSPARENT }
    return filled?.contains(column - this.column) == true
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

/** A place is free enough for a piece if less than one part in this many of it is hidden. */
private const val FREE_ENOUGH = 4
private const val MIDDLE = Cabin.COLUMNS / 2

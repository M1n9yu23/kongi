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
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.PlacedItem
import kotlin.math.abs

/** How far the band around a picked item reaches out from it, in art pixels. */
internal const val PICKED_BAND = 2

/** What a picked item is set off from the scene with, from the outside in: [material] to [width]. */
private enum class PickedBand(val material: Char, width: Int) {
    Line(Material.OUTLINE, width = PICKED_BAND),
    Glow(Material.FIREFLY, width = 1),
    ;

    /** Every step from a pixel of the band to one of the item. */
    val reach: List<Pair<Int, Int>> = (-width..width).flatMap { x ->
        (-width..width).map { y -> x to y }
    }.filter { (x, y) -> abs(x) + abs(y) <= width }
}

/**
 * Paints [placed] the way it looks while the user arranges it: the item itself with a band around
 * its outer contour, and none in the gaps inside it. The cord of one that hangs has no band.
 */
internal fun SceneCanvas.drawPicked(
    placed: PlacedItem,
    tick: Int = 0,
    snowy: Boolean = false,
    dye: Dye = Dye.None,
) {
    // Snow lies one row above what it is on.
    val whole = placed.area.grownBy(1)
    val item = SceneCanvas(whole.columns, whole.rows).apply { drawItem(placed, tick, snowy) }
    val spans = whole.rows.associateWith { row ->
        whole.columns.spanWhere { item[it, row] != PixelGrid.TRANSPARENT }
    }
    fun isInside(column: Int, row: Int) = spans[row]?.contains(column) == true
    if (placed.item.hasCord) drawCord(placed)
    PickedBand.entries.forEach { band ->
        paint { column, row ->
            val isNear = !isInside(column, row) &&
                band.reach.any { (x, y) -> isInside(column + x, row + y) }
            if (isNear) band.material else PixelGrid.TRANSPARENT
        }
    }
    drawItem(placed, tick, snowy, dye)
}

/**
 * Marks with dots of [material] where an item can be put in [rows], as far apart as items are put, on
 * the [bare] materials only.
 */
internal fun SceneCanvas.drawDots(rows: IntRange, bare: Set<Char>, material: Char) {
    for (row in ItemPlaces.dotRows(rows)) {
        for (column in ItemPlaces.DotColumns) {
            val isBare = column in columns && row in this.rows && this[column, row] in bare
            if (isBare) set(column, row, material)
        }
    }
}

/** Whether it hangs from the ceiling. */
internal val PlaceableItem.hasCord: Boolean
    get() = this is Furniture && spot == FurnitureSpot.Ceiling

/** Paints what [placed] hangs from, however far up the ceiling is. */
internal fun SceneCanvas.drawCord(placed: PlacedItem) {
    val area = placed.area
    val column = placed.column + area.width / 2
    for (row in rows.first until area.rows.first) set(column, row, Material.OUTLINE)
}

/** Returns from the first of these for which [isFilled] to the last, or null if there is none. */
internal inline fun IntRange.spanWhere(isFilled: (Int) -> Boolean): IntRange? {
    val first = firstOrNull(isFilled) ?: return null
    return first..last(isFilled)
}

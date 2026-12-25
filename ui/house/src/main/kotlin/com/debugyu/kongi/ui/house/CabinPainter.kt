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
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.YardBackdrop

/** Seen from the room, the world outside the window moves this many times slower. */
internal const val TICKS_PER_STEP_OUTSIDE = 3

/**
 * Paints [cabin] as it is at [tick], back to front: wall, floor, window, and then the furniture,
 * from what hangs on the wall to what stands closest. While [isBedInUse], the bed is drawn as it is
 * over someone who lies in it, but without them. With [guide], dots mark the part of the room a
 * piece that belongs there can be put on.
 */
internal fun SceneCanvas.drawCabin(
    cabin: Cabin,
    conditions: SceneConditions,
    tick: Int = 0,
    isBedInUse: Boolean = false,
    guide: FurnitureSpot? = null,
) {
    drawTiled(CabinArt.Wallpaper)
    drawRepeating(CabinArt.WoodenFloor)
    drawWindow(cabin.view, conditions, tick)
    if (Sunbeam.isIn(conditions)) drawSunbeam()
    if (guide != null) drawGuide(guide)
    cabin.backToFront().forEach { drawFurniture(it, cabin.dyeOf(it.item), tick, isBedInUse) }
    if (conditions.light == SceneLight.Night) light(cabin.lights())
}

/**
 * What covers someone in a room: the blanket of the [bed] they lie in, or null if they are not in
 * it, and the [furniture] that stands closer, from back to front. Both are in their [colors].
 */
internal data class CabinCover(
    val bed: PlacedFurniture?,
    val furniture: List<PlacedFurniture>,
    val colors: Map<Furniture, ItemColor>,
) {
    /** What of it moves by itself. */
    val movements: List<Movement> get() = furniture.mapNotNull { it.movement() }
}

/**
 * Returns what covers whoever is at [spot]. The piece that is [picked] does not count: it is drawn
 * over everything anyway.
 */
internal fun Cabin.coverAt(spot: SceneSpot, picked: Furniture? = null) = CabinCover(
    bed = bed.takeIf { spot == bedSpot },
    furniture = backToFront().drop(spot.piecesBehind).filter { it.item != picked },
    colors = colors,
)

/** Paints only [cover], and nothing where whoever is behind it can be seen. */
internal fun SceneCanvas.draw(cover: CabinCover, tick: Int = 0) {
    cover.bed?.let { bed ->
        val blanket = FurnitureArt.Blanket.let { if (bed.flipped) it.mirrored() else it }
        draw(blanket, bed.column, bed.row + 1 - blanket.height, cover.dyeOf(bed.item))
    }
    cover.furniture.forEach { drawFurniture(it, cover.dyeOf(it.item), tick, isBedInUse = false) }
}

private fun CabinCover.dyeOf(item: Furniture): Dye = Dye.of(item, colors[item])

internal fun Cabin.dyeOf(item: Furniture): Dye = Dye.of(item, colorOf(item))

/** Returns the furniture in the order it is painted. */
internal fun Cabin.backToFront(): List<PlacedFurniture> =
    furniture.sortedWith(compareBy({ it.item.spot }, { it.row }))

/** Returns what moves by itself in [cabin] and outside its window. */
internal fun movementsOf(cabin: Cabin): List<Movement> {
    val window = CabinArt.Window
    val outlook = Outlook.of(cabin.view)
    val columns = outlook.column until outlook.column + window.grid.width
    val rows = outlook.row until outlook.row + window.grid.height
    val outside = movementsOf(cabin.view, columns)
        .mapNotNull { it.within(columns, rows) }
        .map {
            it.movedBy(window.left - outlook.column, window.top - outlook.row)
                .copy(ticks = it.ticks * TICKS_PER_STEP_OUTSIDE)
        }
    return outside + cabin.furniture.mapNotNull { it.movement() }
}

/** Returns where steam rises from the furniture in this room. */
internal fun Cabin.steamSources(): List<SteamSource> = furniture.mapNotNull { it.steamSource() }

/** Marks the bare part of the room [spot] is about with dots, as far apart as pieces are put. */
private fun SceneCanvas.drawGuide(spot: FurnitureSpot) {
    val (places, bare) = when (spot) {
        FurnitureSpot.Wall, FurnitureSpot.Ceiling ->
            ItemPlaces.WallRows to CabinTokens.BareWall

        FurnitureSpot.FloorCovering, FurnitureSpot.Floor ->
            ItemPlaces.CabinFloorRows to CabinTokens.BareFloor
    }
    drawDots(places, bare, Material.PAPER)
}

private fun SceneCanvas.drawWindow(view: YardBackdrop, conditions: SceneConditions, tick: Int) {
    val window = CabinArt.Window
    val outlook = Outlook.of(view)
    val outdoors = SceneCanvas(
        columns = outlook.column until outlook.column + window.grid.width,
        rows = outlook.row until outlook.row + window.grid.height,
    )
    outdoors.drawOutdoors(
        backdrop = view,
        light = conditions.light,
        sun = outlook.sun,
        snowy = conditions.snowing,
        tick = tick / TICKS_PER_STEP_OUTSIDE,
    )
    drawWindow(window, outdoors)
}

private fun SceneCanvas.drawFurniture(
    placed: PlacedFurniture,
    dye: Dye,
    tick: Int,
    isBedInUse: Boolean,
) {
    if (isBedInUse && placed.item == Furniture.Bed) {
        val bed = CabinTokens.BedInUse.let { if (placed.flipped) it.mirrored() else it }
        draw(bed, placed.column, placed.row + 1 - bed.height, dye)
    } else {
        drawItem(placed, tick, dye = dye)
        if (placed.item.hasCord) drawCord(placed)
    }
}

/**
 * Returns the light this room only has at night with [held], which it is not part of, or null if
 * that makes no difference. A lamp also lights the rug if it is the first one, and the rug is lit
 * wherever it is held while there is a lamp.
 */
internal fun Cabin.lampFrom(held: PlacedFurniture): SceneCanvas? =
    lampOf(put(held).lights() - lights().keys)

/**
 * Returns what shines in this room at night, and how. A rug gives no light of its own, but while any
 * lamp is on it catches enough to brighten the floor around it.
 */
private fun Cabin.lights(): Map<PlacedItem, ItemLight> {
    val lamps = furniture.lights()
    val rug = this[Furniture.Rug]?.takeIf { lamps.isNotEmpty() } ?: return lamps
    return lamps + (rug to CabinTokens.RugLight)
}

/**
 * The piece of a backdrop the window looks out on: the [column] and [row] of the yard behind the
 * window's top left corner, and where the sun and the moon stand so that the window shows them.
 */
private class Outlook(val column: Int, val row: Int, val sun: SunPlace) {
    companion object {
        /** Between the stalks. */
        private val Grove = Outlook(5, -69, SunPlace(column = 25, raised = 0))

        /** The bridge and one of the cherry trees. */
        private val River = Outlook(35, -59, SunPlace(column = 72, raised = -9))

        /** The sailing boat. */
        private val Sea = Outlook(78, -63, SunPlace(column = 100, raised = -4))

        /** The pavilion and one of the maples. */
        private val Mountain = Outlook(85, -69, SunPlace(column = 121, raised = 8))

        /** The cabin with the smoking chimney. */
        private val Village = Outlook(63, -62, SunPlace(column = 103, raised = -5))

        fun of(view: YardBackdrop): Outlook = when (view) {
            YardBackdrop.BambooGrove -> Grove
            YardBackdrop.CherryRiver -> River
            YardBackdrop.SummerSea -> Sea
            YardBackdrop.MapleMountain -> Mountain
            YardBackdrop.SnowyVillage -> Village
        }
    }
}

private object CabinTokens {
    val BareWall = setOf(Material.WALL, Material.WALL_PATTERN)
    val BareFloor = setOf(Material.FLOORBOARD, Material.FLOOR_GAP)
    val BedInUse = FurnitureArt.UncoveredBed.overlay(FurnitureArt.Blanket)
    val RugLight = ItemLight(column = 29, height = 11, glow = Glow(columns = 46, rows = 18))
}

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
import com.debugyu.kongi.domain.house.model.YardBackdrop
import kotlin.math.abs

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
    cabin.backToFront().forEach { drawFurniture(it, tick, isBedInUse) }
    if (conditions.light == SceneLight.Night) light(cabin.lights())
}

/**
 * What covers someone in a room: the blanket of the [bed] they lie in, or null if they are not in
 * it, and the [furniture] that stands closer, from back to front.
 */
internal data class CabinCover(val bed: PlacedFurniture?, val furniture: List<PlacedFurniture>) {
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
)

/** Paints only [cover], and nothing where whoever is behind it can be seen. */
internal fun SceneCanvas.draw(cover: CabinCover, tick: Int = 0) {
    cover.bed?.let { bed ->
        val blanket = FurnitureArt.Blanket.let { if (bed.flipped) it.mirrored() else it }
        draw(blanket, bed.column, bed.row + 1 - blanket.height)
    }
    cover.furniture.forEach { drawFurniture(it, tick, isBedInUse = false) }
}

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

internal fun PlacedFurniture.movement(): Movement? = FurnitureLook.of(item).ticksPerFrame?.let {
    val grid = gridAt(tick = 0)
    grid.movement(column, row + 1 - grid.height, ticks = it)
}

/** Returns where steam rises from the furniture in this room. */
internal fun Cabin.steamSources(): List<SteamSource> = furniture.mapNotNull { placed ->
    FurnitureLook.of(placed.item).steam?.let { steam ->
        val width = placed.gridAt(tick = 0).width
        SteamSource(
            column = placed.column +
                if (placed.flipped) width - steam.column - SteamSource.WIDTH else steam.column,
            row = placed.row - steam.row,
        )
    }
}

/**
 * Paints [placed] the way it looks while the user arranges it: the piece itself with a band around
 * its outer contour, and none in the gaps inside it. The cord of one that hangs has no band.
 */
internal fun SceneCanvas.drawPicked(placed: PlacedFurniture, tick: Int = 0) {
    val grid = placed.gridAt(tick)
    val top = placed.row + 1 - grid.height
    val spans = List(grid.height) { y -> grid.filledColumns(y) }
    if (placed.item.spot == FurnitureSpot.Ceiling) drawCord(placed.column + grid.width / 2, top)
    fun isInside(column: Int, row: Int) =
        spans.getOrNull(row - top)?.contains(column - placed.column) == true
    PickedBand.entries.forEach { band ->
        paint { column, row ->
            val isNear = !isInside(column, row) &&
                band.reach.any { (x, y) -> isInside(column + x, row + y) }
            if (isNear) band.material else PixelGrid.TRANSPARENT
        }
    }
    draw(grid, placed.column, top)
}

/** Returns the columns of row [y] from the first painted pixel to the last, or null if it is empty. */
internal fun PixelGrid.filledColumns(y: Int): IntRange? {
    val painted = (0 until width).filter { x -> this[x, y] != PixelGrid.TRANSPARENT }
    return if (painted.isEmpty()) null else painted.first()..painted.last()
}

/** Marks the bare part of the room [spot] is about with dots, as far apart as pieces are put. */
private fun SceneCanvas.drawGuide(spot: FurnitureSpot) {
    val (places, bare) = when (spot) {
        FurnitureSpot.Wall, FurnitureSpot.Ceiling ->
            CabinPlaces.WallRows to CabinTokens.BareWall

        FurnitureSpot.FloorCovering, FurnitureSpot.Floor ->
            CabinPlaces.FloorRows to CabinTokens.BareFloor
    }
    for (row in CabinPlaces.dotRows(places)) {
        for (column in CabinPlaces.DotColumns) {
            val isBare = column in columns && row in rows && this[column, row] in bare
            if (isBare) set(column, row, Material.PAPER)
        }
    }
}

/** The pixels this piece takes up. */
val PlacedFurniture.area: SceneArea
    get() {
        val grid = gridAt(tick = 0)
        return SceneArea(
            columns = column until column + grid.width,
            rows = row + 1 - grid.height..row,
        )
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

private fun SceneCanvas.drawFurniture(placed: PlacedFurniture, tick: Int, isBedInUse: Boolean) {
    val grid = if (isBedInUse && placed.item == Furniture.Bed) {
        if (placed.flipped) CabinTokens.BedInUse.mirrored() else CabinTokens.BedInUse
    } else {
        placed.gridAt(tick)
    }
    val top = placed.row + 1 - grid.height
    draw(grid, placed.column, top)
    if (placed.item.spot == FurnitureSpot.Ceiling) {
        drawCord(placed.column + grid.width / 2, top)
    }
}

/** Paints what a piece with its top at row [top] hangs from, however far up the ceiling is. */
private fun SceneCanvas.drawCord(column: Int, top: Int) {
    for (row in rows.first until top) set(column, row, Material.OUTLINE)
}

/**
 * Returns the light this room only has at night with [held], which it is not part of, or null if
 * that makes no difference. A lamp also lights the rug if it is the first one, and the rug is lit
 * wherever it is held while there is a lamp.
 */
internal fun Cabin.lampFrom(held: PlacedFurniture): SceneCanvas? {
    val lights = put(held).lights() - lights().keys
    if (lights.isEmpty()) return null
    val area = lights.map { (placed, light) -> light.areaAround(placed) }
        .reduce(SceneArea::joinedWith)
    return SceneCanvas(area.columns, area.rows).apply { light(lights) }
}

/**
 * Returns what shines in this room at night, and how. A rug gives no light of its own, but while any
 * lamp is on it catches enough to brighten the floor around it.
 */
private fun Cabin.lights(): Map<PlacedFurniture, ItemLight> {
    val lamps = furniture.mapNotNull { placed ->
        FurnitureLook.of(placed.item).light?.let { placed to it }
    }
    val rug = this[Furniture.Rug]?.takeIf { lamps.isNotEmpty() }
    return lamps.toMap() + listOfNotNull(rug?.let { it to CabinTokens.RugLight })
}

/**
 * Lights what is around everything in [lights]. The rug itself is lit all over, since the sparse
 * dots at the edge of a light would spoil its pattern.
 */
private fun SceneCanvas.light(lights: Map<PlacedFurniture, ItemLight>) =
    lights.forEach { (placed, light) ->
        light(light, placed.gridAt(tick = 0), placed.column, placed.row, placed.flipped)
        if (placed.item == Furniture.Rug) lightAll(placed.area.columns, placed.area.rows)
    }

private fun ItemLight.areaAround(placed: PlacedFurniture): SceneArea =
    areaAround(placed.gridAt(tick = 0), placed.column, placed.row, placed.flipped)

internal fun PlacedFurniture.gridAt(tick: Int): PixelGrid {
    val look = FurnitureLook.of(item)
    val frames = if (flipped) look.mirrored else look.frames
    return if (look.ticksPerFrame == null) {
        frames.first()
    } else {
        frames[tick / look.ticksPerFrame % frames.size]
    }
}

/**
 * How a piece of [Furniture] is drawn, what light it gives and where it steams: [steam] is counted
 * from its left edge and up from its lowest row. One that moves shows its [frames] over and over,
 * each for [ticksPerFrame] ticks.
 */
private class FurnitureLook(
    val frames: List<PixelGrid>,
    val ticksPerFrame: Int? = null,
    val light: ItemLight? = null,
    val steam: SteamSource? = null,
) {
    constructor(grid: PixelGrid, light: ItemLight? = null, steam: SteamSource? = null) :
        this(listOf(grid), ticksPerFrame = null, light, steam)

    val mirrored: List<PixelGrid> by lazy { frames.map { it.mirrored() } }

    companion object {
        private val looks = Furniture.entries.associateWith { item ->
            when (item) {
                Furniture.Bed -> FurnitureLook(FurnitureArt.Bed)

                Furniture.Bookshelf -> FurnitureLook(FurnitureArt.Bookshelf)

                Furniture.Stove -> FurnitureLook(
                    frames = FurnitureArt.Stove,
                    ticksPerFrame = 3,
                    light = ItemLight(column = 11, height = 11, glow = Glow(26, 26)),
                    steam = SteamSource(column = 3, row = 31),
                )

                Furniture.PottedBamboo -> FurnitureLook(FurnitureArt.PottedBamboo)

                Furniture.TeaTable -> FurnitureLook(
                    grid = FurnitureArt.TeaTable,
                    steam = SteamSource(column = 18, row = 12),
                )

                Furniture.Rug -> FurnitureLook(FurnitureArt.Rug)

                Furniture.PaperLantern -> FurnitureLook(
                    grid = FurnitureArt.PaperLantern,
                    light = ItemLight(column = 7, height = 7, glow = Glow(40, 38)),
                )

                Furniture.SeaPicture -> FurnitureLook(FurnitureArt.SeaPicture)

                Furniture.LeafPicture -> FurnitureLook(FurnitureArt.LeafPicture)

                Furniture.Sofa -> FurnitureLook(FurnitureArt.Sofa)

                Furniture.Desk -> FurnitureLook(
                    grid = FurnitureArt.Desk,
                    light = ItemLight(column = 5, height = 17, glow = Glow(22, 20)),
                )

                Furniture.Clock -> FurnitureLook(FurnitureArt.Clock)

                Furniture.Cushion -> FurnitureLook(FurnitureArt.Cushion)

                Furniture.FloorLamp -> FurnitureLook(
                    grid = FurnitureArt.FloorLamp,
                    light = ItemLight(column = 7, height = 28, glow = Glow(32, 32)),
                )
            }
        }

        fun of(item: Furniture): FurnitureLook = looks.getValue(item)
    }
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

/** How far the band around a picked piece reaches out from it, in art pixels. */
internal const val PICKED_BAND = 2

/** What a picked piece is set off from the room with, from the outside in: [material] to [width]. */
private enum class PickedBand(val material: Char, width: Int) {
    Line(Material.OUTLINE, width = PICKED_BAND),
    Glow(Material.FIREFLY, width = 1),
    ;

    /** Every step from a pixel of the band to one of the piece. */
    val reach: List<Pair<Int, Int>> = (-width..width).flatMap { x ->
        (-width..width).map { y -> x to y }
    }.filter { (x, y) -> abs(x) + abs(y) <= width }
}

private object CabinTokens {
    val BareWall = setOf(Material.WALL, Material.WALL_PATTERN)
    val BareFloor = setOf(Material.FLOORBOARD, Material.FLOOR_GAP)
    val BedInUse = FurnitureArt.UncoveredBed.overlay(FurnitureArt.Blanket)
    val RugLight = ItemLight(column = 29, height = 11, glow = Glow(columns = 46, rows = 18))
}

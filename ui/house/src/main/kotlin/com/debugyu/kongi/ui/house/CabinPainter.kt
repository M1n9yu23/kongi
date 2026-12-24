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

/** Seen from the room, the world outside the window moves this many times slower. */
internal const val TICKS_PER_STEP_OUTSIDE = 3

/**
 * Paints [cabin] as it is at [tick], back to front: wall, floor, window, and then the furniture,
 * from what hangs on the wall to what stands closest. While [isBedInUse], the bed is drawn as it is
 * over someone who lies in it, but without them.
 */
internal fun SceneCanvas.drawCabin(
    cabin: Cabin,
    conditions: SceneConditions,
    tick: Int = 0,
    isBedInUse: Boolean = false,
) {
    drawTiled(CabinArt.Wallpaper)
    drawRepeating(CabinArt.WoodenFloor)
    drawWindow(cabin.view, conditions, tick)
    if (Sunbeam.isIn(conditions)) drawSunbeam()
    cabin.backToFront().forEach { drawFurniture(it, tick, isBedInUse) }
    if (conditions.light == SceneLight.Night) lightLamps(cabin.furniture)
}

/**
 * Paints only what covers whoever is at [spot] in [cabin], and nothing where they can be seen: the
 * furniture that stands closer and, in the bed, its blanket.
 */
internal fun SceneCanvas.drawInFrontOf(spot: SceneSpot, cabin: Cabin, tick: Int = 0) {
    if (spot == cabin.bedSpot) {
        cabin.bed?.let { bed ->
            val blanket = FurnitureArt.Blanket.let { if (bed.flipped) it.mirrored() else it }
            draw(blanket, bed.column, bed.row + 1 - blanket.height)
        }
    }
    cabin.inFrontOf(spot).forEach { drawFurniture(it, tick, isBedInUse = false) }
}

/** Returns what moves by itself of the furniture that covers whoever is at [spot]. */
internal fun Cabin.movementsInFrontOf(spot: SceneSpot): List<Movement> =
    inFrontOf(spot).mapNotNull { it.movement() }

/** Returns the furniture in the order it is painted. */
internal fun Cabin.backToFront(): List<PlacedFurniture> =
    furniture.sortedWith(compareBy({ it.item.spot }, { it.row }))

private fun Cabin.inFrontOf(spot: SceneSpot): List<PlacedFurniture> =
    backToFront().drop(spot.piecesBehind)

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

private fun PlacedFurniture.movement(): Movement? = FurnitureLook.of(item).ticksPerFrame?.let {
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

/** Returns where the bed in this room is, or null if there is none. */
internal fun Cabin.bedArea(): SceneArea? = bed?.let { placed ->
    val grid = placed.gridAt(tick = 0)
    SceneArea(
        columns = placed.column until placed.column + grid.width,
        rows = placed.row + 1 - grid.height..placed.row,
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
        // The cord it hangs from, however far up the ceiling is.
        for (row in rows.first until top) {
            set(placed.column + grid.width / 2, row, Material.OUTLINE)
        }
    }
}

/**
 * Lights what is around every lamp in [furniture]. A rug gives no light of its own, but while any
 * lamp is on it catches enough to brighten the floor around it. The rug itself is lit all over,
 * since the sparse dots at the edge of a light would spoil its pattern.
 */
private fun SceneCanvas.lightLamps(furniture: List<PlacedFurniture>) {
    val lamps = furniture.filter { FurnitureLook.of(it.item).light != null }
    if (lamps.isEmpty()) return
    lamps.forEach { lamp -> FurnitureLook.of(lamp.item).light?.let { lightAround(lamp, it) } }
    furniture.filter { it.item.spot == FurnitureSpot.FloorCovering }.forEach { rug ->
        lightAround(rug, CabinTokens.RugLight)
        lightAll(
            columns = rug.column until rug.column + FurnitureArt.Rug.width,
            rows = rug.row + 1 - FurnitureArt.Rug.height..rug.row,
        )
    }
}

private fun SceneCanvas.lightAround(placed: PlacedFurniture, light: ItemLight) =
    light(light, placed.gridAt(tick = 0), placed.column, placed.row, placed.flipped)

private fun PlacedFurniture.gridAt(tick: Int): PixelGrid {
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

private object CabinTokens {
    val BedInUse = FurnitureArt.UncoveredBed.overlay(FurnitureArt.Blanket)
    val RugLight = ItemLight(column = 29, height = 11, glow = Glow(columns = 46, rows = 18))
}

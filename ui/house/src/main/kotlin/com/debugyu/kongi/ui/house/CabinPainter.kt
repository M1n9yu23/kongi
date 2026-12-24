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

/**
 * Paints [cabin] back to front: wall, floor, window, and then the furniture, from what hangs on the
 * wall to what stands closest.
 */
internal fun SceneCanvas.drawCabin(cabin: Cabin, conditions: SceneConditions) {
    drawTiled(CabinArt.Wallpaper)
    drawRepeating(CabinArt.WoodenFloor)
    drawWindow(cabin.view, conditions)
    cabin.furniture
        .sortedWith(compareBy({ it.item.spot }, { it.row }))
        .forEach { drawFurniture(it) }
    if (conditions.light == SceneLight.Night) lightLamps(cabin.furniture)
}

private fun SceneCanvas.drawWindow(view: YardBackdrop, conditions: SceneConditions) {
    val window = CabinArt.Window
    val outlook = Outlook.of(view)
    val outdoors = SceneCanvas(
        columns = outlook.column until outlook.column + window.grid.width,
        rows = outlook.row until outlook.row + window.grid.height,
    )
    outdoors.drawOutdoors(view, conditions.light, outlook.sun, conditions.snowing)
    drawWindow(window, outdoors)
}

private fun SceneCanvas.drawFurniture(placed: PlacedFurniture) {
    val grid = placed.grid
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
            columns = rug.column until rug.column + rug.grid.width,
            rows = rug.row + 1 - rug.grid.height..rug.row,
        )
    }
}

private fun SceneCanvas.lightAround(placed: PlacedFurniture, light: ItemLight) =
    light(light, placed.grid, placed.column, placed.row, placed.flipped)

private val PlacedFurniture.grid: PixelGrid
    get() = FurnitureLook.of(item).let { if (flipped) it.mirrored else it.grid }

/** How a piece of [Furniture] is drawn, and what light it gives. */
private class FurnitureLook(val grid: PixelGrid, val light: ItemLight? = null) {

    val mirrored: PixelGrid by lazy { grid.mirrored() }

    companion object {
        private val looks = Furniture.entries.associateWith { item ->
            when (item) {
                Furniture.Bed -> FurnitureLook(FurnitureArt.Bed)

                Furniture.Bookshelf -> FurnitureLook(FurnitureArt.Bookshelf)

                Furniture.Stove -> FurnitureLook(
                    grid = FurnitureArt.Stove,
                    light = ItemLight(column = 11, height = 11, glow = Glow(26, 26)),
                )

                Furniture.PottedBamboo -> FurnitureLook(FurnitureArt.PottedBamboo)

                Furniture.TeaTable -> FurnitureLook(FurnitureArt.TeaTable)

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
    val RugLight = ItemLight(column = 29, height = 11, glow = Glow(columns = 46, rows = 18))
}

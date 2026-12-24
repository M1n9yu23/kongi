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
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * Paints [yard] back to front: sky, backdrop, fence, ground, and then the items from the farthest
 * to the closest.
 */
internal fun SceneCanvas.drawYard(yard: Yard, conditions: SceneConditions) {
    val snowy = conditions.snowing || yard.ground == YardGround.Snow
    drawSky(conditions.light, sunOver(yard.backdrop))
    drawExtended(backdropArt(yard.backdrop))
    if (snowy) replace(Material.HILL, Material.SNOW)
    drawFence(yard.fence, snowy)
    if (yard.fence != YardFence.None && yard.ground.hasPath) drawGate(snowy)
    drawGround(if (snowy) YardGround.Snow else yard.ground, open = yard.fence == YardFence.None)
    if (conditions.spring && !snowy && yard.backdrop == YardBackdrop.BambooGrove) drawShoots()
    val lampsLit = conditions.light == SceneLight.Night
    yard.items.sortedBy { it.depth }.forEach { drawItem(it, snowy, lampsLit) }
}

private fun backdropArt(backdrop: YardBackdrop): SceneArt = when (backdrop) {
    YardBackdrop.BambooGrove -> BambooGroveArt.Backdrop
    YardBackdrop.CherryRiver -> CherryRiverArt.Backdrop
    YardBackdrop.SummerSea -> SummerSeaArt.Backdrop
    YardBackdrop.MapleMountain -> MapleMountainArt.Backdrop
    YardBackdrop.SnowyVillage -> SnowyVillageArt.Backdrop
}

/** The sun and the moon move aside where a chimney smokes in the middle of the sky. */
private fun sunOver(backdrop: YardBackdrop): SunPlace =
    if (backdrop == YardBackdrop.SnowyVillage) SunPlace.Right else SunPlace.Middle

private val YardGround.hasPath: Boolean
    get() = this == YardGround.DirtPath || this == YardGround.SteppingStones

private fun SceneCanvas.drawFence(fence: YardFence, snowy: Boolean) {
    when (fence) {
        YardFence.StoneWall ->
            drawRepeating(if (snowy) FenceArt.SnowyStoneWall else FenceArt.StoneWall)

        YardFence.WoodenFence ->
            drawRepeating(if (snowy) FenceArt.SnowyWoodenFence else FenceArt.WoodenFence)

        YardFence.None -> Unit
    }
}

private fun SceneCanvas.drawGate(snowy: Boolean) {
    val gate = FenceArt.Gate
    draw(gate)
    if (snowy) coverTops(gate.grid, gate.left, gate.top, Material.SNOW)
}

private fun SceneCanvas.drawGround(ground: YardGround, open: Boolean) {
    val base = when (ground) {
        YardGround.Sand -> Material.SAND
        YardGround.Snow -> Material.SNOW
        YardGround.Grass, YardGround.DirtPath, YardGround.SteppingStones -> Material.GRASS
    }
    paint { _, row -> if (row >= 0) base else PixelGrid.TRANSPARENT }
    draw(if (ground == YardGround.Sand) GroundArt.SandSpecks else GroundArt.GrassTufts)
    when (ground) {
        YardGround.DirtPath -> draw(if (open) GroundArt.PathAway else GroundArt.PathToGate)

        YardGround.SteppingStones -> draw(GroundArt.Stones)

        // The tips of the grass show through as shadows.
        YardGround.Snow -> replace(Material.GRASS_TUFT, Material.SNOW_SHADE)

        YardGround.Grass, YardGround.Sand -> Unit
    }
}

private fun SceneCanvas.drawShoots() {
    val shoot = YardItemArt.BambooShoot
    YardTokens.Shoots.forEach { (column, depth) -> draw(shoot, column, depth + 1 - shoot.height) }
}

private fun SceneCanvas.drawItem(placed: PlacedYardItem, snowy: Boolean, lampsLit: Boolean) {
    val look = YardItemLook.of(placed.item)
    val art = if (snowy && look.frozen != null) look.frozen else look.grid
    val grid = if (placed.flipped) art.mirrored() else art
    val top = placed.depth + 1 - grid.height
    draw(grid, placed.column, top)
    if (snowy && look.catchesSnow) coverTops(grid, placed.column, top, Material.SNOW)
    look.light?.takeIf { lampsLit }?.let { light ->
        val column = if (placed.flipped) grid.width - light.column else light.column
        light(placed.column + column, placed.depth - light.height, light.glow)
    }
}

/** How a [YardItem] is drawn, what the snow does to it and what light it gives. */
private class YardItemLook(
    val grid: PixelGrid,
    val catchesSnow: Boolean = true,
    val frozen: PixelGrid? = null,
    val light: ItemLight? = null,
) {
    companion object {
        private val looks = YardItem.entries.associateWith { item ->
            when (item) {
                YardItem.Jars -> YardItemLook(YardItemArt.Jars)

                YardItem.Deck -> YardItemLook(YardItemArt.Deck)

                YardItem.StoneLantern -> YardItemLook(
                    grid = YardItemArt.StoneLantern,
                    light = ItemLight(
                        column = 8,
                        height = 15,
                        glow = Glow(columns = 26, rows = 26),
                    ),
                )

                YardItem.Pond -> YardItemLook(
                    grid = YardItemArt.Pond,
                    catchesSnow = false,
                    frozen = YardItemArt.FrozenPond,
                )

                YardItem.FlowerBed -> YardItemLook(YardItemArt.FlowerBed)

                YardItem.VegetablePatch -> YardItemLook(YardItemArt.VegetablePatch)

                YardItem.Campfire -> YardItemLook(
                    grid = YardItemArt.Campfire,
                    catchesSnow = false,
                    light = ItemLight(
                        column = 11,
                        height = 6,
                        glow = Glow(columns = 30, rows = 20),
                    ),
                )

                YardItem.PersimmonTree -> YardItemLook(YardItemArt.PersimmonTree)

                // Swings in the wind, so nothing stays on it.
                YardItem.Swing -> YardItemLook(YardItemArt.Swing, catchesSnow = false)
            }
        }

        fun of(item: YardItem): YardItemLook = looks.getValue(item)
    }
}

/** A light [column] columns from the item's left edge and [height] rows above where it stands. */
private class ItemLight(val column: Int, val height: Int, val glow: Glow)

private object YardTokens {
    /** Column and depth of each bamboo shoot. */
    val Shoots = listOf(46 to 5, 53 to 8, 90 to 5)
}

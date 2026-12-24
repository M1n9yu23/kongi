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
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * Paints [yard] as it is at [tick], back to front: sky, backdrop, fence, ground, and then the items
 * from the farthest to the closest.
 */
internal fun SceneCanvas.drawYard(yard: Yard, conditions: SceneConditions, tick: Int = 0) {
    val snowy = yard.isSnowy(conditions)
    drawOutdoors(yard.backdrop, conditions.light, sunOver(yard, conditions), snowy, tick)
    drawFence(yard.fence, snowy)
    if (yard.fence != YardFence.None && yard.ground.hasPath) drawGate(snowy)
    drawGround(if (snowy) YardGround.Snow else yard.ground, open = yard.fence == YardFence.None)
    if (conditions.spring && !snowy && yard.backdrop == YardBackdrop.BambooGrove) drawShoots()
    val lampsLit = conditions.light == SceneLight.Night
    yard.backToFront().forEach { drawItem(it, snowy, lampsLit, tick) }
}

/**
 * Paints only what covers whoever is at [spot] in [yard], and nothing where they can be seen: the
 * items that stand closer, with the snow on them.
 */
internal fun SceneCanvas.drawInFrontOf(
    spot: SceneSpot,
    yard: Yard,
    conditions: SceneConditions,
    tick: Int = 0,
) = yard.inFrontOf(spot).forEach {
    drawItem(it, snowy = yard.isSnowy(conditions), lampsLit = false, tick)
}

/** Returns what moves by itself of the items that cover whoever is at [spot]. */
internal fun Yard.movementsInFrontOf(spot: SceneSpot): List<Movement> =
    inFrontOf(spot).mapNotNull { it.movement() }

/** Returns the items in the order they are painted. */
internal fun Yard.backToFront(): List<PlacedYardItem> = items.sortedBy { it.depth }

private fun Yard.inFrontOf(spot: SceneSpot): List<PlacedYardItem> =
    backToFront().drop(spot.piecesBehind)

private fun Yard.isSnowy(conditions: SceneConditions): Boolean =
    conditions.snowing || ground == YardGround.Snow

/** Returns what moves by itself in [yard], in a scene that shows [columns]. */
internal fun movementsOf(yard: Yard, columns: IntRange): List<Movement> =
    movementsOf(yard.backdrop, columns) + yard.items.mapNotNull { it.movement() }

private fun PlacedYardItem.movement(): Movement? {
    val look = YardItemLook.of(item)
    val grid = look.frames.first()
    return look.ticksPerFrame?.let { grid.movement(column, depth + 1 - grid.height, ticks = it) }
}

/**
 * The sun and the moon move aside where a chimney smokes in the middle of the sky, and lower where
 * a shooting star would otherwise seem to come out of the moon.
 */
private fun sunOver(yard: Yard, conditions: SceneConditions): SunPlace = when {
    HouseEffect.ShootingStars in conditions.effects -> YardTokens.SunBelowTheStars
    yard.backdrop == YardBackdrop.SnowyVillage -> YardTokens.SunAside
    else -> YardTokens.Sun
}

/** The columns around each deck, whose front and whoever sits on it fog does not hide. */
internal fun Yard.clearings(): List<IntRange> = items.filter { it.item == YardItem.Deck }.map {
    it.column - YardTokens.CLEARING_LEFT..it.column + YardTokens.CLEARING_RIGHT
}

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

private fun SceneCanvas.drawItem(
    placed: PlacedYardItem,
    snowy: Boolean,
    lampsLit: Boolean,
    tick: Int,
) {
    val look = YardItemLook.of(placed.item)
    val art = if (snowy && look.frozen != null) look.frozen else look.frameAt(tick)
    val grid = if (placed.flipped) art.mirrored() else art
    val top = placed.depth + 1 - grid.height
    draw(grid, placed.column, top)
    if (snowy && look.catchesSnow) coverTops(grid, placed.column, top, Material.SNOW)
    look.light?.takeIf { lampsLit }?.let { light ->
        light(light, grid, placed.column, placed.depth, placed.flipped)
    }
}

/**
 * How a [YardItem] is drawn, what the snow does to it and what light it gives. One that moves shows
 * its [frames] over and over, each for [ticksPerFrame] ticks.
 */
private class YardItemLook(
    val frames: List<PixelGrid>,
    val ticksPerFrame: Int? = null,
    val catchesSnow: Boolean = true,
    val frozen: PixelGrid? = null,
    val light: ItemLight? = null,
) {
    constructor(
        grid: PixelGrid,
        catchesSnow: Boolean = true,
        frozen: PixelGrid? = null,
        light: ItemLight? = null,
    ) : this(listOf(grid), ticksPerFrame = null, catchesSnow, frozen, light)

    fun frameAt(tick: Int): PixelGrid =
        if (ticksPerFrame == null) frames.first() else frames[tick / ticksPerFrame % frames.size]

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
                    frames = YardItemArt.Campfire,
                    ticksPerFrame = 2,
                    catchesSnow = false,
                    light = ItemLight(
                        column = 11,
                        height = 6,
                        glow = Glow(columns = 30, rows = 20),
                    ),
                )

                YardItem.PersimmonTree -> YardItemLook(YardItemArt.PersimmonTree)

                // Swings in the wind, so nothing stays on it.
                YardItem.Swing -> {
                    val (rest, right, left) = YardItemArt.Swing
                    YardItemLook(
                        frames = listOf(rest, right, right, rest, left, left),
                        ticksPerFrame = 4,
                        catchesSnow = false,
                    )
                }
            }
        }

        fun of(item: YardItem): YardItemLook = looks.getValue(item)
    }
}

private object YardTokens {
    const val CLEARING_LEFT = 2
    const val CLEARING_RIGHT = 44

    val Sun = SunPlace(column = 85, raised = 0)
    val SunBelowTheStars = SunPlace(column = 100, raised = -14)
    val SunAside = SunPlace(column = 122, raised = 10)

    /** Column and depth of each bamboo shoot. */
    val Shoots = listOf(46 to 5, 53 to 8, 90 to 5)
}

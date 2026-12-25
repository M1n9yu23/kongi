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
 * from the farthest to the closest. With [hasGuide], dots mark where an item can be put.
 */
internal fun SceneCanvas.drawYard(
    yard: Yard,
    conditions: SceneConditions,
    tick: Int = 0,
    hasGuide: Boolean = false,
) {
    val snowy = yard.isSnowy(conditions)
    val ground = if (snowy) YardGround.Snow else yard.ground
    drawOutdoors(yard.backdrop, conditions.light, yard.sunIn(conditions), snowy, tick)
    drawFence(yard.fence, snowy)
    if (yard.fence != YardFence.None && yard.ground.hasPath) drawGate(snowy)
    drawGround(ground, open = yard.fence == YardFence.None)
    if (conditions.spring && !snowy && yard.backdrop == YardBackdrop.BambooGrove) drawShoots()
    if (hasGuide) drawGuide(ground)
    yard.backToFront().forEach { drawItem(it, tick, snowy) }
    if (conditions.light == SceneLight.Night) light(yard.items.lights())
}

/**
 * Paints only what covers whoever is at [spot] in [yard], and nothing where they can be seen: the
 * items that stand closer, with the snow on them. The one that is [picked] does not count: it is
 * drawn over everything anyway.
 */
internal fun SceneCanvas.drawInFrontOf(
    spot: SceneSpot,
    yard: Yard,
    conditions: SceneConditions,
    tick: Int = 0,
    picked: YardItem? = null,
) = yard.inFrontOf(spot, picked).forEach { drawItem(it, tick, yard.isSnowy(conditions)) }

/** Returns what moves by itself of the items that cover whoever is at [spot], but not [picked]. */
internal fun Yard.movementsInFrontOf(spot: SceneSpot, picked: YardItem? = null): List<Movement> =
    inFrontOf(spot, picked).mapNotNull { it.movement() }

/** Returns the items in the order they are painted. */
internal fun Yard.backToFront(): List<PlacedYardItem> = items.sortedBy { it.row }

private fun Yard.inFrontOf(spot: SceneSpot, picked: YardItem?): List<PlacedYardItem> =
    backToFront().drop(spot.piecesBehind).filter { it.item != picked }

/** Whether snow lies in this yard. */
internal fun Yard.isSnowy(conditions: SceneConditions): Boolean =
    conditions.snowing || ground == YardGround.Snow

/** Returns what moves by itself in [yard], in a scene that shows [columns]. */
internal fun movementsOf(yard: Yard, columns: IntRange): List<Movement> =
    movementsOf(yard.backdrop, columns) + yard.items.mapNotNull { it.movement() }

/**
 * The sun and the moon move aside where a chimney smokes in the middle of the sky, and lower where
 * a shooting star would otherwise seem to come out of the moon.
 */
internal fun Yard.sunIn(conditions: SceneConditions): SunPlace = when {
    HouseEffect.ShootingStars in conditions.effects -> YardTokens.SunBelowTheStars
    backdrop == YardBackdrop.SnowyVillage -> YardTokens.SunAside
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

/** Marks the bare ground with dots, where items can be put. They stand out from it in any light. */
private fun SceneCanvas.drawGuide(ground: YardGround) {
    val rows = ItemPlaces.YardFloorRows
    when (ground) {
        YardGround.Grass, YardGround.DirtPath, YardGround.SteppingStones ->
            drawDots(rows, setOf(Material.GRASS, Material.GRASS_TUFT), Material.PAPER)

        YardGround.Sand -> drawDots(rows, setOf(Material.SAND), Material.FOAM)

        YardGround.Snow ->
            drawDots(rows, setOf(Material.SNOW, Material.SNOW_SHADE), Material.RIPPLE)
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

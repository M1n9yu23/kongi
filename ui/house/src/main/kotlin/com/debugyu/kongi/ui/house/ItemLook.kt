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
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * How a [PlaceableItem] is drawn, what light it gives and what the snow does to it. One that moves
 * shows its [frames] over and over, each for [ticksPerFrame] ticks.
 *
 * @property steam where it steams, counted from its left edge and up from its lowest row.
 * @property catchesSnow whether snow stays on it, out in the yard.
 * @property frozen what it looks like in the snow, if that is something else.
 */
internal class ItemLook(
    private val frames: List<PixelGrid>,
    val ticksPerFrame: Int? = null,
    val light: ItemLight? = null,
    val steam: SteamSource? = null,
    val catchesSnow: Boolean = true,
    private val frozen: PixelGrid? = null,
) {
    constructor(
        grid: PixelGrid,
        light: ItemLight? = null,
        steam: SteamSource? = null,
        catchesSnow: Boolean = true,
        frozen: PixelGrid? = null,
    ) : this(listOf(grid), ticksPerFrame = null, light, steam, catchesSnow, frozen)

    private val mirrored: List<PixelGrid> by lazy { frames.map { it.mirrored() } }
    private val frozenMirrored: PixelGrid? by lazy { frozen?.mirrored() }

    fun gridAt(tick: Int, flipped: Boolean, snowy: Boolean): PixelGrid {
        val still = if (flipped) frozenMirrored else frozen
        val moving = if (flipped) mirrored else frames
        return when {
            snowy && still != null -> still
            ticksPerFrame == null -> moving.first()
            else -> moving[tick / ticksPerFrame % moving.size]
        }
    }
}

internal val PlaceableItem.look: ItemLook
    get() = when (this) {
        is Furniture -> FurnitureLooks.of(this)
        is YardItem -> YardItemLooks.of(this)
    }

internal fun PlacedItem.gridAt(tick: Int, snowy: Boolean = false): PixelGrid =
    item.look.gridAt(tick, flipped, snowy)

/** The pixels this item takes up. */
val PlacedItem.area: SceneArea
    get() {
        val grid = gridAt(tick = 0)
        return SceneArea(
            columns = column until column + grid.width,
            rows = row + 1 - grid.height..row,
        )
    }

internal fun PlacedItem.movement(): Movement? =
    item.look.ticksPerFrame?.let { Movement(area, ticks = it) }

/**
 * Paints [placed] in its place and the colours of [dye], with snow on top while it is [snowy] out
 * there.
 */
internal fun SceneCanvas.drawItem(
    placed: PlacedItem,
    tick: Int,
    snowy: Boolean = false,
    dye: Dye = Dye.None,
) {
    val grid = placed.gridAt(tick, snowy)
    val top = placed.row + 1 - grid.height
    draw(grid, placed.column, top, dye)
    if (snowy && placed.item.look.catchesSnow) {
        coverTops(grid, placed.column, top, Material.SNOW)
    }
}

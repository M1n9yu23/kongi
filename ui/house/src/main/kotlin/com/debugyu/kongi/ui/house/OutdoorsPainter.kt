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
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop

/**
 * Paints what lies beyond the yard as it is at [tick]: the sky in [light] with its sun or moon at
 * [sun], or no moon at all when [moonless], and [backdrop] in front of it, its near hills white when
 * [snowy].
 */
internal fun SceneCanvas.drawOutdoors(
    backdrop: YardBackdrop,
    light: SceneLight,
    sun: SunPlace,
    snowy: Boolean,
    tick: Int,
    moonless: Boolean = false,
) {
    drawSky(light, sun, moonless)
    drawExtended(backdropArt(backdrop))
    when (backdrop) {
        YardBackdrop.BambooGrove -> drawSprigs(tick)

        YardBackdrop.CherryRiver -> {
            drawRipples(OutdoorsTokens.River, tick)
            drawFloatingPetals(tick)
        }

        YardBackdrop.SummerSea -> {
            drawRipples(OutdoorsTokens.Sea, tick)
            drawGulls(tick)
        }

        YardBackdrop.SnowyVillage -> drawChimneySmoke(tick)

        YardBackdrop.MapleMountain -> Unit
    }
    if (snowy) replace(Material.HILL, Material.SNOW)
}

/** Returns what moves by itself in [backdrop], in a scene that shows [columns]. */
internal fun movementsOf(backdrop: YardBackdrop, columns: IntRange): List<Movement> =
    when (backdrop) {
        YardBackdrop.BambooGrove -> OutdoorsTokens.Groves

        YardBackdrop.CherryRiver -> listOf(OutdoorsTokens.River.movement(columns))

        YardBackdrop.SummerSea ->
            OutdoorsTokens.Gulls.map { (column, row) ->
                SummerSeaArt.Gull.first().movement(column, row, OutdoorsTokens.GULL_TICKS)
            } + OutdoorsTokens.Sea.movement(columns)

        YardBackdrop.SnowyVillage -> listOf(
            SnowyVillageArt.Smoke.first().movement(
                left = OutdoorsTokens.SMOKE_COLUMN,
                top = OutdoorsTokens.SMOKE_ROW,
                ticks = OutdoorsTokens.SMOKE_TICKS,
            ),
        )

        YardBackdrop.MapleMountain -> emptyList()
    }

/** Returns the movement of something drawn as large as this grid at column [left] and row [top]. */
internal fun PixelGrid.movement(left: Int, top: Int, ticks: Int) = Movement(
    columns = left until left + width,
    rows = top until top + height,
    ticks = ticks,
)

private fun backdropArt(backdrop: YardBackdrop): SceneArt = when (backdrop) {
    YardBackdrop.BambooGrove -> BambooGroveArt.Backdrop
    YardBackdrop.CherryRiver -> CherryRiverArt.Backdrop
    YardBackdrop.SummerSea -> SummerSeaArt.Backdrop
    YardBackdrop.MapleMountain -> MapleMountainArt.Backdrop
    YardBackdrop.SnowyVillage -> SnowyVillageArt.Backdrop
}

/**
 * Paints the leaves of the near bamboo, half of them pressed down by the wind once it has begun to
 * blow. Near the top they fade into the haze, so that the clock over them stays readable.
 */
private fun SceneCanvas.drawSprigs(tick: Int) {
    val step = tick / OutdoorsTokens.WIND_TICKS
    BambooGroveArt.Sprigs.forEach { sprig ->
        val isPressed = step > 0 &&
            (step + sprig.beat) % OutdoorsTokens.WIND_STEPS >= OutdoorsTokens.WIND_STEPS / 2
        val top = if (isPressed) sprig.row + 1 else sprig.row
        val grid = SprigGrids.of(sprig)
        for (y in 0 until grid.height) {
            // The top row of the backdrop is carried on upwards, and must stay as it is.
            if (top + y <= BambooGroveArt.Backdrop.top) continue
            for (x in 0 until grid.width) {
                val symbol = grid[x, y]
                if (symbol == PixelGrid.TRANSPARENT) continue
                val isFaded = isInHaze(sprig.column + x, top + y)
                set(sprig.column + x, top + y, if (isFaded) Material.FAR_HILL else symbol)
            }
        }
    }
}

private fun isInHaze(column: Int, row: Int): Boolean = row < OutdoorsTokens.HAZE_ENDS_ROW ||
    (row < OutdoorsTokens.HAZE_THINS_OUT_ROW && (column + row).mod(2) == 0)

private object SprigGrids {
    private val grids = SprigShape.entries.associateWith { shape ->
        when (shape) {
            SprigShape.Drooping -> BambooGroveArt.DroopingSprig
            SprigShape.Slanting -> BambooGroveArt.SlantingSprig
        }
    }
    private val mirrored = grids.mapValues { (_, grid) -> grid.mirrored() }

    fun of(sprig: Sprig): PixelGrid = (if (sprig.flipped) mirrored else grids).getValue(sprig.shape)
}

/**
 * Open water, its ripples drifting to the right. They repeat every [Yard.COLUMNS] columns, so one
 * that leaves the yard on the right comes back in on the left.
 */
private class Water(
    val art: SceneArt,
    val top: Int,
    val depth: Int,
    val ripples: Int,
    val rippleLength: Int,
    val columnsApart: Int,
) {
    fun movement(columns: IntRange) = Movement(
        columns = columns,
        rows = top until top + depth,
        ticks = OutdoorsTokens.DRIFT_TICKS,
    )
}

private fun SceneCanvas.drawRipples(water: Water, tick: Int) {
    val drift = tick / OutdoorsTokens.DRIFT_TICKS
    repeat(water.ripples) { index ->
        val row = water.top + index * OutdoorsTokens.RIPPLE_ROWS_APART % water.depth
        val start = index * water.columnsApart + drift
        for (x in 0 until water.rippleLength) {
            drawOnWater(water, start + x, row, Material.RIPPLE)
        }
    }
}

private fun SceneCanvas.drawFloatingPetals(tick: Int) {
    val drift = tick / OutdoorsTokens.DRIFT_TICKS
    val petal = CherryRiverArt.FloatingPetal
    repeat(OutdoorsTokens.PETALS) { index ->
        val start = OutdoorsTokens.FIRST_PETAL_COLUMN + index * OutdoorsTokens.PETAL_COLUMNS_APART
        val top = OutdoorsTokens.River.top + 1 +
            index * OutdoorsTokens.PETAL_ROWS_APART % OutdoorsTokens.PETAL_ROWS
        for (y in 0 until petal.height) {
            for (x in 0 until petal.width) {
                drawOnWater(OutdoorsTokens.River, start + drift + x, top + y, petal[x, y])
            }
        }
    }
}

/** Paints [symbol] at [start] and every [Yard.COLUMNS] columns from it, where [water] is open. */
private fun SceneCanvas.drawOnWater(water: Water, start: Int, row: Int, symbol: Char) {
    var column = columns.first + (start - columns.first).mod(Yard.COLUMNS)
    while (column <= columns.last) {
        if (water.art.extendedAt(column, row) == Material.WATER) set(column, row, symbol)
        column += Yard.COLUMNS
    }
}

private fun SceneCanvas.drawGulls(tick: Int) {
    val step = tick / OutdoorsTokens.GULL_TICKS
    OutdoorsTokens.Gulls.forEach { (column, row) ->
        // Odd and even columns keep the gulls from flapping together.
        val frame = (step + column) % SummerSeaArt.Gull.size
        draw(SummerSeaArt.Gull[frame], column, row)
    }
}

private fun SceneCanvas.drawChimneySmoke(tick: Int) {
    val frame = tick / OutdoorsTokens.SMOKE_TICKS % SnowyVillageArt.Smoke.size
    draw(
        SnowyVillageArt.Smoke[frame],
        OutdoorsTokens.SMOKE_COLUMN,
        OutdoorsTokens.SMOKE_ROW,
    )
}

private object OutdoorsTokens {
    const val WIND_TICKS = 5
    const val WIND_STEPS = 4

    /** The row above which the grove is all haze, and the one above which every other pixel is. */
    const val HAZE_ENDS_ROW = -72
    const val HAZE_THINS_OUT_ROW = -68

    /** The bamboo to the left and to the right of the hills. */
    val Groves: List<Movement> = BambooGroveArt.Sprigs
        .groupBy { it.column < Yard.COLUMNS / 2 }
        .values
        .map { sprigs ->
            Movement(
                columns = sprigs.minOf { it.column }..sprigs.maxOf {
                    it.column + SprigGrids.of(it).width - 1
                },
                rows = BambooGroveArt.Backdrop.top..0,
                ticks = WIND_TICKS,
            )
        }

    const val DRIFT_TICKS = 3
    const val RIPPLE_ROWS_APART = 7
    val River = Water(
        art = CherryRiverArt.Backdrop,
        top = -27,
        depth = 26,
        ripples = 26,
        rippleLength = 7,
        columnsApart = 23,
    )
    val Sea = Water(
        art = SummerSeaArt.Backdrop,
        top = -29,
        depth = 27,
        ripples = 34,
        rippleLength = 8,
        columnsApart = 27,
    )

    const val PETALS = 16
    const val FIRST_PETAL_COLUMN = 5
    const val PETAL_COLUMNS_APART = 31
    const val PETAL_ROWS_APART = 5
    const val PETAL_ROWS = 24

    const val GULL_TICKS = 6

    /** Column and row of each gull. */
    val Gulls = listOf(56 to -60, 112 to -56, 130 to -64)

    const val SMOKE_TICKS = 3
    const val SMOKE_COLUMN = 88
    const val SMOKE_ROW = -64
}

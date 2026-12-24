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

/**
 * Where the sun and the moon stand: the column of their middle, and how many rows higher than usual
 * the midday sun and the moon are. A sun near the horizon keeps its height.
 */
internal class SunPlace(val column: Int, val raised: Int)

/**
 * Paints the sky in three bands and what hangs in it in [light], with the sun or moon at [sun].
 * With [moonless] a clear night has only stars.
 */
internal fun SceneCanvas.drawSky(light: SceneLight, sun: SunPlace, moonless: Boolean = false) {
    paint(::skyBandAt)
    when (light) {
        SceneLight.Morning -> drawBody(SkyArt.LowSun, sun.column, SkyTokens.MORNING_SUN_ROW)

        SceneLight.Day -> {
            drawBody(
                SkyArt.DaySun,
                sun.column - SkyTokens.DAY_SUN_SHIFT,
                SkyTokens.DAY_SUN_ROW - sun.raised,
            )
            SkyTokens.Clouds.forEach { (shift, row) ->
                draw(SkyArt.Cloud, sun.column + shift, row)
            }
        }

        SceneLight.Dusk -> drawBody(SkyArt.LowSun, sun.column, SkyTokens.DUSK_SUN_ROW)

        SceneLight.Night -> if (moonless) {
            draw(SkyArt.Stars)
        } else {
            val row = SkyTokens.MOON_ROW - sun.raised
            drawStars(moonColumn = sun.column, moonRow = row)
            // A crescent: its box is narrower than the full disc, so it is placed by the disc.
            draw(SkyArt.Moon, sun.column - SkyTokens.MOON_RADIUS, row - SkyTokens.MOON_RADIUS)
        }

        SceneLight.Cloudy -> drawRepeating(SkyArt.CloudBank)

        SceneLight.Misty -> Unit
    }
}

/** Paints the stars except the ones by the moon, which would seem to shine through its dark side. */
private fun SceneCanvas.drawStars(moonColumn: Int, moonRow: Int) {
    val stars = SkyArt.Stars
    for (y in 0 until stars.grid.height) {
        for (x in 0 until stars.grid.width) {
            val columns = stars.left + x - moonColumn
            val rows = stars.top + y - moonRow
            val isClear = columns * columns + rows * rows >
                SkyTokens.MOON_CLEARANCE * SkyTokens.MOON_CLEARANCE
            if (isClear) set(stars.left + x, stars.top + y, stars.grid[x, y])
        }
    }
}

/** Paints [grid] with its middle at [column] and [row]. */
private fun SceneCanvas.drawBody(grid: PixelGrid, column: Int, row: Int) =
    draw(grid, column - grid.width / 2, row - grid.height / 2)

/**
 * The band of sky at [column] and [row]. Two bands meet in teeth one pixel high, four columns
 * apart, instead of blending into each other.
 */
private fun skyBandAt(column: Int, row: Int): Char {
    val phase = column.mod(SkyTokens.TOOTH_COLUMNS)
    val isToothUp = phase == SkyTokens.TOOTH_COLUMNS / 2
    val isToothDown = phase == 0
    fun reaches(start: Int) = when (row) {
        start - 1 -> isToothUp
        start -> !isToothDown
        else -> row > start
    }
    return when {
        row >= 0 -> PixelGrid.TRANSPARENT
        reaches(SkyTokens.BOTTOM_BAND_ROW) -> Material.SKY_BOTTOM
        reaches(SkyTokens.MIDDLE_BAND_ROW) -> Material.SKY_MIDDLE
        else -> Material.SKY_TOP
    }
}

private object SkyTokens {
    const val MIDDLE_BAND_ROW = -48
    const val BOTTOM_BAND_ROW = -22
    const val TOOTH_COLUMNS = 4

    const val MORNING_SUN_ROW = -48
    const val DAY_SUN_ROW = -54
    const val DAY_SUN_SHIFT = 8
    const val DUSK_SUN_ROW = -36
    const val MOON_ROW = -52
    const val MOON_RADIUS = 7

    /** Pixels around the middle of the moon that are kept free of stars. */
    const val MOON_CLEARANCE = 10

    /** Columns from the sun, and row, of each cloud. */
    val Clouds = listOf(-26 to -46, 6 to -36)
}

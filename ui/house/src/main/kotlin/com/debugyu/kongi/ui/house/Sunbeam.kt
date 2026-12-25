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

import com.debugyu.kongi.domain.house.model.HouseEffect

/** The sunlight that falls through the round window, slanting to the right, down to the floor. */
internal object Sunbeam {
    private const val WINDOW_COLUMN = 72
    private const val WINDOW_ROW = -42
    private const val WINDOW_RADIUS = 25
    private const val LEFT = 55
    private const val WIDTH = 35
    private const val SLANT = 0.55f
    private const val PIXEL_CENTER = 0.5f

    val rows: IntRange = -47..25

    /** Whether the beam shows in [conditions]: it takes dust in the air, and the sun. */
    fun isIn(conditions: SceneConditions): Boolean =
        HouseEffect.SunDust in conditions.effects && when (conditions.light) {
            SceneLight.Morning, SceneLight.Day, SceneLight.Dusk -> true
            SceneLight.Night, SceneLight.Cloudy, SceneLight.Misty -> false
        }

    /** Returns the columns the beam is wide on [row], before the window is taken out of it. */
    fun columnsAt(row: Int): IntRange {
        val left = LEFT + ((row - WINDOW_ROW) * SLANT).toInt()
        return left until left + WIDTH
    }

    /** Whether the light has come through the window by [column] and [row]. */
    fun isInside(column: Int, row: Int): Boolean {
        val x = column + PIXEL_CENTER - WINDOW_COLUMN
        val y = row + PIXEL_CENTER - WINDOW_ROW
        return x * x + y * y > WINDOW_RADIUS * WINDOW_RADIUS
    }
}

/** Brightens the wall and the floor where the beam falls. */
internal fun SceneCanvas.drawSunbeam() {
    for (row in maxOf(rows.first, Sunbeam.rows.first)..minOf(rows.last, Sunbeam.rows.last)) {
        for (column in Sunbeam.columnsAt(row)) {
            if (column !in columns || !Sunbeam.isInside(column, row)) continue
            inTheSun(this[column, row])?.let { set(column, row, it) }
        }
    }
}

/** Returns what a wall or a floor of [material] is painted with where the sun falls on it. */
private fun inTheSun(material: Char): Char? = when (material) {
    Material.WALL, Material.WALL_PATTERN -> Material.SUNLIT_WALL

    Material.SKY_PAPER, Material.FLOWER_PAPER, Material.PRESSED_LEAF, Material.OILED_PAPER ->
        Material.PAPER

    Material.PAPER_CLOUD, Material.PAPER_FLOWER, Material.MULBERRY_PAPER, Material.TILE ->
        Material.FOAM

    Material.FLOORBOARD, Material.OILED_PAPER_SEAM -> Material.SUNLIT_FLOOR

    Material.PANEL, Material.DARK_FLOORBOARD -> Material.PLANK

    Material.GREEN_TILE -> Material.SKY_BOTTOM

    else -> null
}

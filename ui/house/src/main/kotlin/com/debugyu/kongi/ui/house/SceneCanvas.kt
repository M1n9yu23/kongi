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
import kotlin.math.abs

/**
 * The picture being put together: one material per art pixel, painted back to front.
 *
 * Column 0 is the first column every screen shows, and row 0 the first row of the floor, so art
 * keeps its coordinates whatever the size of the screen; the sky and the backdrop are in negative
 * rows. Painting outside [columns] and [rows] is dropped, and empty pixels of the art leave what is
 * already there.
 */
internal class SceneCanvas(val columns: IntRange, val rows: IntRange) {

    val width: Int = columns.count()
    val height: Int = rows.count()
    val area: SceneArea = SceneArea(columns, rows)

    /**
     * A canvas whose light falls on this one too, wherever the two overlap. It can be swapped for
     * another without painting what it shines on again.
     */
    var lamp: SceneCanvas? = null

    private val symbols = CharArray(width * height) { PixelGrid.TRANSPARENT }
    private val lit = BooleanArray(width * height)
    private val outside = BooleanArray(width * height)

    operator fun get(column: Int, row: Int): Char = symbols[indexOf(column, row)]

    operator fun set(column: Int, row: Int, symbol: Char) {
        if (column in columns && row in rows && symbol != PixelGrid.TRANSPARENT) {
            val index = indexOf(column, row)
            symbols[index] = symbol
            outside[index] = false
        }
    }

    /** Whether the pixel is part of what is seen through a window. */
    fun isOutside(column: Int, row: Int): Boolean = outside[indexOf(column, row)]

    /** Paints every pixel for which [symbolAt] gives a material. */
    inline fun paint(symbolAt: (column: Int, row: Int) -> Char) {
        for (row in rows) {
            for (column in columns) set(column, row, symbolAt(column, row))
        }
    }

    /**
     * Paints [grid] in the colours of [dye], with its top left pixel at column [left] and row
     * [top].
     */
    fun draw(grid: PixelGrid, left: Int, top: Int, dye: Dye = Dye.None) {
        for (y in 0 until grid.height) {
            for (x in 0 until grid.width) set(left + x, top + y, dye[grid[x, y]])
        }
    }

    fun draw(art: SceneArt) = draw(art.grid, art.left, art.top)

    /** Paints [art] over and over sideways, across the whole width. */
    fun drawRepeating(art: SceneArt) = paint { column, row ->
        if (row in art.top until art.bottom) {
            art.grid[(column - art.left).mod(art.grid.width), row - art.top]
        } else {
            PixelGrid.TRANSPARENT
        }
    }

    /** Paints [art] over and over in both directions, across the whole canvas. */
    fun drawTiled(art: SceneArt) = paint { column, row ->
        art.grid[
            (column - art.left).mod(art.grid.width),
            (row - art.top).mod(art.grid.height),
        ]
    }

    /**
     * Paints [art] and carries its outermost columns and its top row on to the edges of the
     * canvas, so a scene wider or taller than the art has no gap.
     */
    fun drawExtended(art: SceneArt) = paint(art::extendedAt)

    /** Paints everything on [part], a smaller canvas of the same scene, over what is here. */
    fun draw(part: SceneCanvas) {
        for (row in part.rows) {
            for (column in part.columns) {
                val from = part.indexOf(column, row)
                val to = indexOf(column, row)
                symbols[to] = part.symbols[from]
                lit[to] = part.lit[from]
                outside[to] = part.outside[from]
            }
        }
    }

    /**
     * Paints [window] with [view] behind its [Material.GLASS], the top left pixels of both in the
     * same place. No [light] in the room reaches what is seen through the glass.
     */
    fun drawWindow(window: SceneArt, view: SceneCanvas) {
        for (y in 0 until window.grid.height) {
            for (x in 0 until window.grid.width) {
                val column = window.left + x
                val row = window.top + y
                val symbol = window.grid[x, y]
                if (symbol != Material.GLASS) {
                    set(column, row, symbol)
                } else if (column in columns && row in rows) {
                    set(column, row, view[view.columns.first + x, view.rows.first + y])
                    outside[indexOf(column, row)] = true
                }
            }
        }
    }

    /** Turns everything painted in [old] so far into [new]. */
    fun replace(old: Char, new: Char) {
        for (index in symbols.indices) if (symbols[index] == old) symbols[index] = new
    }

    /**
     * Lays [snow] on top of [grid], which was drawn at [left] and [top]: over the highest pixel of
     * each column and one row above it. Columns that end much higher or lower than a neighbour are
     * steep, and keep none.
     */
    fun coverTops(grid: PixelGrid, left: Int, top: Int, snow: Char) {
        val tops = List(grid.width) { x ->
            (0 until grid.height).firstOrNull { y -> grid[x, y] != PixelGrid.TRANSPARENT }
        }
        tops.forEachIndexed { x, y ->
            val before = tops.getOrNull(x - 1)
            val after = tops.getOrNull(x + 1)
            if (y == null || before == null || after == null) return@forEachIndexed
            if (abs(before - y) <= SnowTokens.STEEPEST && abs(after - y) <= SnowTokens.STEEPEST) {
                set(left + x, top + y, snow)
                set(left + x, top + y - 1, snow)
            }
        }
    }

    /**
     * Lights an ellipse around the corner of the pixels at [centerColumn] and [centerRow]: solid in
     * the middle, then ever sparser dots, since a soft edge would need colours in between.
     */
    fun light(centerColumn: Int, centerRow: Int, glow: Glow) {
        for (row in centerRow - glow.rows until centerRow + glow.rows) {
            for (column in centerColumn - glow.columns until centerColumn + glow.columns) {
                if (column !in columns || row !in rows) continue
                val x = (column + PIXEL_CENTER - centerColumn) / glow.columns
                val y = (row + PIXEL_CENTER - centerRow) / glow.rows
                val distance = x * x + y * y
                val isLit = GlowRing.entries.any { ring ->
                    distance <= ring.reach &&
                        ring.dots(column, row)
                }
                if (isLit) lit[indexOf(column, row)] = true
            }
        }
    }

    /** Lights every pixel in [columns] and [rows]. */
    fun lightAll(columns: IntRange, rows: IntRange) {
        for (row in rows) {
            for (column in columns) {
                if (column in this.columns && row in this.rows) lit[indexOf(column, row)] = true
            }
        }
    }

    /** Returns the picture row by row as ARGB colours. */
    fun toPixels(tables: SceneTables): IntArray =
        IntArray(symbols.size).also { copyPixels(area, tables, it) }

    /** Writes the ARGB colours of [area] to their places in [pixels], as [toPixels] orders them. */
    fun copyPixels(area: SceneArea, tables: SceneTables, pixels: IntArray) {
        for (row in area.rows) {
            for (column in area.columns) {
                pixels[indexOf(column, row)] = argbAt(column, row, this[column, row], tables)
            }
        }
    }

    /** Returns the ARGB colour [symbol] would have in the light that falls on a pixel. */
    fun argbAt(column: Int, row: Int, symbol: Char, tables: SceneTables): Int {
        val index = indexOf(column, row)
        val materials = when {
            outside[index] -> tables.behindGlass
            lit[index] || lamp?.isLit(column, row) == true -> tables.lamplit
            else -> tables.materials
        }
        return materials.argbOf(symbol)
    }

    private fun isLit(column: Int, row: Int): Boolean =
        column in columns && row in rows && lit[indexOf(column, row)]

    /** Returns the position of a pixel in [toPixels]. */
    fun indexOf(column: Int, row: Int): Int = (row - rows.first) * width + column - columns.first

    private companion object {
        const val PIXEL_CENTER = 0.5f
    }
}

/**
 * The colours of one picture: [lamplit] where a lamp shines, [behindGlass] for what is seen through
 * a window, and [materials] everywhere else.
 */
internal class SceneTables(
    val materials: SceneMaterials,
    val lamplit: SceneMaterials = materials,
    val behindGlass: SceneMaterials = materials,
) {
    companion object {
        /** Returns the colours of a yard in [light]. */
        fun outdoors(light: SceneLight) = inLight(light, SceneMaterials.of(light))

        /** Returns the colours of a room, and of what is outside its window, in [light]. */
        fun indoors(light: SceneLight) = inLight(light, SceneMaterials.indoors(light))

        private fun inLight(light: SceneLight, materials: SceneMaterials) = SceneTables(
            materials = materials,
            lamplit = if (light == SceneLight.Night) SceneMaterials.Lamplit else materials,
            behindGlass = SceneMaterials.of(light),
        )
    }
}

/** How far a light reaches, in art pixels to each side. */
internal class Glow(val columns: Int, val rows: Int)

/**
 * The rings of a [Glow] by squared distance from its middle, where 1 is the edge, and which pixels
 * in them are lit.
 */
private enum class GlowRing(val reach: Float, val dots: (column: Int, row: Int) -> Boolean) {
    Core(reach = 0.16f, dots = { _, _ -> true }),
    Half(reach = 0.42f, dots = { column, row -> (column + row).mod(2) == 0 }),
    Quarter(reach = 0.75f, dots = { column, row -> column.mod(2) == 0 && row.mod(2) == 0 }),
    Sparse(reach = 1f, dots = { column, row -> column.mod(4) == 0 && row.mod(4) == 0 }),
}

private object SnowTokens {
    /** The most rows two neighbouring columns may differ by for snow to stay on them. */
    const val STEEPEST = 2
}

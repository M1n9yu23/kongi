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

package com.debugyu.kongi.core.pixelart

/**
 * A rectangle of art pixels, each named by one symbol character that a [PixelPalette] turns into
 * a color. The symbol [TRANSPARENT] leaves its pixel empty.
 *
 * Sprites are kept as text so that changing one pixel is a one-character diff a reviewer can
 * read, and so that their colors come from the palette at run time instead of being baked into
 * image files.
 */
class PixelGrid private constructor(
    /** Number of art pixels in each row. */
    val width: Int,
    /** Number of rows. */
    val height: Int,
    private val symbols: CharArray,
) {

    /** Returns the symbol at column [x] and row [y], counted from the top left. */
    operator fun get(x: Int, y: Int): Char {
        require(x in 0 until width && y in 0 until height) {
            "($x, $y) is outside the ${width}x$height grid"
        }
        return symbols[y * width + x]
    }

    /**
     * Returns a copy of this grid with [top] drawn over it, [top]'s top left pixel at column [x]
     * and row [y].
     *
     * Empty pixels of [top] let this grid show through, and the parts of [top] that fall outside
     * this grid are dropped, so a layer can be moved partly out of the frame. This grid is left
     * unchanged.
     */
    fun overlay(top: PixelGrid, x: Int = 0, y: Int = 0): PixelGrid {
        val result = symbols.copyOf()
        for (topY in 0 until top.height) {
            val targetY = y + topY
            if (targetY !in 0 until height) continue
            for (topX in 0 until top.width) {
                val targetX = x + topX
                val symbol = top.symbols[topY * top.width + topX]
                if (targetX in 0 until width && symbol != TRANSPARENT) {
                    result[targetY * width + targetX] = symbol
                }
            }
        }
        return PixelGrid(width, height, result)
    }

    /** Returns a copy of this grid flipped left to right. */
    fun mirrored(): PixelGrid {
        val result = CharArray(symbols.size) { index ->
            val rowStart = index - index % width
            symbols[rowStart + width - 1 - index % width]
        }
        return PixelGrid(width, height, result)
    }

    companion object {
        /** The symbol of an empty pixel. Never mapped to a color by a [PixelPalette]. */
        const val TRANSPARENT: Char = '.'

        /**
         * Returns a [width] by [height] grid of empty pixels, a canvas to [overlay] layers on.
         *
         * Throws [IllegalArgumentException] when either side is not positive.
         */
        fun blank(width: Int, height: Int): PixelGrid {
            require(width > 0 && height > 0) { "A grid cannot be ${width}x$height" }
            return PixelGrid(width, height, CharArray(width * height) { TRANSPARENT })
        }

        /**
         * Parses [text] written one row per line, as in an indented raw string literal.
         *
         * The common indentation and a blank first and last line are removed. Throws
         * [IllegalArgumentException] when no row is left, when rows differ in length, or when a
         * row contains whitespace: an editor that trims trailing spaces would otherwise change a
         * sprite without anyone noticing, which is why empty pixels are [TRANSPARENT] and not
         * spaces.
         */
        fun parse(text: String): PixelGrid {
            val rows = text.trimIndent().lines()
            require(rows.isNotEmpty() && rows.first().isNotEmpty()) { "The grid has no rows" }
            val width = rows.first().length
            rows.forEachIndexed { y, row ->
                require(row.length == width) {
                    "Row $y is ${row.length} pixels wide, but row 0 is $width"
                }
                val space = row.indexOfFirst { it.isWhitespace() }
                require(space < 0) { "Row $y has whitespace at column $space" }
            }
            return PixelGrid(
                width = width,
                height = rows.size,
                symbols = rows.joinToString(separator = "").toCharArray(),
            )
        }
    }
}

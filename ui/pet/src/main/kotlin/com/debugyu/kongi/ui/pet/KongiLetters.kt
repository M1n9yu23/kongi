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

package com.debugyu.kongi.ui.pet

import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette

/**
 * How the letters Kongi snores and the notes it hears are set off from what is behind them. They
 * are the only things Kongi is drawn with that have no outline of their own.
 */
internal enum class KongiLetters(val palette: PixelPalette) {
    /** Dark blue, for a pale wall or a light screen. */
    Dark(KongiActArt.palette),

    /** Light blue, for a room at night or a dark screen. */
    Light(KongiActArt.paletteOnDark),

    /**
     * Light blue in an ink outline, for the yard: what is behind Kongi there ranges from snow to
     * dark pines, and no single colour shows on all of it.
     */
    Outlined(KongiActArt.paletteOnDark) {
        override fun prepare(frame: PixelGrid): PixelGrid = frame.withOutlinedLetters()
    }, ;

    /** Returns [frame] with its letters and notes as these are drawn. */
    open fun prepare(frame: PixelGrid): PixelGrid = frame
}

/** Inks the empty pixels beside a letter or a note, but not those that only touch at a corner. */
private fun PixelGrid.withOutlinedLetters(): PixelGrid {
    fun isLetter(x: Int, y: Int) = x in 0 until width && y in 0 until height && this[x, y] == LETTER

    val rows = List(height) { y ->
        List(width) { x ->
            val isBesideLetter = isLetter(x - 1, y) || isLetter(x + 1, y) ||
                isLetter(x, y - 1) || isLetter(x, y + 1)
            if (this[x, y] == PixelGrid.TRANSPARENT && isBesideLetter) INK else this[x, y]
        }.joinToString(separator = "")
    }
    return PixelGrid.parse(rows.joinToString(separator = "\n"))
}

private const val LETTER = 'W'
private const val INK = 'o'

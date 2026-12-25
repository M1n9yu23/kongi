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

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Galmuri11, the bitmap-style font of the app on the phone and the watch, drawn on a 12 x 12
 * pixel em. Characters it lacks, such as most Hanja, fall back to the system font.
 *
 * It has a regular and a bold face only, so any weight from [FontWeight.Medium] up is drawn bold.
 */
object PixelFont {

    /** Font pixels per em (1200 units per em, 100 units per pixel). */
    const val GRID_PX: Int = 12

    val family: FontFamily = FontFamily(
        Font(R.font.galmuri11_regular, FontWeight.Normal),
        Font(R.font.galmuri11_bold, FontWeight.Bold),
    )

    /**
     * 18 font pixels for a 14 pixel tall glyph box (12 ascent, 2 descent), centred, so the 2
     * spare pixels on each side stay whole and the baseline lands on a device pixel.
     */
    private val LineHeight = 1.5.em

    private val CentredLineHeight = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    )

    /**
     * Wraps lines between words. By default Android breaks Korean between any two syllables, so
     * a word such as 없어요 can end up split across two lines; phrase breaking keeps each space
     * separated word whole on Android 13 and later, and older versions keep the default.
     */
    private val WordLineBreak = LineBreak.Simple.copy(wordBreak = LineBreak.WordBreak.Phrase)

    /**
     * A style in this font at [size], before snapping: pass it through [snappedToFontGrid] with
     * the screen's density before drawing. Weights from [FontWeight.Medium] up become bold.
     */
    fun style(size: TextUnit, weight: FontWeight = FontWeight.Normal): TextStyle = TextStyle(
        fontFamily = family,
        fontWeight = if (weight >= FontWeight.Medium) FontWeight.Bold else FontWeight.Normal,
        fontSize = size,
        lineHeight = LineHeight,
        lineHeightStyle = CentredLineHeight,
        lineBreak = WordLineBreak,
    )
}

/**
 * Returns this style of [PixelFont] without the spare rows above its first line and below its last,
 * for text whose distance to what is around it matters to the pixel. Lines in between stay as far
 * apart as they are.
 */
fun TextStyle.withoutSpareRows(): TextStyle = copy(
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)

/**
 * Returns this style with its font size moved to a whole multiple of [PixelFont.GRID_PX] device
 * pixels on a screen of [density], and never below one multiple.
 *
 * A pixel font is sharp only when each of its pixels covers a whole number of device pixels.
 * 16 sp is 42 px on a 2.625x screen, which would smear every glyph edge, so it becomes 48 px
 * there. At the default font size the nearest multiple is taken, which keeps the type scale as
 * designed. Once the user's font size setting ([Density.fontScale]) is above the default, the
 * size rounds up instead: rounding to the nearest could land on the default size again, so that
 * 16 sp on a watch set to its largest text would stay at 36 px, and the setting would do nothing.
 * Rounding up keeps text at least as large as the setting asks for. A line height in em follows
 * the new size.
 */
fun TextStyle.snappedToFontGrid(density: Density): TextStyle = with(density) {
    val exact = fontSize.toPx() / PixelFont.GRID_PX
    val enlarged = fontScale > 1f
    val cells = if (enlarged) ceil(exact - CELL_ROUNDING_SLACK).toInt() else exact.roundToInt()
    copy(fontSize = (max(1, cells) * PixelFont.GRID_PX).toFloat().toSp())
}

/**
 * How far past a whole number of cells a size may be and still count as on it, so that a size
 * already on the grid, such as 16 sp at 3x and font scale 1.5, does not round up a whole cell
 * for a float error.
 */
private const val CELL_ROUNDING_SLACK = 0.001f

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

package com.debugyu.kongi.core.designsystemwear.tile

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.toBitmap

/**
 * The app's progress bar as a bitmap for a tile, [widthUnits] UI pixels wide and six tall,
 * [unitPx] device pixels per UI pixel: a framed bar with a stepped corner that fills from the
 * left in sky blue, drawn the way `WearProgressBar` draws it in the app.
 *
 * [progress] runs from 0 to 1, with the same rounding as the app's bar: something done never
 * shows empty and something left never shows full. Values outside are clamped, and NaN counts
 * as 0. Show the bitmap at its own size in device pixels, and describe the progress in text
 * next to it: a picture has no progress semantics. Throws [IllegalArgumentException] when
 * [widthUnits] is less than 3, which leaves no room inside the frame, or [unitPx] is not positive.
 */
fun wearTileProgressBar(progress: Float, widthUnits: Int, unitPx: Int): Bitmap {
    require(widthUnits >= ProgressBarTokens.MIN_WIDTH_UNITS) {
        "A bar is at least ${ProgressBarTokens.MIN_WIDTH_UNITS} units wide, not $widthUnits"
    }
    return progressBarGrid(progress, widthUnits).toBitmap(ProgressBarTokens.Palette, unitPx)
}

/**
 * The bar as a grid: a border around with an empty pixel at each corner, the filled part from
 * the left and the track for the rest.
 */
internal fun progressBarGrid(progress: Float, widthUnits: Int): PixelGrid {
    val insideUnits = widthUnits - 2
    val filled = PixelScale.fillPx(progress, widthPx = insideUnits, unitPx = 1)
    val corner = PixelGrid.TRANSPARENT
    val edge = corner + ProgressBarTokens.BORDER.toString().repeat(insideUnits) + corner
    val middle = ProgressBarTokens.BORDER +
        ProgressBarTokens.FILL.toString().repeat(filled) +
        ProgressBarTokens.TRACK.toString().repeat(insideUnits - filled) +
        ProgressBarTokens.BORDER
    val rows = listOf(edge) + List(ProgressBarTokens.HEIGHT_UNITS - 2) { middle } + edge
    return PixelGrid.parse(rows.joinToString(separator = "\n"))
}

private object ProgressBarTokens {
    /** Six UI pixels tall, frame included, as `WearProgressBar`. */
    const val HEIGHT_UNITS = 6

    /** The frame on both sides and at least one pixel inside. */
    const val MIN_WIDTH_UNITS = 3

    const val BORDER = 'o'
    const val FILL = 'f'
    const val TRACK = 't'

    val Palette = PixelPalette(
        mapOf(
            BORDER to Color(WearTileColors.progressBorder),
            FILL to Color(WearTileColors.progressFill),
            TRACK to Color(WearTileColors.progressTrack),
        ),
    )
}

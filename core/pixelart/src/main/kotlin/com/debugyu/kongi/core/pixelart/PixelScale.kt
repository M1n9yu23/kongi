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

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Whole-number scale arithmetic that keeps pixel art sharp.
 *
 * Every art pixel has to cover the same whole number of device pixels. At 5.25 device pixels per
 * art pixel, some art pixels get 5 and some 6, and the art looks uneven or smeared, so sizes in
 * dp are always rounded down to whole device pixels first.
 */
object PixelScale {

    /**
     * Returns how many device pixels one art pixel covers when it should be [size] wide: [size]
     * in device pixels rounded down, and never less than 1. A 2 dp art pixel on a 2.625x screen
     * is 5 px, not 5.25.
     */
    fun unitPx(size: Dp, density: Density): Int {
        val px = size.value * density.density
        return max(1, floor(px + ROUNDING_SLACK).toInt())
    }

    /**
     * Returns the largest whole scale, at most [preferred], at which art of [artWidth] x
     * [artHeight] art pixels fits in [maxWidth] x [maxHeight] device pixels, or 1 when not even
     * that fits. The scale steps down whole numbers at a time, never to a fraction.
     */
    fun fit(artWidth: Int, artHeight: Int, preferred: Int, maxWidth: Int, maxHeight: Int): Int {
        require(artWidth > 0 && artHeight > 0) { "The art must be at least 1x1" }
        val fitting = min(maxWidth / artWidth, maxHeight / artHeight)
        return min(preferred, fitting).coerceAtLeast(1)
    }

    /**
     * Rounds [px] to the nearest multiple of [unitPx], so that something moving across the
     * screen advances one whole art pixel at a time instead of gliding between them.
     */
    fun snap(px: Float, unitPx: Int): Int {
        require(unitPx > 0) { "A unit is at least 1 px" }
        return (px / unitPx).roundToInt() * unitPx
    }

    /**
     * Returns how many of [widthPx] device pixels a bar fills for [progress], from 0 to 1: a
     * whole number of [unitPx] cells, or all of [widthPx] when done. Anything started fills at
     * least one cell and anything unfinished leaves at least one empty, so the bar never rounds a
     * real state away. Values outside 0 to 1 are clamped, and NaN counts as 0.
     */
    fun fillPx(progress: Float, widthPx: Int, unitPx: Int): Int {
        require(unitPx > 0) { "A unit is at least 1 px" }
        val cells = widthPx / unitPx
        return when {
            progress.isNaN() || progress <= 0f || cells == 0 -> 0
            progress >= 1f -> widthPx
            cells == 1 -> if (progress >= HALF) widthPx else 0
            else -> (progress * cells).roundToInt().coerceIn(1, cells - 1) * unitPx
        }
    }

    private const val HALF = 0.5f

    /** Absorbs float error such as 2 x 3.0 coming out as 5.9999995 instead of 6. */
    private const val ROUNDING_SLACK = 0.001f
}

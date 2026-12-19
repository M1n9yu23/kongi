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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * The colors a [PixelGrid]'s symbols stand for.
 *
 * Throws [IllegalArgumentException] when [colors] maps [PixelGrid.TRANSPARENT], which always
 * leaves its pixel empty.
 */
@Immutable
class PixelPalette(colors: Map<Char, Color>) {

    init {
        require(PixelGrid.TRANSPARENT !in colors) {
            "'${PixelGrid.TRANSPARENT}' is reserved for empty pixels"
        }
    }

    private val argb: Map<Char, Int> = colors.mapValues { (_, color) -> color.toArgb() }

    /** Returns the ARGB color of [symbol], 0 for an empty pixel, or null when it is not mapped. */
    internal fun argbOf(symbol: Char): Int? = if (symbol == PixelGrid.TRANSPARENT) {
        TRANSPARENT_ARGB
    } else {
        argb[symbol]
    }

    private companion object {
        const val TRANSPARENT_ARGB = 0
    }
}

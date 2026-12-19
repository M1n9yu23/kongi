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

import android.graphics.Bitmap

/**
 * Draws this grid in [palette]'s colours as a bitmap of [scale] by [scale] device pixels per art
 * pixel, for places that take a picture instead of a composable, such as a watch tile.
 *
 * The bitmap is sharp only when shown at its own size in device pixels: whatever shows it must
 * not scale it again, or the art pixels blur or come out uneven. Throws
 * [IllegalArgumentException] when [scale] is not positive or a symbol is missing from [palette].
 */
fun PixelGrid.toBitmap(palette: PixelPalette, scale: Int): Bitmap {
    val layout = SpriteLayout(frameWidth = width, frameHeight = height, frameCount = 1)
    val art = rasterize(listOf(this), palette, layout)
    val pixels = enlarge(art, width = width, height = height, scale = scale)
    return Bitmap.createBitmap(pixels, width * scale, height * scale, Bitmap.Config.ARGB_8888)
}

/**
 * Returns [pixels], a [width] by [height] image row by row, with every pixel repeated into a
 * [scale] by [scale] square: nearest-neighbour enlargement, which adds no colour of its own.
 */
internal fun enlarge(pixels: IntArray, width: Int, height: Int, scale: Int): IntArray {
    require(scale > 0) { "A scale is at least 1, not $scale" }
    require(pixels.size == width * height) {
        "A ${width}x$height image has ${width * height} pixels, not ${pixels.size}"
    }
    val scaledWidth = width * scale
    return IntArray(scaledWidth * height * scale) { index ->
        val x = index % scaledWidth / scale
        val y = index / scaledWidth / scale
        pixels[y * width + x]
    }
}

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
 * Returns the pixels of a sheet holding [frames] in [palette]'s colors, as ARGB ints row by row,
 * placed by [layout]. Cells past the last frame stay transparent.
 *
 * Throws [IllegalArgumentException] when the frames differ in size from [layout]'s frame or when
 * a symbol is missing from [palette]; the message names the frame and the pixel.
 */
internal fun rasterize(
    frames: List<PixelGrid>,
    palette: PixelPalette,
    layout: SpriteLayout,
): IntArray {
    require(frames.size == layout.frameCount) {
        "The layout has ${layout.frameCount} frames, but ${frames.size} were given"
    }
    val pixels = IntArray(layout.sheetWidth * layout.sheetHeight)
    frames.forEachIndexed { index, frame ->
        require(frame.width == layout.frameWidth && frame.height == layout.frameHeight) {
            "Frame $index is ${frame.width}x${frame.height}, " +
                "but frames are ${layout.frameWidth}x${layout.frameHeight}"
        }
        val origin = layout.offsetOf(index)
        for (y in 0 until frame.height) {
            for (x in 0 until frame.width) {
                val symbol = frame[x, y]
                val argb = requireNotNull(palette.argbOf(symbol)) {
                    "Frame $index has '$symbol' at ($x, $y), which the palette does not map"
                }
                pixels[(origin.y + y) * layout.sheetWidth + origin.x + x] = argb
            }
        }
    }
    return pixels
}

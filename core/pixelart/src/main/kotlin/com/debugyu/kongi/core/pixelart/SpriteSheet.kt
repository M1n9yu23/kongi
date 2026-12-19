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
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset

/**
 * Same-sized frames of pixel art drawn once into a single bitmap, ready for [PixelSprite].
 *
 * The bitmap is never written after it is built, so a sheet can be shared between screens and
 * kept for the life of the process.
 */
@Immutable
class SpriteSheet private constructor(
    internal val image: ImageBitmap,
    private val layout: SpriteLayout,
) {
    /** Width of one frame in art pixels. */
    val frameWidth: Int get() = layout.frameWidth

    /** Height of one frame in art pixels. */
    val frameHeight: Int get() = layout.frameHeight

    /** Number of frames; valid frame indices are `0 until frameCount`. */
    val frameCount: Int get() = layout.frameCount

    internal fun frameOffset(index: Int): IntOffset = layout.offsetOf(index)

    companion object {
        /**
         * Draws [frames], in order, in [palette]'s colors.
         *
         * Runs on the calling thread and takes well under a millisecond for a 32x32 frame; build
         * a sheet once and keep it rather than in every composition. Throws
         * [IllegalArgumentException] when [frames] is empty, when the frames differ in size, or
         * when a symbol is missing from [palette].
         */
        fun of(frames: List<PixelGrid>, palette: PixelPalette): SpriteSheet {
            require(frames.isNotEmpty()) { "A sheet needs at least one frame" }
            val first = frames.first()
            val layout = SpriteLayout(first.width, first.height, frames.size)
            val pixels = rasterize(frames, palette, layout)
            val bitmap = Bitmap.createBitmap(
                pixels,
                layout.sheetWidth,
                layout.sheetHeight,
                Bitmap.Config.ARGB_8888,
            )
            return SpriteSheet(bitmap.asImageBitmap(), layout)
        }
    }
}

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

import androidx.compose.ui.unit.IntOffset
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Where each frame sits in a sprite sheet image.
 *
 * Frames are laid out in a near-square grid rather than one long row: the GPU uploads a bitmap
 * as one texture, and many devices refuse a texture wider than 4096 px, which a row of 130
 * 32-pixel frames would already exceed.
 */
internal class SpriteLayout(val frameWidth: Int, val frameHeight: Int, val frameCount: Int) {

    init {
        require(frameWidth > 0 && frameHeight > 0) { "A frame must be at least 1x1" }
        require(frameCount > 0) { "A sheet needs at least one frame" }
    }

    val columns: Int = ceil(sqrt(frameCount.toDouble())).toInt()

    val rows: Int = (frameCount + columns - 1) / columns

    val sheetWidth: Int get() = columns * frameWidth

    val sheetHeight: Int get() = rows * frameHeight

    /** Returns the top left corner of frame [index] in the sheet. */
    fun offsetOf(index: Int): IntOffset {
        require(index in 0 until frameCount) {
            "Frame $index is outside a sheet of $frameCount frames"
        }
        return IntOffset(x = (index % columns) * frameWidth, y = (index / columns) * frameHeight)
    }
}

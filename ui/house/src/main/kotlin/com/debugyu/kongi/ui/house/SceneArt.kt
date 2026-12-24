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

package com.debugyu.kongi.ui.house

import com.debugyu.kongi.core.pixelart.PixelGrid

/**
 * A piece of pixel art with its own place in the scene, its top left pixel at column [left] and
 * row [top] of the [SceneCanvas].
 */
internal class SceneArt(val left: Int, val top: Int, art: String) {
    val grid: PixelGrid = PixelGrid.parse(art)

    /** The row below the last one. */
    val bottom: Int get() = top + grid.height

    /**
     * Returns what is at [column] and [row] when the outermost columns and the top row are carried
     * on without end, so that a scene wider or taller than the art has no gap.
     */
    fun extendedAt(column: Int, row: Int): Char = if (row < bottom) {
        grid[(column - left).coerceIn(0, grid.width - 1), (row - top).coerceAtLeast(0)]
    } else {
        PixelGrid.TRANSPARENT
    }
}

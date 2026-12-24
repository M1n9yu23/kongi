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
 * The light a thing gives, its middle [column] columns from the thing's left edge and [height] rows
 * above its lowest row.
 */
internal class ItemLight(val column: Int, val height: Int, val glow: Glow)

/**
 * Lights what surrounds [grid], drawn with its left edge at column [left] and its lowest row at
 * [bottom]. [flipped] tells that the grid is mirrored, which moves the light to the other side.
 */
internal fun SceneCanvas.light(
    light: ItemLight,
    grid: PixelGrid,
    left: Int,
    bottom: Int,
    flipped: Boolean,
) {
    val column = if (flipped) grid.width - light.column else light.column
    light(left + column, bottom - light.height, light.glow)
}

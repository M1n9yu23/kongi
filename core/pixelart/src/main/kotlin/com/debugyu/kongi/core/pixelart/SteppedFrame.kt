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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation

/**
 * Paths for a box with stepped corners and a pixel art border: a line one unit thick that follows
 * the corner stairs without doubling up on the diagonal.
 *
 * Every corner is whole multiples of `unitPx` from [topLeft][Offset], so when that offset and the
 * size are whole pixels, nothing is drawn across half a pixel and the edges stay sharp. Callers
 * build the paths once per size, for example in `drawWithCache`, rather than on every frame.
 */
object SteppedFrame {

    /** Returns the whole box: [size] at [topLeft] with corners of [steps] stairs of [unitPx]. */
    fun fill(size: Size, steps: Int, unitPx: Int, topLeft: Offset = Offset.Zero): Path =
        steppedCornerOutline(size, steps, unitPx).map { it + topLeft }.toClosedPath()

    /**
     * Returns the box without its border, the area a face colour is painted in. It is one unit
     * smaller on every side, with one stair fewer per corner, which is what keeps the border one
     * unit thin along the stairs. Empty when the box is no more than two units across.
     */
    fun inside(size: Size, steps: Int, unitPx: Int, topLeft: Offset = Offset.Zero): Path {
        val box = insideBox(size, steps, unitPx) ?: return Path()
        return fill(box.size, box.steps, unitPx, topLeft + box.topLeft)
    }

    /** Returns the border alone: [fill] without [inside]. */
    fun border(size: Size, steps: Int, unitPx: Int, topLeft: Offset = Offset.Zero): Path =
        Path.combine(
            operation = PathOperation.Difference,
            path1 = fill(size, steps, unitPx, topLeft),
            path2 = inside(size, steps, unitPx, topLeft),
        )
}

/** The part of a stepped box inside its border, relative to the box's top left corner. */
internal data class InsideBox(val topLeft: Offset, val size: Size, val steps: Int)

/** Returns the area inside the border of a [size] box, or null when the border fills it. */
internal fun insideBox(size: Size, steps: Int, unitPx: Int): InsideBox? {
    val u = unitPx.toFloat()
    val inner = Size(size.width - 2 * u, size.height - 2 * u)
    if (inner.width <= 0f || inner.height <= 0f) return null
    return InsideBox(topLeft = Offset(u, u), size = inner, steps = (steps - 1).coerceAtLeast(0))
}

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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.util.fastForEach

/**
 * The rectangles that make up a box with stepped corners and a pixel art border: a line one unit
 * thick that follows the corner stairs without doubling up on the diagonal. Paint them with
 * [drawRects].
 *
 * They never overlap, and every corner is whole multiples of `unitPx` from [topLeft][Offset], so
 * when that offset and the size are whole pixels, nothing is drawn across half a pixel and the
 * edges stay sharp. Callers build them once per size, for example in `drawWithCache`, rather than
 * on every frame.
 *
 * Rectangles rather than a path: paths with stairs in them cost the renderer enough that a screen
 * full of frames drops display frames while it moves.
 */
object SteppedFrame {

    /** Returns the whole box: [size] at [topLeft] with corners of [steps] stairs of [unitPx]. */
    fun fill(size: Size, steps: Int, unitPx: Int, topLeft: Offset = Offset.Zero): List<Rect> {
        if (size.width <= 0f || size.height <= 0f) return emptyList()
        val u = unitPx.toFloat()
        val fitting = fittingSteps(size, steps, unitPx)
        val stairs = List(fitting) { row ->
            Rect(
                left = (fitting - row) * u,
                top = row * u,
                right = size.width - (fitting - row) * u,
                bottom = (row + 1) * u,
            )
        }
        val body = Rect(0f, fitting * u, size.width, size.height - fitting * u)
        val mirrored = stairs.asReversed().map {
            it.copy(top = size.height - it.bottom, bottom = size.height - it.top)
        }
        return (stairs + body + mirrored)
            .filter { it.width > 0f && it.height > 0f }
            .map { it.translate(topLeft) }
    }

    /**
     * Returns the box without its border, the area a face colour is painted in. It is one unit
     * smaller on every side, with one stair fewer per corner, which is what keeps the border one
     * unit thin along the stairs. Empty when the box is no more than two units across.
     */
    fun inside(size: Size, steps: Int, unitPx: Int, topLeft: Offset = Offset.Zero): List<Rect> {
        val box = insideBox(size, steps, unitPx) ?: return emptyList()
        return fill(box.size, box.steps, unitPx, topLeft + box.topLeft)
    }

    /** Returns the border alone: [fill] without [inside]. */
    fun border(size: Size, steps: Int, unitPx: Int, topLeft: Offset = Offset.Zero): List<Rect> {
        val inside = inside(size, steps, unitPx, topLeft)
        return fill(size, steps, unitPx, topLeft).flatMap { row -> row.minusRows(inside) }
    }
}

/** Fills [rects] with [color]. */
fun DrawScope.drawRects(rects: List<Rect>, color: Color) {
    rects.fastForEach { drawRect(color = color, topLeft = it.topLeft, size = it.size) }
}

/**
 * Returns what is left of this rectangle without [holes], which are rows from top to bottom, each
 * within this rectangle's left and right edges wherever the two overlap.
 */
private fun Rect.minusRows(holes: List<Rect>): List<Rect> = buildList {
    var y = top
    for (hole in holes) {
        val from = maxOf(hole.top, top)
        val to = minOf(hole.bottom, bottom)
        if (from >= to) continue
        if (from > y) add(copy(top = y, bottom = from))
        if (hole.left > left) add(Rect(left, from, hole.left, to))
        if (hole.right < right) add(Rect(hole.right, from, right, to))
        y = to
    }
    if (y < bottom) add(copy(top = y))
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

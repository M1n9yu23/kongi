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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * A rectangle whose corners are cut into a staircase of [steps] whole pixels, the pixel art way
 * of rounding a corner.
 *
 * One stair is [unit] wide and tall, rounded down to whole device pixels as [PixelScale.unitPx]
 * does, so the edges stay on the pixel grid and are drawn without blur. A shape too small for
 * its stairs gets as many as fit; with none left it is a plain rectangle. The shape is
 * symmetric, so the layout direction does not change it.
 *
 * Throws [IllegalArgumentException] when [steps] is negative.
 */
@Immutable
class SteppedCornerShape(val steps: Int, val unit: Dp) : Shape {

    init {
        require(steps >= 0) { "A corner has zero or more steps, not $steps" }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val points = steppedCornerOutline(size, steps, PixelScale.unitPx(unit, density))
        if (points.size == RECTANGLE_POINTS) return Outline.Rectangle(size.toRect())
        return Outline.Generic(points.toClosedPath())
    }

    override fun equals(other: Any?): Boolean =
        other is SteppedCornerShape && other.steps == steps && other.unit == unit

    override fun hashCode(): Int = 31 * steps + unit.hashCode()

    override fun toString(): String = "SteppedCornerShape(steps=$steps, unit=$unit)"
}

/**
 * Returns the corners of the stepped outline of a [size] box, clockwise from the top of the left
 * edge. Each of the four corners is [steps] stairs of [unitPx] pixels, fewer when the box is
 * too small to hold them, and a box with no room for any stair is its four corners.
 */
internal fun steppedCornerOutline(size: Size, steps: Int, unitPx: Int): List<Offset> {
    val u = unitPx.toFloat()
    val fitting = fittingSteps(size, steps, unitPx)
    val w = size.width
    val h = size.height
    if (fitting <= 0) return listOf(Offset(0f, 0f), Offset(w, 0f), Offset(w, h), Offset(0f, h))

    // The top-left staircase, from the left edge up to the top edge: one step right, one step up.
    val topLeft = buildList {
        add(Offset(0f, fitting * u))
        for (k in 1..fitting) {
            add(Offset(k * u, (fitting - k + 1) * u))
            add(Offset(k * u, (fitting - k) * u))
        }
    }
    // The other corners are mirror images, walked in the order that keeps the outline clockwise.
    return topLeft +
        topLeft.asReversed().map { Offset(w - it.x, it.y) } +
        topLeft.map { Offset(w - it.x, h - it.y) } +
        topLeft.asReversed().map { Offset(it.x, h - it.y) }
}

/** Returns how many of [steps] stairs of [unitPx] fit on every corner of a [size] box. */
internal fun fittingSteps(size: Size, steps: Int, unitPx: Int): Int =
    minOf(steps, (minOf(size.width, size.height) / (2f * unitPx)).toInt())

private fun List<Offset>.toClosedPath(): Path = Path().apply {
    moveTo(first().x, first().y)
    for (point in drop(1)) lineTo(point.x, point.y)
    close()
}

private const val RECTANGLE_POINTS = 4

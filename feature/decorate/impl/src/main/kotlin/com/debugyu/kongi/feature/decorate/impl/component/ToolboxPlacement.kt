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

package com.debugyu.kongi.feature.decorate.impl.component

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize

/**
 * Where a toolbox goes in a picture: its top left corner at [offset], and the tip of its tail
 * [tailX] pixels from its left edge, below it with [isAbove] and above it otherwise.
 */
internal data class ToolboxPlacement(val offset: IntOffset, val tailX: Int, val isAbove: Boolean)

/**
 * Returns where in [bounds] to put a toolbox of [size] for the thing at [target]: above or below it,
 * [gap] away for the tail, wherever the least of it is under [controls], and it then covers the least
 * of [face] and then of [others].
 * Between equals, above wins, and then the place closest to the middle of the target.
 *
 * It never covers the target, unless there is room neither above nor below it. The tail stays
 * [tailMargin] clear of the box's corners. It points at the middle of the target, or at one of its
 * sides if the box can only get out of the way of the [controls] and the [face] like that.
 */
internal fun placeToolbox(
    size: IntSize,
    target: IntRect,
    face: IntRect?,
    others: List<IntRect>,
    bounds: IntRect,
    gap: Int,
    tailMargin: Int,
    controls: IntRect? = null,
): ToolboxPlacement {
    val tops = listOf(
        target.top - gap - size.height to true,
        target.bottom + gap to false,
    )
    val fitting = tops.filter { (top) -> top >= bounds.top && top + size.height <= bounds.bottom }
    val levels = fitting.ifEmpty { listOf(bounds.top to false) }

    fun bestPointingAt(points: List<Int>): ToolboxPlacement = points.flatMap { point ->
        // The box can slide as far as its tail still reaches the point.
        listOf(size.width / 2, tailMargin, size.width - tailMargin).flatMap { tail ->
            val left = (point - tail).fitted(bounds.left, bounds.right - size.width)
            levels.map { (top, isAbove) ->
                ToolboxPlacement(
                    offset = IntOffset(left, top),
                    tailX = (point - left).fitted(tailMargin, size.width - tailMargin),
                    isAbove = isAbove,
                )
            }
        }
    }.minWith(
        compareBy(
            { it.boxOf(size).areaSharedWith(controls) },
            { it.boxOf(size).areaSharedWith(face) },
            { placement -> others.sumOf { placement.boxOf(size).areaSharedWith(it) } },
            { !it.isAbove },
        ),
    )

    val best = bestPointingAt(listOf(target.center.x))
    val box = best.boxOf(size)
    return if (box.areaSharedWith(controls) == 0 && box.areaSharedWith(face) == 0) {
        best
    } else {
        bestPointingAt(listOf(target.center.x, target.left, target.right))
    }
}

private fun ToolboxPlacement.boxOf(size: IntSize) = IntRect(offset, size)

/** Like `coerceIn`, but gives [low] when there is no room between the two. */
private fun Int.fitted(low: Int, high: Int): Int = coerceAtMost(high).coerceAtLeast(low)

private fun IntRect.areaSharedWith(other: IntRect?): Int =
    if (other != null && overlaps(other)) intersect(other).let { it.width * it.height } else 0

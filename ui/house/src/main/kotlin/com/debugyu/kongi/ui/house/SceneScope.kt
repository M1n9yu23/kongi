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

import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect

/** Places the children of a scene by its art pixels instead of by dp. */
@LayoutScopeMarker
@Stable
interface SceneScope {
    /** The size of one of the scene's art pixels. A sprite drawn at it lines up with the scene. */
    val artPixelSize: Dp

    /** Puts the child at [spot], the middle of its bottom edge on it. */
    fun Modifier.at(spot: SceneSpot): Modifier

    /** Puts the child over [area] and makes it as large. */
    fun Modifier.over(area: SceneArea): Modifier

    /** Returns [area] in device pixels from the top left corner of the scene. */
    fun boundsOf(area: SceneArea): IntRect

    /** Returns the scene's column [x] device pixels from its left edge. */
    fun columnAt(x: Float): Int

    /** Returns the scene's row [y] device pixels from its top edge. */
    fun rowAt(y: Float): Int
}

internal class FrameSceneScope(private val frame: SceneFrame, density: Density) : SceneScope {

    override val artPixelSize: Dp = with(density) { frame.cellPx.toDp() }

    override fun Modifier.at(spot: SceneSpot): Modifier = layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(placeable.width, placeable.height) {
            placeable.place(
                x = frame.columnPx(spot.column) - placeable.width / 2,
                y = frame.rowPx(spot.depth + 1) - placeable.height,
            )
        }
    }

    override fun Modifier.over(area: SceneArea): Modifier = layout { measurable, _ ->
        val bounds = boundsOf(area)
        val placeable = measurable.measure(Constraints.fixed(bounds.width, bounds.height))
        layout(placeable.width, placeable.height) { placeable.place(bounds.topLeft) }
    }

    override fun boundsOf(area: SceneArea): IntRect = IntRect(
        left = frame.columnPx(area.columns.first),
        top = frame.rowPx(area.rows.first),
        right = frame.columnPx(area.columns.last + 1),
        bottom = frame.rowPx(area.rows.last + 1),
    )

    override fun columnAt(x: Float): Int = frame.columnAt(x)

    override fun rowAt(y: Float): Int = frame.rowAt(y)
}

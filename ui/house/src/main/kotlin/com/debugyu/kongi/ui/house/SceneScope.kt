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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp

/** Places the children of a scene by its art pixels instead of by dp. */
@LayoutScopeMarker
@Stable
interface SceneScope {
    /** The size of one of the scene's art pixels. A sprite drawn at it lines up with the scene. */
    val artPixelSize: Dp

    /** Whether the battery saver holds the scene still. What stands in it should not move either. */
    val isPowerSaving: Boolean

    /**
     * Stands the child on the floor, its bottom edge on row [depth] counted down from the back edge
     * of the floor and its middle at the left edge of [column].
     */
    fun Modifier.standingAt(column: Int, depth: Int): Modifier

    /** Puts the child at [spot], the middle of its bottom edge on it. */
    fun Modifier.at(spot: SceneSpot): Modifier
}

internal class FrameSceneScope(
    private val frame: SceneFrame,
    density: Density,
    override val isPowerSaving: Boolean,
) : SceneScope {

    override val artPixelSize: Dp = with(density) { frame.cellPx.toDp() }

    override fun Modifier.standingAt(column: Int, depth: Int): Modifier =
        layout { measurable, constraints ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            layout(placeable.width, placeable.height) {
                placeable.place(
                    x = frame.columnPx(column) - placeable.width / 2,
                    y = frame.rowPx(depth + 1) - placeable.height,
                )
            }
        }

    override fun Modifier.at(spot: SceneSpot): Modifier = layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(placeable.width, placeable.height) {
            placeable.place(
                x = frame.columnPx(spot.column) - placeable.width / 2,
                y = frame.rowPx(spot.depth + 1) - placeable.height,
            )
        }
    }
}

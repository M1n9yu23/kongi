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

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints

/**
 * A part of a scene that stands still, for a small picture of it: the columns [across] and the [rows]
 * of what [paint] paints, in the colours of [tables], with [effects] over it.
 */
internal class SceneCutout(
    private val across: IntRange,
    private val rows: IntRange,
    val tables: SceneTables,
    val effects: ((SceneCanvas) -> EffectPainter)? = null,
    val paint: SceneCanvas.() -> Unit,
) {
    fun frameFor(widthPx: Int) =
        SceneFrame(widthPx, rowCount = rows.count(), floorRows = rows.last + 1, across)
}

/**
 * Shows [cutout] across the width it is given, in whole device pixels like the scene itself. Remember
 * the cutout: every new one is painted from scratch.
 */
@Composable
internal fun SceneCutoutPicture(cutout: SceneCutout, modifier: Modifier = Modifier) = Spacer(
    modifier = modifier
        .fillMaxWidth()
        .layout { measurable, constraints ->
            val width = constraints.maxWidth
            val height = cutout.frameFor(width).heightPx
            val placeable = measurable.measure(Constraints.fixed(width, height))
            layout(width, height) { placeable.place(0, 0) }
        }
        .clipToBounds()
        .drawWithCache {
            val frame = cutout.frameFor(size.width.toInt())
            val image = ScenePicture(
                area = frame.area,
                tables = cutout.tables,
                movements = emptyList(),
                effects = cutout.effects,
                paint = { _, _ -> cutout.paint(this) },
            ).at(tick = 0)
            onDrawBehind { drawPart(image, frame.area, frame, frame.area) }
        },
)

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

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Lays out a scene [rows] art pixels high, [floorRows] of them floor, across the width it is given.
 *
 * [image] returns the picture for the frame that fits that width, one pixel per art pixel, and is
 * expected to remember it. [content] is drawn on top.
 */
@Composable
internal fun HouseScene(
    rows: Int,
    floorRows: Int,
    image: @Composable (SceneFrame) -> ImageBitmap,
    modifier: Modifier = Modifier,
    content: @Composable SceneScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val frame = remember(constraints.maxWidth, rows, floorRows) {
            SceneFrame(constraints.maxWidth, rows, floorRows)
        }
        val picture = image(frame)
        val density = LocalDensity.current
        val scope = remember(frame, density) { FrameSceneScope(frame, density) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { frame.heightPx.toDp() })
                .clipToBounds()
                .drawBehind {
                    drawImage(
                        image = picture,
                        dstOffset = IntOffset(frame.columnPx(frame.columns.first), 0),
                        dstSize = IntSize(
                            picture.width * frame.cellPx,
                            picture.height * frame.cellPx,
                        ),
                        filterQuality = FilterQuality.None,
                    )
                },
        ) {
            scope.content()
        }
    }
}

/**
 * Returns what [paint] paints, in the colours of [light], at one pixel per art pixel and as large
 * as [frame] needs. [materials] colours everything but what is seen through a window.
 */
internal fun sceneImage(
    frame: SceneFrame,
    light: SceneLight,
    materials: SceneMaterials = SceneMaterials.of(light),
    paint: SceneCanvas.() -> Unit,
): ImageBitmap {
    val canvas = SceneCanvas(frame.columns, frame.rows).apply(paint)
    val lamplit = if (light == SceneLight.Night) SceneMaterials.Lamplit else materials
    return Bitmap.createBitmap(
        canvas.toPixels(materials, lamplit, behindGlass = SceneMaterials.of(light)),
        canvas.width,
        canvas.height,
        Bitmap.Config.ARGB_8888,
    ).asImageBitmap()
}

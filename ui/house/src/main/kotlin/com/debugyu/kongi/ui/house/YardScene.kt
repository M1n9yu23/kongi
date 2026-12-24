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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.debugyu.kongi.domain.house.model.Yard

/**
 * The yard of Kongi's house, laid out as [yard] and seen in [conditions].
 *
 * Fills the width it is given, which decides how many whole device pixels one art pixel covers, and
 * is [rows] art pixels high. A wider screen shows more of the yard on both sides, and more [rows]
 * show more sky. The picture itself is decoration that accessibility services skip.
 *
 * [content] is drawn on top, where [SceneScope] places each child on the floor; this is where Kongi
 * goes, so that nothing in the scene ever covers it.
 */
@Composable
fun YardScene(
    yard: Yard,
    conditions: SceneConditions,
    modifier: Modifier = Modifier,
    rows: Int = SceneFrame.DEFAULT_ROWS,
    content: @Composable SceneScope.() -> Unit = {},
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val frame = remember(constraints.maxWidth, rows) { SceneFrame(constraints.maxWidth, rows) }
        val image = remember(yard, conditions, frame) { yardImage(yard, conditions, frame) }
        val density = LocalDensity.current
        val scope = remember(frame, density) { FrameSceneScope(frame, density) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { frame.heightPx.toDp() })
                .clipToBounds()
                .drawBehind {
                    drawImage(
                        image = image,
                        dstOffset = IntOffset(frame.columnPx(frame.columns.first), 0),
                        dstSize = IntSize(image.width * frame.cellPx, image.height * frame.cellPx),
                        filterQuality = FilterQuality.None,
                    )
                },
        ) {
            scope.content()
        }
    }
}

/** Paints [yard] at one device pixel per art pixel, as large as [frame] needs. */
internal fun yardImage(yard: Yard, conditions: SceneConditions, frame: SceneFrame): ImageBitmap {
    val canvas = SceneCanvas(frame.columns, frame.rows)
    canvas.drawYard(yard, conditions)
    val materials = SceneMaterials.of(conditions.light)
    val lamplit =
        if (conditions.light == SceneLight.Night) SceneMaterials.Lamplit else materials
    val bitmap = Bitmap.createBitmap(
        canvas.toPixels(materials, lamplit),
        canvas.width,
        canvas.height,
        Bitmap.Config.ARGB_8888,
    )
    return bitmap.asImageBitmap()
}

@Preview
@Composable
private fun YardScenePreview() {
    YardScene(yard = Yard.Default, conditions = SceneConditions(SceneLight.Day))
}

@Preview
@Composable
private fun YardSceneNightPreview() {
    YardScene(yard = Yard.Default, conditions = SceneConditions(SceneLight.Night))
}

@Preview
@Composable
private fun YardSceneSnowPreview() {
    YardScene(
        yard = Yard.Default,
        conditions = SceneConditions(SceneLight.Cloudy, snowing = true),
    )
}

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

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.ScreenColors

/**
 * A frame around a small [picture] of something to choose, such as a [BackdropPicture]: a plain one in
 * [lineColor], and one that glows like what is picked in a scene around the one that [isChosen].
 */
@OptIn(InternalPaletteApi::class)
@Composable
fun PictureFrame(
    isChosen: Boolean,
    lineColor: Color,
    modifier: Modifier = Modifier,
    picture: @Composable () -> Unit,
) = Box(
    modifier = modifier
        .drawBehind {
            drawRect(if (isChosen) ScreenColors.Firefly else lineColor)
            if (isChosen) {
                val line = linePx().toFloat()
                drawRect(
                    color = ArtColors.Grove.ink,
                    topLeft = Offset(line, line),
                    size = Size(size.width - 2 * line, size.height - 2 * line),
                )
            }
        }
        .layout { measurable, constraints ->
            val edge = 2 * linePx()
            val inside = measurable.measure(constraints.offset(-2 * edge, -2 * edge))
            layout(inside.width + 2 * edge, inside.height + 2 * edge) { inside.place(edge, edge) }
        },
) {
    picture()
}

/** The whole device pixels a line of the UI is wide. */
private fun Density.linePx(): Int = PixelScale.unitPx(FrameLine, this)

private val FrameLine = 2.dp

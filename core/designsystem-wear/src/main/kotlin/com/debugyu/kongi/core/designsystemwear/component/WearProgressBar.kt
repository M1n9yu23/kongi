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

package com.debugyu.kongi.core.designsystemwear.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedFrame
import com.debugyu.kongi.core.pixelart.drawRects

private object WearProgressBarTokens {
    /** The watch's UI pixel, the grid its stepped corners and pixel font sit on. */
    val UiPixel = 2.dp

    /** Six UI pixels tall, border included: the phone's bar is eight, on a larger screen. */
    const val HEIGHT_UNITS = 6

    /** One stair at each corner, as the phone's controls have. */
    const val CORNER_STEPS = 1
}

/**
 * How much of something is done, such as today's habits, as a framed bar that fills from the
 * left in sky blue, the watch's counterpart of the phone's pixel progress bar. It takes the full
 * width it is given.
 *
 * [progress] runs from 0 to 1; values outside are clamped, and NaN counts as 0. The fill grows a
 * whole UI pixel at a time, and is never shown empty once something is done or full while
 * something is left. Screen readers read it as a progress bar with its percentage.
 */
@Composable
fun WearProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val scheme = WearAppTheme.colorScheme
    val clamped = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .progressSemantics(clamped)
            .layout { measurable, constraints ->
                val unitPx = PixelScale.unitPx(WearProgressBarTokens.UiPixel, this)
                val height = WearProgressBarTokens.HEIGHT_UNITS * unitPx
                val placeable = measurable.measure(
                    constraints.copy(minHeight = height, maxHeight = height),
                )
                layout(placeable.width, height) { placeable.place(0, 0) }
            }
            .drawWithCache {
                val steps = WearProgressBarTokens.CORNER_STEPS
                val unitPx = PixelScale.unitPx(WearProgressBarTokens.UiPixel, this)
                val u = unitPx.toFloat()
                val border = SteppedFrame.border(size, steps, unitPx)
                val inside = SteppedFrame.inside(size, steps, unitPx)
                val insideWidth = (size.width - 2 * u).toInt()
                val filled = PixelScale.fillPx(clamped, insideWidth, unitPx).toFloat()
                onDrawBehind {
                    drawRects(inside, scheme.surfaceContainer)
                    if (filled > 0f) {
                        drawRect(
                            color = scheme.secondary,
                            topLeft = Offset(u, u),
                            size = Size(filled, size.height - 2 * u),
                        )
                    }
                    drawRects(border, scheme.outline)
                }
            },
    )
}

@Preview(widthDp = 160, heightDp = 120)
@Composable
private fun WearProgressBarPreview() {
    WearAppTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(0f, 0.01f, 0.5f, 0.99f, 1f).forEach { WearProgressBar(progress = it) }
        }
    }
}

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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedFrame
import com.debugyu.kongi.core.pixelart.drawRects

/**
 * How much of something is done, such as today's habits, as a framed bar that fills from the
 * left in the accent colour. It takes the full width it is given.
 *
 * [progress] runs from 0 to 1; values outside are clamped, and NaN counts as 0. The fill grows a
 * whole UI pixel at a time, and is never shown empty once something is done or full while
 * something is left. Screen readers read it as a progress bar with its percentage.
 */
@Composable
fun PixelProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val clamped = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .progressSemantics(clamped)
            .pixelHeight(ProgressBarTokens.HEIGHT_UNITS, shape.unit)
            .drawWithCache {
                val unitPx = PixelScale.unitPx(shape.unit, this)
                val u = unitPx.toFloat()
                val border = SteppedFrame.border(size, shape.steps, unitPx)
                val inside = SteppedFrame.inside(size, shape.steps, unitPx)
                val insideWidth = (size.width - 2 * u).toInt()
                val filled = PixelScale.fillPx(clamped, insideWidth, unitPx).toFloat()
                onDrawBehind {
                    drawRects(inside, scheme.surface)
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

private object ProgressBarTokens {
    /** The bar is 8 UI pixels tall, border included. */
    const val HEIGHT_UNITS = 8
}

@Composable
private fun PixelProgressBarPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0f, 0.01f, 0.5f, 0.99f, 1f).forEach { PixelProgressBar(progress = it) }
            }
        }
    }
}

@Preview(name = "Light", widthDp = 240)
@Composable
private fun PixelProgressBarLightPreview() = PixelProgressBarPreview(darkTheme = false)

@Preview(name = "Dark", widthDp = 240)
@Composable
private fun PixelProgressBarDarkPreview() = PixelProgressBarPreview(darkTheme = true)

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

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.offset
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedCornerShape
import com.debugyu.kongi.core.pixelart.SteppedFrame
import com.debugyu.kongi.core.pixelart.drawRects

/**
 * Paints the box in [face] with a one UI pixel border in [line], both cut to [shape]'s stairs.
 * This is how every framed component in the app draws its background; `Modifier.border` is not
 * used because its width in dp lands between device pixels and blurs.
 */
internal fun Modifier.pixelFrame(shape: SteppedCornerShape, face: Color, line: Color): Modifier =
    drawWithCache {
        val unitPx = PixelScale.unitPx(shape.unit, this)
        val border = SteppedFrame.border(size, shape.steps, unitPx)
        val inside = SteppedFrame.inside(size, shape.steps, unitPx)
        onDrawBehind {
            drawRects(inside, face)
            drawRects(border, line)
        }
    }

/**
 * Lays the content out one UI pixel shorter than this box and paints [shape] in [line] one UI
 * pixel lower than the content, behind it: the edge of a key that shows below the face while the
 * face is up and is covered when `pressOffset` pushes the face in. The gap is measured in whole
 * device pixels, the same rounding the push uses, so the face covers the ledge exactly.
 */
internal fun Modifier.pixelLedge(shape: SteppedCornerShape, line: Color): Modifier = drawWithCache {
    val unitPx = PixelScale.unitPx(shape.unit, this)
    val ledge = SteppedFrame.fill(
        size = size.copy(height = size.height - unitPx),
        steps = shape.steps,
        unitPx = unitPx,
        topLeft = Offset(0f, unitPx.toFloat()),
    )
    onDrawBehind { drawRects(ledge, line) }
}.layout { measurable, constraints ->
    val unitPx = PixelScale.unitPx(shape.unit, this)
    val placeable = measurable.measure(constraints.offset(vertical = -unitPx))
    layout(placeable.width, placeable.height + unitPx) { placeable.place(0, 0) }
}

/**
 * Paints [shape] in [color] behind the box, [depthUnits] UI pixels lower, so that much of it shows
 * below. Unlike [pixelLedge] it takes no room: the shade lies outside the box's bounds.
 */
internal fun Modifier.pixelShade(
    shape: SteppedCornerShape,
    color: Color,
    depthUnits: Int,
): Modifier = drawWithCache {
    val unitPx = PixelScale.unitPx(shape.unit, this)
    val shade = SteppedFrame.fill(
        size = size,
        steps = shape.steps,
        unitPx = unitPx,
        topLeft = Offset(0f, (depthUnits * unitPx).toFloat()),
    )
    onDrawBehind { drawRects(shade, color) }
}

/**
 * Sizes the box to [widthUnits] by [heightUnits] UI pixels of [unit], each rounded down to whole
 * device pixels, so a drawn control lines up with the pixel grid on every screen density instead
 * of ending a fraction of a pixel short.
 */
internal fun Modifier.pixelSize(widthUnits: Int, heightUnits: Int, unit: Dp): Modifier =
    layout { measurable, _ ->
        val unitPx = PixelScale.unitPx(unit, this)
        val width = widthUnits * unitPx
        val height = heightUnits * unitPx
        val placeable = measurable.measure(Constraints.fixed(width, height))
        layout(width, height) { placeable.place(0, 0) }
    }

/** Like [pixelSize], for the height only; the width is whatever the box is given. */
internal fun Modifier.pixelHeight(heightUnits: Int, unit: Dp): Modifier =
    layout { measurable, constraints ->
        val height = heightUnits * PixelScale.unitPx(unit, this)
        val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
        layout(placeable.width, height) { placeable.place(0, 0) }
    }

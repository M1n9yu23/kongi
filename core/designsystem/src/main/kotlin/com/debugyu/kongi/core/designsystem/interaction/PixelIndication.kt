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

package com.debugyu.kongi.core.designsystem.interaction

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedCornerShape
import com.debugyu.kongi.core.pixelart.SteppedFrame
import com.debugyu.kongi.core.pixelart.drawRects
import kotlinx.coroutines.launch

/**
 * The pixel art replacement for the ripple, which would blend new colours into the palette and
 * draw a smooth circle over square pixels.
 *
 * While focused, a line one UI pixel thick in [focusColor] is drawn just outside a component of
 * [shape], so keyboard and switch access users see where they are. While pressed, and only when
 * [pressColor] is set, a second line is drawn just inside the component's border, which reads as
 * the border thickening. While pressed, and only when [pressFill] is set, the whole shape is
 * painted in [pressFill] behind the content: a tile appears under a component that has no frame of
 * its own, such as an icon button. Components that show a press some other way, such as buttons
 * pushing in, leave both null.
 */
internal data class PixelIndication(
    private val shape: SteppedCornerShape,
    private val focusColor: Color,
    private val pressColor: Color? = null,
    private val pressFill: Color? = null,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        PixelIndicationNode(interactionSource, shape, focusColor, pressColor, pressFill)
}

private class PixelIndicationNode(
    private val interactionSource: InteractionSource,
    private val shape: SteppedCornerShape,
    private val focusColor: Color,
    private val pressColor: Color?,
    private val pressFill: Color?,
) : Modifier.Node(),
    DrawModifierNode {

    private var pressed = false
    private var focused = false
    private var rings: Rings? = null

    override fun onAttach() {
        coroutineScope.launch {
            val presses = mutableListOf<PressInteraction.Press>()
            val focuses = mutableListOf<FocusInteraction.Focus>()
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> presses += interaction
                    is PressInteraction.Release -> presses -= interaction.press
                    is PressInteraction.Cancel -> presses -= interaction.press
                    is FocusInteraction.Focus -> focuses += interaction
                    is FocusInteraction.Unfocus -> focuses -= interaction.focus
                }
                val nowPressed = presses.isNotEmpty()
                val nowFocused = focuses.isNotEmpty()
                if (nowPressed != pressed || nowFocused != focused) {
                    pressed = nowPressed
                    focused = nowFocused
                    invalidateDraw()
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val fill = pressFill.takeIf { pressed }
        val line = pressColor.takeIf { pressed }
        if (fill == null && line == null && !focused) {
            drawContent()
            return
        }
        val unitPx = PixelScale.unitPx(shape.unit, this)
        val current = rings?.takeIf { it.size == size && it.unitPx == unitPx }
            ?: Rings(size, unitPx, shape.steps).also { rings = it }
        if (fill != null) drawRects(current.tile, fill)
        drawContent()
        if (line != null) drawRects(current.press, line)
        if (focused) drawRects(current.focus, focusColor)
    }

    /** The shapes for one size, built once rather than on every draw. */
    private class Rings(val size: Size, val unitPx: Int, steps: Int) {
        private val u = unitPx.toFloat()

        val tile: List<Rect> = SteppedFrame.fill(size = size, steps = steps, unitPx = unitPx)

        val press: List<Rect> = SteppedFrame.border(
            size = Size(size.width - 2 * u, size.height - 2 * u),
            steps = (steps - 1).coerceAtLeast(0),
            unitPx = unitPx,
            topLeft = Offset(u, u),
        )

        val focus: List<Rect> = SteppedFrame.border(
            size = Size(size.width + 2 * u, size.height + 2 * u),
            steps = steps + 1,
            unitPx = unitPx,
            topLeft = Offset(-u, -u),
        )
    }
}

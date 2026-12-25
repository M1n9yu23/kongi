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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticClick
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedCornerShape
import com.debugyu.kongi.core.pixelart.SteppedFrame
import com.debugyu.kongi.core.pixelart.drawRects

/**
 * What can be done with one thing in a picture: [tools] side by side in a frame whose tail points at
 * the thing, above it with [isTailDown] and below it otherwise.
 *
 * [tailX] returns how far the tail's tip is from the left edge, in pixels, and is read only while
 * drawing, so whatever places the box can decide both in the same pass. The tail reaches
 * [PixelToolboxDefaults.TailReach] past the box's own bounds. The frame keeps a little clear above
 * and below, which makes every tool's touch target at least 48 dp tall. When the box gets too
 * little width and a label wraps, the other tools grow as tall and stay centred.
 */
@Composable
fun PixelToolbox(
    tools: List<PixelTool>,
    isTailDown: () -> Boolean,
    tailX: () -> Int,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    Row(
        modifier = modifier
            .width(IntrinsicSize.Max)
            .height(IntrinsicSize.Max)
            .framedWithTail(
                shape = AppTheme.shapes.control,
                face = scheme.background,
                line = scheme.outline,
                isDown = isTailDown,
                tipX = tailX,
            ),
    ) {
        tools.forEachIndexed { index, tool -> Tool(tool, hasDivider = index > 0) }
    }
}

@Composable
private fun RowScope.Tool(tool: PixelTool, hasDivider: Boolean) {
    val scheme = AppTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val click = rememberHapticClick(InteractionRole.IconAction, tool.onClick)
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .testTag(tool.testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = click,
            )
            .semantics { tool.state?.let { stateDescription = it } }
            .padding(vertical = ToolboxTokens.TouchMargin)
            .divider(scheme.outlineVariant.takeIf { hasDivider }, AppTheme.spacing.uiPixel)
            .padding(ToolboxTokens.PressInset)
            .indication(
                interactionSource,
                PixelIndication(
                    shape = AppTheme.shapes.control,
                    focusColor = scheme.secondary,
                    pressFill = scheme.outlineVariant,
                ),
            )
            .sizeIn(minWidth = ToolboxTokens.MinWidth, minHeight = ToolboxTokens.MinHeight)
            .padding(horizontal = ToolboxTokens.HorizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tool.text,
            color = scheme.onBackground,
            style = AppTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )
    }
}

/** Paints a frame around the box, less what its tools keep clear, with a tail out of its line. */
private fun Modifier.framedWithTail(
    shape: SteppedCornerShape,
    face: Color,
    line: Color,
    isDown: () -> Boolean,
    tipX: () -> Int,
): Modifier = drawWithCache {
    val unitPx = PixelScale.unitPx(shape.unit, this)
    val margin = Offset(0f, ToolboxTokens.TouchMargin.roundToPx().toFloat())
    val frame = Size(size.width, size.height - 2 * margin.y)
    val inside = SteppedFrame.inside(frame, shape.steps, unitPx, margin)
    val border = SteppedFrame.border(frame, shape.steps, unitPx, margin)
    onDrawBehind {
        drawRects(inside, face)
        drawRects(border, line)
        val base = if (isDown()) size.height - margin.y - unitPx else margin.y
        drawTail(tip = Offset(tipX().toFloat(), base), unitPx, face, line, isDown())
    }
}

/** Draws stairs that narrow from the frame's line, at [tip]'s height, to a point above or below. */
private fun DrawScope.drawTail(
    tip: Offset,
    unitPx: Int,
    face: Color,
    line: Color,
    isDown: Boolean,
) {
    val u = unitPx.toFloat()
    val steps = PixelToolboxDefaults.TAIL_STEPS
    val rows = List(steps) { step ->
        val half = (steps - step) * u
        val y = tip.y + if (isDown) step * u else -step * u
        Rect(tip.x - half, y, tip.x + half, y + u)
    }
    drawRects(rows, line)
    drawRects(rows.dropLast(1).map { it.copy(left = it.left + u, right = it.right - u) }, face)
}

/** Draws a short line in [color] at the left edge, or nothing without one. */
private fun Modifier.divider(color: Color?, unit: Dp): Modifier = drawWithCache {
    val u = PixelScale.unitPx(unit, this).toFloat()
    val inset = ToolboxTokens.DividerInset.roundToPx().toFloat()
    onDrawBehind {
        if (color != null) {
            drawRects(listOf(Rect(0f, inset, u, size.height - inset)), color)
        }
    }
}

/** The measures of a [PixelToolbox] its caller needs. */
object PixelToolboxDefaults {
    internal const val TAIL_STEPS = 5

    /** How far the tail reaches past the box's bounds: leave this much room for it. */
    val TailReach: Dp = 5.dp
}

private object ToolboxTokens {
    val MinWidth = 58.dp
    val MinHeight = 38.dp
    val TouchMargin = 3.dp
    val PressInset = 2.dp
    val HorizontalPadding = 8.dp
    val DividerInset = 8.dp
}

@Composable
private fun PixelToolboxPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            PixelToolbox(
                tools = listOf(PixelTool("뒤집기", "") {}, PixelTool("보관", "") {}),
                isTailDown = { true },
                tailX = { 100 },
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelToolboxLightPreview() = PixelToolboxPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelToolboxDarkPreview() = PixelToolboxPreview(darkTheme = true)

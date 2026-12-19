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

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticToggle
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedFrame

/**
 * A box to tick, such as a habit done today. Ticked, it fills with colour and shows a check mark
 * drawn on the pixel grid.
 *
 * Plays the toggle on or toggle off haptic for the new value. Pass a null [onCheckedChange] when
 * a larger parent, such as the whole habit row, does the toggling with `Modifier.toggleable` and
 * `Role.Checkbox`: the box then only draws, and the parent owns the touch target, the semantics
 * and the haptic. Otherwise it takes at least a 48 dp touch
 * target and is announced as a checkbox; it still needs a label, so put it in a row whose text
 * describes it. Greyed out and not toggleable when [enabled] is false.
 */
@Composable
fun PixelCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = AppTheme.colorScheme
    val art = AppTheme.artColors
    val shape = AppTheme.shapes.control
    val toggle = rememberHapticToggle(onCheckedChange ?: {})
    val interactionSource = remember { MutableInteractionSource() }
    val interaction = if (onCheckedChange != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = PixelIndication(shape = shape, focusColor = scheme.secondary),
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = toggle,
            )
    } else {
        Modifier
    }
    val frame = if (enabled) scheme.outline else scheme.outlineVariant
    val fill = if (enabled && checked) art.blue else scheme.surface
    val mark = if (enabled) art.ink else scheme.onSurfaceVariant
    Box(
        modifier = modifier
            .then(interaction)
            .pixelSize(CheckboxTokens.SIZE_UNITS, CheckboxTokens.SIZE_UNITS, shape.unit)
            .drawWithCache {
                val unitPx = PixelScale.unitPx(shape.unit, this)
                val border = SteppedFrame.border(size, shape.steps, unitPx)
                val inside = SteppedFrame.inside(size, shape.steps, unitPx)
                val checkMark = checkMarkPath(unitPx)
                onDrawBehind {
                    drawPath(inside, fill)
                    drawPath(border, frame)
                    if (checked) drawPath(checkMark, mark)
                }
            },
    )
}

/** The check mark's cells, a path of one square per cell of [CheckboxTokens.CheckMark]. */
private fun checkMarkPath(unitPx: Int): Path = Path().apply {
    val u = unitPx.toFloat()
    CheckboxTokens.CheckMarkCells.forEach { cell ->
        addRect(Rect(Offset(cell.x * u, cell.y * u), Offset((cell.x + 1) * u, (cell.y + 1) * u)))
    }
}

private object CheckboxTokens {
    /** The box is 12 UI pixels square, border included. */
    const val SIZE_UNITS = 12

    /** Drawn over the box, one character per UI pixel; `#` is the mark. */
    private val CheckMark = """
        ............
        ............
        ............
        ........##..
        .......##...
        ..##..##....
        ...####.....
        ....##......
        ............
        ............
        ............
        ............
    """.trimIndent()

    val CheckMarkCells: List<Offset> = CheckMark.lines().flatMapIndexed { y, row ->
        row.mapIndexedNotNull { x, c -> if (c == '#') Offset(x.toFloat(), y.toFloat()) else null }
    }
}

@Composable
private fun PixelCheckboxPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelCheckbox(checked = false, onCheckedChange = {})
                PixelCheckbox(checked = true, onCheckedChange = {})
                PixelCheckbox(checked = false, onCheckedChange = {}, enabled = false)
                PixelCheckbox(checked = true, onCheckedChange = {}, enabled = false)
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelCheckboxLightPreview() = PixelCheckboxPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelCheckboxDarkPreview() = PixelCheckboxPreview(darkTheme = true)

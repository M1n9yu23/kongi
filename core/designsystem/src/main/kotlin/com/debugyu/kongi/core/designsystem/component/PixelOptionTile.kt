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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.pressOffset
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticToggle
import com.debugyu.kongi.core.designsystem.interaction.rememberPressDepth
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * One choice in a group where exactly one is picked, such as a habit's icon, showing [content]
 * instead of a label.
 *
 * It looks and moves like [PixelChip]: unpicked, it stands on a ledge and pushes down while
 * pressed; picked, it stays pushed in and fills with the primary colour. Tapping an unpicked tile
 * plays the toggle on haptic and calls [onClick]; tapping the picked one does nothing. It takes at
 * least a 48 dp touch target and is announced as a radio button named by [contentDescription],
 * which replaces whatever [content] says. Put the tiles of one group in a parent with
 * `Modifier.selectableGroup()`. Greyed out and not selectable when [enabled] is false.
 */
@Composable
fun PixelOptionTile(
    selected: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val interactionSource = remember { MutableInteractionSource() }
    val pressDepth = rememberPressDepth(interactionSource)
    val select = rememberHapticToggle { picked -> if (picked) onClick() }
    val face = when {
        !enabled && selected -> scheme.surfaceVariant
        !enabled -> scheme.surface
        selected -> scheme.primary
        else -> scheme.surface
    }
    val line = if (enabled) scheme.outline else scheme.outlineVariant
    val depth = if (selected || !enabled) Latched else pressDepth
    Box(
        modifier = modifier
            .sizeIn(minWidth = OptionTileTokens.MinSize, minHeight = OptionTileTokens.MinSize)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = PixelIndication(shape = shape, focusColor = scheme.secondary),
                enabled = enabled,
                role = Role.RadioButton,
                onClick = { if (!selected) select(true) },
            )
            .semantics { this.contentDescription = contentDescription }
            .pixelLedge(shape, line)
            .pressOffset(depth = depth, travel = shape.unit)
            .pixelFrame(shape, face, line),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(OptionTileTokens.Padding)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

private val Latched: () -> Float = { 1f }

private object OptionTileTokens {
    val MinSize = 48.dp
    val Padding = 8.dp
}

@Composable
private fun PixelOptionTilePreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelOptionTile(selected = false, onClick = {}, contentDescription = "가") {
                    Text("가")
                }
                PixelOptionTile(selected = true, onClick = {}, contentDescription = "나") {
                    Text("나", color = AppTheme.colorScheme.onPrimary)
                }
                PixelOptionTile(
                    selected = true,
                    onClick = {},
                    contentDescription = "다",
                    enabled = false,
                ) {
                    Text("다")
                }
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelOptionTileLightPreview() = PixelOptionTilePreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelOptionTileDarkPreview() = PixelOptionTilePreview(darkTheme = true)

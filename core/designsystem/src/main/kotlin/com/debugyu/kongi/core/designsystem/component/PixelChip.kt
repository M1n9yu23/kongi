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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.pressOffset
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticToggle
import com.debugyu.kongi.core.designsystem.interaction.rememberPressDepth
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * One option among several that can each be on or off, such as a weekday a habit repeats on.
 *
 * Off, it stands on a ledge like a button and pushes down while pressed. On, it stays pushed in,
 * like a latched key, filled with the primary colour so the chosen days stand out from the
 * background even in greyscale or bright sunlight; the position tells the state too, so a disabled
 * chip still shows whether it is on. Plays the toggle on or toggle off
 * haptic for the new value, takes at least a 48 dp touch target, and is announced as a checkbox
 * named by [text], or by [contentDescription] alone when [text] is an abbreviation, such as "Sun"
 * read out as "Sunday". Greyed out and not toggleable when [enabled] is false.
 *
 * The chip has no outer margin: whoever lays out a row of chips picks the gap, usually
 * `AppTheme.spacing.chipGap`.
 */
@Composable
fun PixelChip(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val interactionSource = remember { MutableInteractionSource() }
    val pressDepth = rememberPressDepth(interactionSource)
    val toggle = rememberHapticToggle(onSelectedChange)
    val face = when {
        !enabled && selected -> scheme.surfaceVariant
        !enabled -> scheme.surface
        selected -> scheme.primary
        else -> scheme.surface
    }
    val content = when {
        !enabled -> scheme.onSurfaceVariant
        selected -> scheme.onPrimary
        else -> scheme.onSurface
    }
    val line = if (enabled) scheme.outline else scheme.outlineVariant
    // An enabled chip that is off follows the finger; one that is on is already all the way down.
    val depth = if (selected || !enabled) Latched else pressDepth
    // With a description, the abbreviation is not read out after it.
    val labelSemantics = when (contentDescription) {
        null -> Modifier
        else -> Modifier.clearAndSetSemantics {}
    }
    Box(
        modifier = modifier
            .sizeIn(minWidth = ChipTokens.MinSize, minHeight = ChipTokens.MinSize)
            .toggleable(
                value = selected,
                interactionSource = interactionSource,
                indication = PixelIndication(shape = shape, focusColor = scheme.secondary),
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = toggle,
            )
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .pixelLedge(shape, line)
            .pressOffset(depth = depth, travel = shape.unit)
            .pixelFrame(shape, face, line)
            .padding(
                horizontal = ChipTokens.HorizontalPadding,
                vertical = ChipTokens.VerticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = content,
            style = AppTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = labelSemantics,
        )
    }
}

private val Latched: () -> Float = { 1f }

private object ChipTokens {
    val MinSize = 48.dp

    /** Narrower than a button's, so a one-syllable weekday stays a square 48 dp key. */
    val HorizontalPadding = 12.dp
    val VerticalPadding = 8.dp
}

@Composable
private fun PixelChipPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PixelChip(text = "월", selected = false, onSelectedChange = {})
                    PixelChip(text = "화", selected = true, onSelectedChange = {})
                    PixelChip(text = "주말", selected = true, onSelectedChange = {})
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PixelChip(text = "월", selected = false, onSelectedChange = {}, enabled = false)
                    PixelChip(text = "화", selected = true, onSelectedChange = {}, enabled = false)
                }
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelChipLightPreview() = PixelChipPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelChipDarkPreview() = PixelChipPreview(darkTheme = true)

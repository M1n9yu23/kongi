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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * A small framed tab over a picture, such as the one that switches Kongi's house from the room to
 * the yard. It is solid, so that [text] stays readable whatever the picture shows.
 *
 * The [selected] tab is filled with the primary colour, the others with the background colour.
 * While pressed its border looks twice as thick, and while focused a line is drawn around it. It
 * plays no haptic. It keeps 10 dp clear above and below its frame, which makes the touch target of a
 * tab with the smallest frame 48 dp tall. Put the tabs of one group in a parent with
 * `Modifier.selectableGroup()`.
 */
@Composable
fun PixelTab(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .padding(vertical = TabTokens.TouchMargin)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = PixelIndication(
                    shape = shape,
                    focusColor = scheme.secondary,
                    pressColor = scheme.outline,
                ),
                role = Role.Tab,
                onClick = onClick,
            )
            .pixelFrame(
                shape = shape,
                face = if (selected) scheme.primary else scheme.background,
                line = scheme.outline,
            )
            .sizeIn(minWidth = TabTokens.MinWidth, minHeight = TabTokens.MinHeight)
            .padding(
                horizontal = TabTokens.HorizontalPadding,
                vertical = TabTokens.VerticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) scheme.onPrimary else scheme.onBackground,
            style = AppTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )
    }
}

private object TabTokens {
    val MinWidth = 48.dp
    val MinHeight = 28.dp
    val TouchMargin = 10.dp
    val HorizontalPadding = 8.dp
    val VerticalPadding = 4.dp
}

@Composable
private fun PixelTabPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
            ) {
                PixelTab(text = "방", selected = true, onClick = {})
                PixelTab(text = "마당", selected = false, onClick = {})
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelTabLightPreview() = PixelTabPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelTabDarkPreview() = PixelTabPreview(darkTheme = true)

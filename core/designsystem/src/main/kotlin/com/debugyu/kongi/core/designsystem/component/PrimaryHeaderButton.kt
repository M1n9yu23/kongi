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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticClick
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows

/**
 * The one main action of a screen on the same line as its title, such as "Done": flat and lower than
 * [PrimaryActionButton], so that the line stays about the title. Use one or the other on a screen.
 *
 * While pressed its border looks twice as thick, and while focused a line is drawn around it. It
 * takes at least a 48 dp touch target, of which the frame fills 40 dp, and plays no haptic.
 */
@Composable
fun PrimaryHeaderButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val interactionSource = remember { MutableInteractionSource() }
    val click = rememberHapticClick(InteractionRole.PrimaryAction, onClick)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = PixelIndication(
                    shape = shape,
                    focusColor = scheme.secondary,
                    pressColor = scheme.outline,
                ),
                role = Role.Button,
                onClick = click,
            )
            .pixelFrame(shape = shape, face = scheme.primary, line = scheme.outline)
            .sizeIn(minHeight = HeaderButtonTokens.MinHeight)
            .padding(
                horizontal = HeaderButtonTokens.HorizontalPadding,
                vertical = HeaderButtonTokens.VerticalPadding,
            )
            // The letters sit in the middle, not their line, which has room for descenders.
            .padding(bottom = shape.unit),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = scheme.onPrimary,
            style = AppTheme.typography.labelLarge
                .copy(fontWeight = FontWeight.Normal)
                .withoutSpareRows(),
            textAlign = TextAlign.Center,
        )
    }
}

private object HeaderButtonTokens {
    val MinHeight = 40.dp
    val HorizontalPadding = 14.dp
    val VerticalPadding = 4.dp
}

@Composable
private fun PrimaryHeaderButtonPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            PrimaryHeaderButton(
                text = "다 했어요",
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PrimaryHeaderButtonLightPreview() = PrimaryHeaderButtonPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PrimaryHeaderButtonDarkPreview() = PrimaryHeaderButtonPreview(darkTheme = true)

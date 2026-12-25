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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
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
import com.debugyu.kongi.core.designsystem.icon.AppIcon
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticClick
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows

/**
 * A small framed button over a picture, with an [icon] above its name, that opens something of the
 * picture's, such as arranging Kongi's house. It is solid, so that it stays readable whatever the
 * picture shows. When [highlighted] it has the primary colours, for something new behind it.
 *
 * While pressed its border looks twice as thick, and while focused a line is drawn around it. It is
 * at least 48 dp in both directions and plays no haptic.
 */
@Composable
fun PixelPictureButton(
    icon: AppIcon,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val interactionSource = remember { MutableInteractionSource() }
    val face = if (highlighted) scheme.primary else scheme.background
    val content = if (highlighted) scheme.onPrimary else scheme.onBackground
    val click = rememberHapticClick(InteractionRole.IconAction, onClick)
    Column(
        modifier = modifier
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
            .pixelFrame(shape = shape, face = face, line = scheme.outline)
            .sizeIn(minWidth = PictureButtonTokens.MinWidth)
            .padding(
                start = PictureButtonTokens.HorizontalPadding,
                top = PictureButtonTokens.TopPadding,
                end = PictureButtonTokens.HorizontalPadding,
                bottom = PictureButtonTokens.BottomPadding,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        // No icon fills its last row, so the text can start in it.
        verticalArrangement = Arrangement.spacedBy(-AppTheme.spacing.uiPixel),
    ) {
        PixelIcon(icon = icon, contentDescription = null, tint = content)
        Text(
            text = text,
            color = content,
            style = AppTheme.typography.labelMedium.withoutSpareRows(),
            textAlign = TextAlign.Center,
        )
    }
}

private object PictureButtonTokens {
    val MinWidth = 61.dp
    val HorizontalPadding = 6.dp
    val TopPadding = 3.8.dp
    val BottomPadding = 3.dp
}

@Composable
private fun PixelPictureButtonPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelPictureButton(icon = AppIcons.Decorate, text = "꾸미기", onClick = {})
                PixelPictureButton(
                    icon = AppIcons.Postcard,
                    text = "엽서 3",
                    onClick = {},
                    highlighted = true,
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelPictureButtonLightPreview() = PixelPictureButtonPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelPictureButtonDarkPreview() = PixelPictureButtonPreview(darkTheme = true)

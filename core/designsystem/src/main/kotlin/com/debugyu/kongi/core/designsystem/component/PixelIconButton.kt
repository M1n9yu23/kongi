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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.icon.AppIcon
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticClick
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * A button that is only an icon, such as back in a [PixelTopBar] or edit at the end of a row.
 *
 * It draws nothing but the icon at rest. While pressed, a tile in the divider colour appears
 * behind the icon; while focused, a line is drawn around that tile. It takes at least a 48 dp
 * touch target and plays no haptic on the tap. [contentDescription] is required because the icon
 * is all there is to read out: say what the tap does, such as "Back" or "Edit habit". Drawn in
 * the soft text colour and not clickable when [enabled] is false.
 */
@Composable
fun PixelIconButton(
    icon: AppIcon,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val interactionSource = remember { MutableInteractionSource() }
    val click = rememberHapticClick(InteractionRole.IconAction, onClick)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = PixelIndication(
                    shape = shape,
                    focusColor = scheme.secondary,
                    pressFill = scheme.outlineVariant,
                ),
                enabled = enabled,
                role = Role.Button,
                onClick = click,
            )
            .pixelSize(IconButtonTokens.TILE_UNITS, IconButtonTokens.TILE_UNITS, shape.unit),
        contentAlignment = Alignment.Center,
    ) {
        // On the icon, as in a Material IconButton: the clickable merges it into the button, so
        // the button is read out as "<description>, Button" and disabled when it is.
        PixelIcon(
            icon = icon,
            contentDescription = contentDescription,
            tint = if (enabled) scheme.onSurface else scheme.onSurfaceVariant,
        )
    }
}

private object IconButtonTokens {
    /**
     * The pressed tile, 21 UI pixels square: the 15-cell icon with 3 pixels on each side, an odd
     * size so the icon's middle cell is the tile's middle. 42 dp, inside the 48 dp touch target.
     */
    const val TILE_UNITS = 21
}

@Composable
private fun PixelIconButtonPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelIconButton(icon = AppIcons.Back, contentDescription = "뒤로", onClick = {})
                PixelIconButton(icon = AppIcons.Edit, contentDescription = "수정", onClick = {})
                PixelIconButton(
                    icon = AppIcons.Delete,
                    contentDescription = "삭제",
                    onClick = {},
                    enabled = false,
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelIconButtonLightPreview() = PixelIconButtonPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelIconButtonDarkPreview() = PixelIconButtonPreview(darkTheme = true)

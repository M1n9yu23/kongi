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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.icon.AppIcon
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.pressOffset
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticClick
import com.debugyu.kongi.core.designsystem.interaction.rememberPressDepth
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/** The face and label colours of one button role while it is enabled. */
@Immutable
internal data class ActionButtonColors(val face: Color, val content: Color)

/**
 * The shared body of the button roles: a key with stepped corners and a one UI pixel border that
 * stands on a ledge and pushes down onto it while pressed. Only the roles are public, so a
 * screen picks what the button does, never how it looks. An [icon] stands before the text.
 *
 * When [enabled] is false it sits pushed in as a faint outline on the background colour with a
 * muted label, quieter than any enabled role, keeps its place in the semantics tree marked as
 * disabled, and ignores taps.
 */
@Composable
internal fun ActionButton(
    text: String,
    onClick: () -> Unit,
    colors: ActionButtonColors,
    role: InteractionRole,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: AppIcon? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val depth = rememberPressDepth(interactionSource)
    val click = rememberHapticClick(role, onClick)
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val face = if (enabled) colors.face else scheme.surface
    val content = if (enabled) colors.content else scheme.onSurfaceVariant
    val line = if (enabled) scheme.outline else scheme.outlineVariant
    Box(
        modifier = modifier
            .sizeIn(minWidth = ActionButtonTokens.MinSize, minHeight = ActionButtonTokens.MinSize)
            .clickable(
                interactionSource = interactionSource,
                indication = PixelIndication(shape = shape, focusColor = scheme.secondary),
                enabled = enabled,
                role = Role.Button,
                onClick = click,
            )
            .pixelLedge(shape, scheme.outline)
            .pressOffset(depth = if (enabled) depth else Pushed, travel = shape.unit)
            .pixelFrame(shape, face, line)
            .padding(
                horizontal = ActionButtonTokens.HorizontalPadding,
                vertical = ActionButtonTokens.VerticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(ActionButtonTokens.IconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) PixelIcon(icon = icon, contentDescription = null, tint = content)
            Text(
                text = text,
                color = content,
                style = AppTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private val Pushed: () -> Float = { 1f }

private object ActionButtonTokens {
    val MinSize = 48.dp
    val HorizontalPadding = 16.dp
    val VerticalPadding = 8.dp
    val IconGap = 6.dp
}

@Composable
private fun ActionButtonsPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PrimaryActionButton(text = "잎 주기", onClick = {})
                SecondaryActionButton(text = "나중에", onClick = {})
                SecondaryActionButton(text = "보내기", onClick = {}, icon = AppIcons.Share)
                DestructiveActionButton(text = "삭제", onClick = {})
                PrimaryActionButton(text = "잎 주기", onClick = {}, enabled = false)
                PrimaryActionButton(
                    text = "오늘의 습관을 모두 마치고 콩이에게 잎 주기",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun ActionButtonsLightPreview() = ActionButtonsPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun ActionButtonsDarkPreview() = ActionButtonsPreview(darkTheme = true)

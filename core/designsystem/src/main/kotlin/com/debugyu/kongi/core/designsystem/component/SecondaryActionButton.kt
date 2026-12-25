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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.debugyu.kongi.core.designsystem.icon.AppIcon
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * An action that sits next to the primary one or stands in for it when nothing on the screen is
 * the main thing to do, such as cancelling, skipping, or adding another habit.
 *
 * Behaves like [PrimaryActionButton] in a quieter colour: pushes down while pressed, plays no
 * haptic, and sits pushed in and greyed out when [enabled] is false. An [icon] stands before the text.
 */
@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: AppIcon? = null,
) {
    val scheme = AppTheme.colorScheme
    ActionButton(
        text = text,
        onClick = onClick,
        colors = ActionButtonColors(face = scheme.surfaceContainer, content = scheme.onSurface),
        role = InteractionRole.SecondaryAction,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
    )
}

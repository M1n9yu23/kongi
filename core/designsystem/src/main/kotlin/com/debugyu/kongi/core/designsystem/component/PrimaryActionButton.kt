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
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * The one most important action on a screen, such as feeding Kongi or saving a habit. Use at
 * most one per screen.
 *
 * Pushes down one UI pixel while pressed and plays no haptic on the tap: whether the action
 * worked is not known yet, so the caller plays the confirm haptic once it does. Sits pushed in,
 * greyed out and not clickable when [enabled] is false.
 */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = AppTheme.colorScheme
    ActionButton(
        text = text,
        onClick = onClick,
        colors = ActionButtonColors(face = scheme.primary, content = scheme.onPrimary),
        role = InteractionRole.PrimaryAction,
        modifier = modifier,
        enabled = enabled,
    )
}

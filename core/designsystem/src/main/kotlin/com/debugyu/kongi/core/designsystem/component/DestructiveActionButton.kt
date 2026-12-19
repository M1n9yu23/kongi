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
 * An action that deletes something for good, such as a habit and its record. Ask first with
 * [DestructiveConfirmDialog]; this button is usually that dialog's confirm button.
 *
 * Painted in the theme's error colour. Plays no haptic on the tap, since deleting on purpose is
 * not a failure. Sits pushed in and greyed out when [enabled] is false.
 */
@Composable
fun DestructiveActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = AppTheme.colorScheme
    ActionButton(
        text = text,
        onClick = onClick,
        colors = ActionButtonColors(face = scheme.error, content = scheme.onError),
        role = InteractionRole.DestructiveAction,
        modifier = modifier,
        enabled = enabled,
    )
}

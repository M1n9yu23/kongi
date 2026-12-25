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

/**
 * Asks before something is deleted for good, such as a habit and its whole record. Dialogs are
 * for decisions that cannot be undone; anything else stays on the screen.
 *
 * Shows [title], [message] saying what will be lost, a [dismissText] button that keeps
 * everything and a [confirmText] button in the destructive style. [onDismiss] runs on the
 * dismiss button, the back gesture and a tap outside the panel; [onConfirm] runs on the confirm
 * button. Neither closes the dialog by itself: the caller stops showing it.
 */
@Composable
fun DestructiveConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) = PixelDialog(title = title, message = message, onDismiss = onDismiss) {
    SecondaryActionButton(text = dismissText, onClick = onDismiss)
    DestructiveActionButton(text = confirmText, onClick = onConfirm)
}

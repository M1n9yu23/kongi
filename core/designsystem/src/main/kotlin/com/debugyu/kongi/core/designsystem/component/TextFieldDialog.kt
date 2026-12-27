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

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction

/**
 * Asks for one short text over the screen that shows it, such as another name for Kongi. For a
 * form of more than one field, use a screen.
 *
 * Shows [title], a [PixelTextField] editing [state] under [label] and ready to type in, a
 * [dismissText] button that changes nothing and a [confirmText] button in the primary style.
 * [errorText] and [maxLength] are the field's. [onConfirm] runs on the confirm button and the
 * keyboard's done key; [onDismiss] runs on the dismiss button, the back gesture and a tap outside
 * the panel. Neither closes the dialog by itself: the caller stops showing it, or sets [errorText]
 * and keeps it open.
 */
@Composable
fun TextFieldDialog(
    title: String,
    state: TextFieldState,
    label: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    errorText: String? = null,
    maxLength: Int? = null,
) = PixelDialog(
    title = title,
    onDismiss = onDismiss,
    buttons = {
        SecondaryActionButton(text = dismissText, onClick = onDismiss)
        PrimaryActionButton(text = confirmText, onClick = onConfirm)
    },
) {
    FocusedTextField(state, label, errorText, maxLength, onConfirm)
}

/** The dialog's field, which takes the focus and so opens the keyboard as the dialog appears. */
@Composable
private fun FocusedTextField(
    state: TextFieldState,
    label: String,
    errorText: String?,
    maxLength: Int?,
    onDone: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
    PixelTextField(
        state = state,
        label = label,
        modifier = Modifier.focusRequester(focusRequester),
        errorText = errorText,
        maxLength = maxLength,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = { onDone() },
    )
}

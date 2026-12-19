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

package com.debugyu.kongi.core.designsystem.interaction

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** What a pressable component does for the user, which decides the haptic it plays on a tap. */
internal enum class InteractionRole {
    PrimaryAction,
    SecondaryAction,
    DestructiveAction,
    PressableSurface,
    IconAction,
}

/**
 * Returns [onClick] wrapped with the haptic that [role] plays on a tap, if any.
 *
 * The returned lambda stays the same across recompositions and always calls the latest
 * [onClick], so a component receiving it can still skip.
 */
@Composable
internal fun rememberHapticClick(role: InteractionRole, onClick: () -> Unit): () -> Unit {
    val haptics = LocalHapticFeedback.current
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(haptics, role) {
        val type = role.tapHaptic()
        val click: () -> Unit = {
            type?.let(haptics::performHapticFeedback)
            currentOnClick()
        }
        click
    }
}

/**
 * Returns [onValueChange] wrapped with [HapticFeedbackType.ToggleOn] or
 * [HapticFeedbackType.ToggleOff], picked by the new value.
 */
@Composable
internal fun rememberHapticToggle(onValueChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val haptics = LocalHapticFeedback.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    return remember(haptics) {
        val toggle: (Boolean) -> Unit = { value ->
            haptics.performHapticFeedback(toggleHaptic(value))
            currentOnValueChange(value)
        }
        toggle
    }
}

/**
 * The haptic for a tap, or null for none. A plain tap plays nothing: whether a primary action
 * succeeded is not known yet when it is tapped, so its caller plays
 * [HapticFeedbackType.Confirm] once the outcome arrives; destroying is not a failure, so it is
 * not [HapticFeedbackType.Reject]. Exhaustive on purpose: a new role does not compile until its
 * haptic is chosen.
 */
internal fun InteractionRole.tapHaptic(): HapticFeedbackType? = when (this) {
    InteractionRole.PrimaryAction -> null
    InteractionRole.SecondaryAction -> null
    InteractionRole.DestructiveAction -> null
    InteractionRole.PressableSurface -> null
    InteractionRole.IconAction -> null
}

internal fun toggleHaptic(newValue: Boolean): HapticFeedbackType =
    if (newValue) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff

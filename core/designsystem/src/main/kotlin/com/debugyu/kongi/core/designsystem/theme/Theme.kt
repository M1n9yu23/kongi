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

package com.debugyu.kongi.core.designsystem.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.pixelart.ArtColors

/**
 * The app's theme. Every screen, preview and screenshot test draws inside it, and reads its
 * values through the [AppTheme] object.
 *
 * [darkTheme] defaults to the system setting, the same one the activity's edge-to-edge setup
 * reads to pick light or dark system bar icons, so the icons stay visible on the background.
 * There is no dynamic colour: the pixel art needs its own fixed palette.
 *
 * Pressable things that do not pick an indication, such as a row made `toggleable`, show the
 * pixel indication instead of Material's ripple: a thicker border while pressed and a line
 * around them while focused.
 *
 * When [hapticsEnabled] is false, every haptic played inside the theme through
 * `LocalHapticFeedback` is dropped, so turning vibration off in the app's settings silences every
 * control and screen at once, without each one checking the setting.
 *
 * Typography is rebuilt when the density or the font scale changes, because sizes are snapped
 * to whole device pixels.
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    hapticsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val haptics = if (hapticsEnabled) LocalHapticFeedback.current else SilentHapticFeedback
    val typography = remember(density) { pixelTypography(density) }
    val colors = if (darkTheme) DarkColors else LightColors
    val shapes = PixelShapes()
    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalMotion provides Motion(),
        LocalPixelShapes provides shapes,
        LocalHapticFeedback provides haptics,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            shapes = SquareMaterialShapes,
        ) {
            // Inside MaterialTheme, which provides its ripple as the default indication.
            CompositionLocalProvider(
                LocalIndication provides PixelIndication(
                    shape = shapes.panel,
                    focusColor = colors.secondary,
                    pressColor = colors.outline,
                ),
                content = content,
            )
        }
    }
}

/** Haptics for when the user has turned vibration off: plays nothing. */
private object SilentHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

/** The theme's values, for code inside [AppTheme]. */
object AppTheme {
    val colorScheme: ColorScheme
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    /** Pixel font styles, for titles, habit names, buttons, numbers and short lines. */
    val typography: Typography
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography

    /** System font style for text longer than two or three lines. */
    val proseTextStyle: TextStyle
        @Composable @ReadOnlyComposable
        get() = ProseTextStyle

    val shapes: PixelShapes
        @Composable @ReadOnlyComposable
        get() = LocalPixelShapes.current

    val spacing: Spacing
        @Composable @ReadOnlyComposable
        get() = LocalSpacing.current

    val motion: Motion
        @Composable @ReadOnlyComposable
        get() = LocalMotion.current

    /** Colours for sprites and icons, the same in both themes. */
    val artColors: ArtColors
        @Composable @ReadOnlyComposable
        get() = ArtColors.Grove
}

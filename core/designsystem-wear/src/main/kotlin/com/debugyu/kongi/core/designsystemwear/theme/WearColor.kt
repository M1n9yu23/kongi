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

package com.debugyu.kongi.core.designsystemwear.theme

import androidx.wear.compose.material3.ColorScheme
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.ScreenColors

/**
 * The phone's "night grove" colours on the watch, which has only a dark theme.
 *
 * The background is the darkest night colour rather than the phone's background, so most of an
 * OLED screen stays nearly off, and the background and surface colours step up from it for containers.
 * Every slot is set, including the dim variants no component of ours asks for, so that a Wear
 * component used without a colour still draws in the palette instead of Wear's baseline.
 */
@OptIn(InternalPaletteApi::class)
internal val WearColors: ColorScheme = with(ScreenColors) {
    val art = ArtColors.Grove
    ColorScheme(
        primary = Firefly,
        primaryDim = Firefly,
        primaryContainer = art.leafDark,
        onPrimary = Midnight,
        onPrimaryContainer = MoonCream,
        secondary = Sky,
        secondaryDim = Sky,
        secondaryContainer = NightSurface,
        onSecondary = Midnight,
        onSecondaryContainer = MoonCream,
        tertiary = art.tan,
        tertiaryDim = art.tan,
        tertiaryContainer = art.furSheen,
        onTertiary = Midnight,
        onTertiaryContainer = MoonCream,
        surfaceContainerLow = Midnight,
        surfaceContainer = NightSurface,
        surfaceContainerHigh = NightDivider,
        onSurface = MoonCream,
        onSurfaceVariant = Dusk,
        outline = Dusk,
        outlineVariant = NightDivider,
        background = NightLine,
        onBackground = MoonCream,
        error = art.blush,
        errorDim = art.blush,
        errorContainer = NightSurface,
        onError = Midnight,
        onErrorContainer = art.blush,
    )
}

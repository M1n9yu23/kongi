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

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.ScreenColors

/**
 * Every colour the app draws with. Pixel art reads as pixel art only with a small fixed palette,
 * so a new colour is added here, as a design decision, and never mixed at a call site.
 *
 * Internal so that other modules can only reach a colour through its role in [AppTheme]. The
 * values come from [ArtColors] and [ScreenColors], which the watch theme reads too.
 */
@OptIn(InternalPaletteApi::class)
internal object Palette {
    // Art colours, shared by both themes and by the sprites. Their values are the art colours,
    // so that a sprite and the screen around it can never drift apart.
    val Ink = ArtColors.Grove.ink
    val Tan = ArtColors.Grove.tan
    val TanShade = ArtColors.Grove.tanShade
    val Cream = ArtColors.Grove.cream
    val Blush = ArtColors.Grove.blush
    val Leaf = ArtColors.Grove.leaf
    val Moss = ArtColors.Grove.leafDark
    val LeafLight = ArtColors.Grove.leafLight
    val Coral = ArtColors.Grove.coral
    val Gold = ArtColors.Grove.gold
    val Blue = ArtColors.Grove.blue
    val BlueDark = ArtColors.Grove.blueDark
    val Fur = ArtColors.Grove.fur
    val FurShade = ArtColors.Grove.furShade
    val FurSheen = ArtColors.Grove.furSheen

    // Cream paper, the light theme.
    val Parchment = ScreenColors.Parchment
    val Bark = ScreenColors.Bark
    val Straw = ScreenColors.Straw
    val Brick = ScreenColors.Brick

    // Night grove, the dark theme, shared with the watch.
    val Midnight = ScreenColors.Midnight
    val NightSurface = ScreenColors.NightSurface
    val NightLine = ScreenColors.NightLine
    val NightDivider = ScreenColors.NightDivider
    val MoonCream = ScreenColors.MoonCream
    val Dusk = ScreenColors.Dusk
    val Firefly = ScreenColors.Firefly
    val Sky = ScreenColors.Sky

    val all: Set<Color> = setOf(
        Ink, Tan, TanShade, Cream, Blush, Leaf, Moss, LeafLight, Coral, Gold, Blue, BlueDark,
        Fur, FurShade, FurSheen,
        Parchment, Bark, Straw, Brick,
        Midnight, NightSurface, NightLine, NightDivider, MoonCream, Dusk, Firefly, Sky,
    )
}

/**
 * Every slot is set, including the ones no component of ours reads, so that a Material
 * component used by mistake still draws in palette colours instead of the baseline purple.
 * [ColorScheme.surfaceTint] is the surface itself, so tonal elevation cannot blend a new colour.
 * The fixed colours stay the same in both themes, as Material defines them.
 */
internal val LightColors: ColorScheme = with(Palette) {
    lightColorScheme(
        primary = Moss,
        onPrimary = Cream,
        primaryContainer = LeafLight,
        onPrimaryContainer = Ink,
        inversePrimary = LeafLight,
        secondary = BlueDark,
        onSecondary = Cream,
        secondaryContainer = Parchment,
        onSecondaryContainer = Ink,
        tertiary = FurSheen,
        onTertiary = Cream,
        tertiaryContainer = Tan,
        onTertiaryContainer = Ink,
        background = Cream,
        onBackground = Ink,
        surface = Cream,
        onSurface = Ink,
        surfaceVariant = Parchment,
        onSurfaceVariant = Bark,
        surfaceTint = Cream,
        inverseSurface = Ink,
        inverseOnSurface = Cream,
        error = Brick,
        onError = Cream,
        errorContainer = Parchment,
        onErrorContainer = Brick,
        outline = Ink,
        outlineVariant = Straw,
        scrim = Ink,
        surfaceBright = Cream,
        surfaceContainer = Parchment,
        surfaceContainerHigh = Parchment,
        surfaceContainerHighest = Straw,
        surfaceContainerLow = Parchment,
        surfaceContainerLowest = Cream,
        surfaceDim = Straw,
        primaryFixed = LeafLight,
        primaryFixedDim = Leaf,
        onPrimaryFixed = Ink,
        onPrimaryFixedVariant = Moss,
        secondaryFixed = Parchment,
        secondaryFixedDim = Straw,
        onSecondaryFixed = Ink,
        onSecondaryFixedVariant = BlueDark,
        tertiaryFixed = Tan,
        tertiaryFixedDim = TanShade,
        onTertiaryFixed = Ink,
        onTertiaryFixedVariant = FurSheen,
    )
}

/**
 * The dark counterpart of [LightColors], with the same rule that every slot is set.
 *
 * Frames use [Palette.Dusk] rather than a line darker than the background: a dark line cannot
 * reach the 3:1 contrast that a control's boundary needs against the night background.
 */
internal val DarkColors: ColorScheme = with(Palette) {
    darkColorScheme(
        primary = Firefly,
        onPrimary = Midnight,
        primaryContainer = Moss,
        onPrimaryContainer = MoonCream,
        inversePrimary = Moss,
        secondary = Sky,
        onSecondary = Midnight,
        secondaryContainer = NightSurface,
        onSecondaryContainer = MoonCream,
        tertiary = Tan,
        onTertiary = Midnight,
        tertiaryContainer = FurSheen,
        onTertiaryContainer = MoonCream,
        background = Midnight,
        onBackground = MoonCream,
        surface = Midnight,
        onSurface = MoonCream,
        surfaceVariant = NightSurface,
        onSurfaceVariant = Dusk,
        surfaceTint = Midnight,
        inverseSurface = MoonCream,
        inverseOnSurface = Midnight,
        error = Blush,
        onError = Midnight,
        errorContainer = NightSurface,
        onErrorContainer = Blush,
        outline = Dusk,
        outlineVariant = NightDivider,
        scrim = NightLine,
        surfaceBright = NightSurface,
        surfaceContainer = NightSurface,
        surfaceContainerHigh = NightSurface,
        surfaceContainerHighest = NightDivider,
        surfaceContainerLow = NightSurface,
        surfaceContainerLowest = NightLine,
        surfaceDim = Midnight,
        primaryFixed = LeafLight,
        primaryFixedDim = Leaf,
        onPrimaryFixed = Ink,
        onPrimaryFixedVariant = Moss,
        secondaryFixed = Parchment,
        secondaryFixedDim = Straw,
        onSecondaryFixed = Ink,
        onSecondaryFixedVariant = BlueDark,
        tertiaryFixed = Tan,
        tertiaryFixedDim = TanShade,
        onTertiaryFixed = Ink,
        onTertiaryFixedVariant = FurSheen,
    )
}

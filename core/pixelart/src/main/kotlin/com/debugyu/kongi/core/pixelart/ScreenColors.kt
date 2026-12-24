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

package com.debugyu.kongi.core.pixelart

import androidx.compose.ui.graphics.Color

/**
 * Marks the raw screen and scene colours, which only the phone and watch design systems, the
 * painted scenes of Kongi's house and the art of Kongi itself may read.
 *
 * Every other module reaches a colour through its role in a theme, so a screen cannot pick a
 * shade the theme did not give it. A scene is a picture and has no roles: its night is painted in
 * the night theme's own colours, so that the two belong together. The colours live in this module
 * only because both design systems need them and the watch cannot depend on the phone's.
 */
@RequiresOptIn(
    message = "Raw palette colour. Read colours through AppTheme or WearAppTheme instead.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.PROPERTY)
annotation class InternalPaletteApi

/**
 * The colours of the screens around the art: paper and lines for the light "cream grove"
 * theme, a night sky and its lights for the dark "night grove" theme. The watch uses the night colours only.
 *
 * Each theme was picked on its own, not inverted from the other. The art colours both themes
 * share are in [ArtColors].
 */
@InternalPaletteApi
object ScreenColors {
    val Parchment: Color = Color(0xFFEBDFC2)
    val Bark: Color = Color(0xFF6B5545)
    val Straw: Color = Color(0xFFD9C9A3)
    val Brick: Color = Color(0xFFA8402F)

    val Midnight: Color = Color(0xFF1D2136)
    val NightSurface: Color = Color(0xFF282D48)
    val NightLine: Color = Color(0xFF0F1120)
    val NightDivider: Color = Color(0xFF383E60)
    val MoonCream: Color = Color(0xFFEFE6CF)
    val Dusk: Color = Color(0xFFA7A2BA)
    val Firefly: Color = Color(0xFFE3DA6B)
    val Sky: Color = Color(0xFF7CC0EC)
}

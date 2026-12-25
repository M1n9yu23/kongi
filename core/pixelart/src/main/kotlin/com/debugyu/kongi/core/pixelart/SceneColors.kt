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
 * The colours only pictures are painted in, on top of the [ArtColors]: the wood, stone and weather
 * of the scenes of Kongi's house, and of what Kongi holds in them.
 *
 * Kept apart from [ScreenColors] because no component may use them.
 */
@InternalPaletteApi
object SceneColors {
    val Wood = Color(0xFFA8703F)
    val WoodDark = Color(0xFF7A4B2E)
    val Moss = Color(0xFFC6CF9F)
    val MossShade = Color(0xFFAFBC85)
    val Stone = Color(0xFFB1AD9A)
    val StoneDark = Color(0xFF827F74)
    val SkyPale = Color(0xFFCDE9EC)
    val SkyDay = Color(0xFF9FD4EA)
    val Mist = Color(0xFF9CCBB0)
    val Rain = Color(0xFF8FA6B5)
    val RainPale = Color(0xFFB7C8CE)
    val LampGlow = Color(0xFF7A7450)
    val LampRose = Color(0xFF8A5F55)
    val SunWall = Color(0xFFE4E3BE)
    val Petal = Color(0xFFF6C9C4)
    val Haze = Color(0xFFDDEAE6)
    val Peach = Color(0xFFF3BE94)
    val Plum = Color(0xFF84618A)
    val NightMoss = Color(0xFF46536A)
    val NightMossShade = Color(0xFF3A455C)
    val NightWood = Color(0xFF6E5058)
    val NightWoodDark = Color(0xFF4B3947)
    val NightLeaf = Color(0xFF4E7F62)
    val NightLeafDark = Color(0xFF2C4A4C)
}

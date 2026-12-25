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

package com.debugyu.kongi.ui.postcard

import androidx.compose.ui.graphics.Color
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.SceneColors
import com.debugyu.kongi.core.pixelart.ScreenColors
import com.debugyu.kongi.ui.pet.KongiPicture

/**
 * The colours the pictures of postcards are painted in: those Kongi is drawn in, under the same
 * symbols, and [added] ones for the places it goes to.
 */
@OptIn(InternalPaletteApi::class)
internal object PostcardColors {
    private val Art = ArtColors.Grove

    /** The colour of each symbol Kongi's own art does not have. */
    val added: Map<Char, Color> = mapOf(
        'h' to Art.cream,
        'b' to Art.tan,
        's' to Art.tanShade,
        'w' to Art.blue,
        'i' to ScreenColors.Bark,
        'r' to ScreenColors.Brick,
        '0' to ScreenColors.Midnight,
        '1' to ScreenColors.NightSurface,
        '2' to ScreenColors.NightDivider,
        'v' to ScreenColors.MoonCream,
        'z' to ScreenColors.Dusk,
        'u' to ScreenColors.Firefly,
        'c' to ScreenColors.Sky,
        'd' to SceneColors.Wood,
        'D' to SceneColors.WoodDark,
        'M' to SceneColors.MossShade,
        't' to SceneColors.Stone,
        'T' to SceneColors.StoneDark,
        'S' to SceneColors.SkyPale,
        'C' to SceneColors.SkyDay,
        'H' to SceneColors.Mist,
        'R' to SceneColors.Rain,
        'K' to SceneColors.RainPale,
        'L' to SceneColors.LampGlow,
        'B' to SceneColors.Petal,
        'P' to SceneColors.Peach,
        'V' to SceneColors.Plum,
        '3' to SceneColors.NightMoss,
        '4' to SceneColors.NightMossShade,
        '5' to SceneColors.NightWood,
        '6' to SceneColors.NightWoodDark,
        '7' to SceneColors.NightLeaf,
        '8' to SceneColors.NightLeafDark,
    )

    val palette: PixelPalette = PixelPalette(KongiPicture.colors + added)
}

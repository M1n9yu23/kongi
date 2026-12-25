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

package com.debugyu.kongi.ui.pet

import androidx.compose.ui.graphics.Color
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.SceneColors
import com.debugyu.kongi.core.pixelart.ScreenColors

/**
 * The colours of what Kongi wears, holds and has around it at home, and the art every stage shares.
 *
 * Symbols are those of [KongiArt] and `h` paper, `e` bar and ferrule, `b` pale wood, `s` twigs and
 * lines of writing, `d` wood, `D` dark wood, `T` iron, `r` dark red, `w` water, and `c` the edge of
 * foam, bubbles and water.
 */
@OptIn(InternalPaletteApi::class)
internal object KongiActArt {
    /** The colour of each symbol the grids of an act use. */
    val colors: Map<Char, Color> = KongiArt.colors + with(ArtColors.Grove) {
        mapOf(
            'h' to cream,
            'e' to ScreenColors.Straw,
            'b' to tan,
            's' to tanShade,
            'd' to SceneColors.Wood,
            'D' to SceneColors.WoodDark,
            'T' to SceneColors.StoneDark,
            'r' to ScreenColors.Brick,
            'w' to blue,
            'c' to ScreenColors.Sky,
        )
    }

    val palette: PixelPalette = PixelPalette(colors)

    /**
     * [palette] for a dark ground, such as a scene at night. The letters Kongi snores and the notes
     * it hears have no outline to set them off, so they are lighter there.
     */
    val paletteOnDark: PixelPalette = PixelPalette(colors + ('W' to ScreenColors.Sky))

    /** The nose alone, for a face with its mouth pressed shut. */
    val Nose: PixelGrid = PixelGrid.parse(
        """
            ...................oo...................
        """,
    )
}

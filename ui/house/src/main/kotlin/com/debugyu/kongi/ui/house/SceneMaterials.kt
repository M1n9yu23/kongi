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

package com.debugyu.kongi.ui.house

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.SceneColors
import com.debugyu.kongi.core.pixelart.ScreenColors

/**
 * The colour of every material in one light.
 *
 * Scene art names what a pixel is made of, not its colour, so that night falls by swapping this
 * table instead of laying a dark film over the picture, which would mix colours outside the
 * palette. Symbols, by what they stand for:
 *
 * - Sky: `1` top, `2` middle and `3` bottom band, `v` sun, moon, stars and clouds, `K` cloud bank.
 * - Far away: `H` hills and bamboo in the haze, `J` a near hill.
 * - Plants: `g` leaf, `G` dark leaf, `l` light leaf, `q` grass, `Q` grass tufts, `B` and `P` petals.
 * - Wood: `d` wood, `D` dark wood, `s` planks and sand grains, `b` pale wood, sand and dirt.
 * - Rooms: `m` wall, `M` its pattern, `x` floorboards, `X` the gaps between them, `h` cloth and
 *   paper, `e` straw, `i` the dark inside of a shelf.
 * - Wallpaper: `4` sky and `5` its clouds, `6` behind flowers, `7` their petals and `8` their
 *   middle, `9` mulberry paper and `j` the leaves in it, `k` wooden panels and `U` the gaps between
 *   them.
 * - Floors: `I` dark floorboards and `O` the gaps between them, `Y` and `Z` tiles, `z` oiled paper
 *   and `~` its seams.
 * - Stone: `t` stone, `T` dark stone, `A` stepping stone.
 * - Water: `w` water, `W` deep water, `c` ripples, `F` ice, `N` foam, glints, raindrops and
 *   steam.
 * - Snow: `E` snow, `C` its shade.
 * - Paint and light: `n` white, `a` its shade, `f` red, `r` dark red, `y` yellow, `u` flame,
 *   `p` pink, `L` lantern paper, `S` wall in the sun.
 * - In the air: `F` fog and the top of a raindrop, `V` a shooting star and the middle of a firefly,
 *   `R` the green light around it.
 * - `o` is the outline, and `.` lets what is behind show through.
 *
 * @property colors the colour of each symbol.
 */
@OptIn(InternalPaletteApi::class)
internal class SceneMaterials private constructor(val colors: Map<Char, Color>) {

    private val argb = IntArray(SYMBOL_LIMIT).also { table ->
        colors.forEach { (symbol, color) -> table[symbol.code] = color.toArgb() }
    }

    /** The symbols this table has a colour for. */
    val symbols: Set<Char> get() = colors.keys

    /** Every colour this table paints with. */
    val palette: Set<Color> get() = colors.values.toSet()

    /**
     * Returns the ARGB colour of [symbol], or 0 for an empty pixel. Throws
     * [IllegalArgumentException] for a symbol that is not a material.
     */
    fun argbOf(symbol: Char): Int {
        val color = argb.getOrElse(symbol.code) { 0 }
        require(color != 0 || symbol == PixelGrid.TRANSPARENT) { "'$symbol' is not a material" }
        return color
    }

    private fun with(vararg changes: Pair<Char, Color>) = SceneMaterials(colors + changes)

    companion object {
        private const val SYMBOL_LIMIT = 128
        private val Art = ArtColors.Grove

        private val Day = SceneMaterials(
            mapOf(
                '1' to ScreenColors.Sky,
                '2' to SceneColors.SkyDay,
                '3' to SceneColors.SkyPale,
                'v' to Art.fur,
                'K' to SceneColors.RainPale,
                'H' to SceneColors.Mist,
                'J' to Art.leaf,
                'g' to Art.leaf,
                'G' to Art.leafDark,
                'l' to Art.leafLight,
                'q' to Art.leafLight,
                'Q' to Art.leaf,
                'B' to SceneColors.Petal,
                'P' to Art.fur,
                'd' to SceneColors.Wood,
                'D' to SceneColors.WoodDark,
                's' to Art.tanShade,
                'b' to Art.tan,
                'm' to SceneColors.Moss,
                'M' to SceneColors.MossShade,
                'x' to Art.tanShade,
                'X' to SceneColors.Wood,
                'h' to Art.cream,
                'e' to ScreenColors.Straw,
                'i' to ScreenColors.Bark,
                't' to SceneColors.Stone,
                'T' to SceneColors.StoneDark,
                'A' to SceneColors.Stone,
                'w' to Art.blue,
                'W' to Art.blueDark,
                'c' to ScreenColors.Sky,
                'F' to SceneColors.SkyPale,
                'N' to Art.fur,
                'E' to Art.fur,
                'C' to Art.furShade,
                'n' to Art.fur,
                'a' to Art.furShade,
                'f' to Art.coral,
                'r' to ScreenColors.Brick,
                'y' to Art.gold,
                'u' to ScreenColors.Firefly,
                'p' to Art.blush,
                'L' to Art.fur,
                'S' to SceneColors.SunWall,
                'V' to Art.cream,
                'R' to Art.leaf,
                '4' to SceneColors.SkyPale,
                '5' to Art.fur,
                '6' to SceneColors.Petal,
                '7' to Art.fur,
                '8' to Art.blush,
                '9' to ScreenColors.Parchment,
                'j' to ScreenColors.Straw,
                'k' to SceneColors.Wood,
                'U' to SceneColors.WoodDark,
                'I' to SceneColors.Wood,
                'O' to SceneColors.WoodDark,
                'Y' to Art.cream,
                'Z' to SceneColors.Mist,
                'z' to Art.tan,
                '~' to Art.tanShade,
                'o' to Art.ink,
            ),
        )

        private val Morning = Day.with(
            '1' to SceneColors.SkyPale,
            '2' to Art.cream,
            '3' to SceneColors.Peach,
            'v' to Art.gold,
            'F' to Art.fur,
        )

        private val Dusk = Day.with(
            '1' to SceneColors.Plum,
            '2' to Art.blush,
            '3' to SceneColors.Peach,
            'v' to Art.gold,
            'H' to SceneColors.Plum,
            'J' to Art.leafDark,
            'q' to SceneColors.MossShade,
            'm' to Art.tan,
            'M' to ScreenColors.Straw,
            'F' to SceneColors.Peach,
            'E' to SceneColors.Petal,
            'C' to Art.blush,
            'L' to ScreenColors.Firefly,
            '4' to SceneColors.Petal,
            '5' to Art.cream,
            '6' to SceneColors.Peach,
            '7' to Art.cream,
            '9' to Art.tan,
            'j' to Art.tanShade,
            'Y' to Art.tan,
            'Z' to SceneColors.MossShade,
        )

        private val Night = Day.with(
            '1' to ScreenColors.Midnight,
            '2' to ScreenColors.NightSurface,
            '3' to ScreenColors.NightDivider,
            'v' to ScreenColors.MoonCream,
            'H' to ScreenColors.NightDivider,
            'J' to SceneColors.NightLeafDark,
            'g' to SceneColors.NightLeaf,
            'G' to SceneColors.NightLeafDark,
            'l' to Art.leaf,
            'q' to SceneColors.NightLeaf,
            'Q' to SceneColors.NightLeafDark,
            'P' to Art.furShade,
            'd' to SceneColors.NightWood,
            'D' to SceneColors.NightWoodDark,
            's' to SceneColors.StoneDark,
            'b' to ScreenColors.Dusk,
            'm' to SceneColors.NightMoss,
            'M' to SceneColors.NightMossShade,
            'x' to SceneColors.NightWood,
            'X' to SceneColors.NightWoodDark,
            'h' to ScreenColors.Dusk,
            'e' to SceneColors.StoneDark,
            't' to SceneColors.NightMoss,
            'T' to SceneColors.NightMossShade,
            'A' to SceneColors.StoneDark,
            'w' to Art.blueDark,
            'W' to ScreenColors.NightDivider,
            'F' to ScreenColors.Dusk,
            'E' to ScreenColors.Dusk,
            'C' to SceneColors.StoneDark,
            'n' to Art.furShade,
            'a' to ScreenColors.Dusk,
            'f' to ScreenColors.Brick,
            'r' to SceneColors.NightWoodDark,
            'y' to Art.tanShade,
            'p' to SceneColors.Plum,
            'L' to ScreenColors.Firefly,
            '4' to ScreenColors.NightDivider,
            '5' to SceneColors.NightMoss,
            '6' to SceneColors.NightWoodDark,
            '7' to SceneColors.NightWood,
            '8' to SceneColors.Plum,
            '9' to SceneColors.NightMoss,
            'j' to SceneColors.NightMossShade,
            'k' to SceneColors.NightWood,
            'U' to SceneColors.NightWoodDark,
            'I' to SceneColors.NightWoodDark,
            'O' to Art.ink,
            'Y' to SceneColors.NightMoss,
            'Z' to SceneColors.NightMossShade,
            'z' to ScreenColors.Bark,
            '~' to SceneColors.NightWoodDark,
        )

        private val Cloudy = Day.with(
            '1' to SceneColors.Rain,
            '2' to SceneColors.RainPale,
            'v' to SceneColors.SkyPale,
            'q' to Art.leaf,
            'Q' to Art.leafDark,
        )

        private val Misty = Day.with(
            '1' to SceneColors.SkyPale,
            '2' to SceneColors.SkyPale,
            '3' to Art.cream,
            'J' to SceneColors.Mist,
            'g' to Art.leafLight,
            'G' to Art.leaf,
            'q' to SceneColors.MossShade,
            'F' to Art.fur,
        )

        /**
         * What the glow of a lamp or a fire falls on at night: warmer and darker than by day.
         * The sky, the far hills and open water stay as dark as the night around them, because the
         * glow does not reach that far.
         */
        val Lamplit: SceneMaterials = Day.with(
            '1' to ScreenColors.Midnight,
            '2' to ScreenColors.NightSurface,
            '3' to ScreenColors.NightDivider,
            'v' to ScreenColors.MoonCream,
            'H' to ScreenColors.NightDivider,
            'J' to SceneColors.NightLeafDark,
            'w' to Art.blueDark,
            'W' to ScreenColors.NightDivider,
            'q' to SceneColors.LampGlow,
            'Q' to Art.leafDark,
            'd' to SceneColors.WoodDark,
            'D' to Art.furSheen,
            'm' to SceneColors.LampGlow,
            'M' to ScreenColors.Bark,
            'x' to SceneColors.Wood,
            'X' to SceneColors.WoodDark,
            'h' to Art.tan,
            't' to SceneColors.StoneDark,
            'T' to Art.furSheen,
            'A' to SceneColors.StoneDark,
            'F' to ScreenColors.Dusk,
            'E' to Art.tan,
            'C' to Art.tanShade,
            'n' to Art.cream,
            'L' to ScreenColors.Firefly,
            '4' to SceneColors.LampGlow,
            '5' to SceneColors.StoneDark,
            '6' to SceneColors.LampRose,
            '7' to Art.tanShade,
            '9' to SceneColors.LampGlow,
            'j' to ScreenColors.Bark,
            'k' to SceneColors.WoodDark,
            'U' to Art.furSheen,
            'I' to SceneColors.WoodDark,
            'O' to Art.furSheen,
            'Y' to SceneColors.StoneDark,
            'Z' to SceneColors.LampGlow,
            'z' to SceneColors.Wood,
            '~' to SceneColors.WoodDark,
        )

        /**
         * What fog does to a colour: the dark ones go, and what is left is close to the sky. The
         * colours it leaves alone are of things that never stand far enough away.
         */
        private val PaleFog = arrayOf(
            '1' to SceneColors.SkyPale,
            '2' to SceneColors.SkyPale,
            '3' to SceneColors.SkyPale,
            'v' to Art.fur,
            'H' to SceneColors.Haze,
            'J' to SceneColors.RainPale,
            'l' to SceneColors.Haze,
            'g' to SceneColors.RainPale,
            'G' to SceneColors.Mist,
            'q' to SceneColors.MossShade,
            'Q' to SceneColors.Mist,
            'd' to SceneColors.RainPale,
            'D' to SceneColors.Stone,
            't' to SceneColors.Haze,
            'T' to SceneColors.RainPale,
            'F' to Art.fur,
            'E' to SceneColors.Haze,
            'L' to Art.fur,
            'o' to SceneColors.Rain,
        )

        /** Fog with the low sun in it. The sky keeps its colours. */
        private val DuskFog = arrayOf(
            'v' to SceneColors.Peach,
            'H' to Art.blush,
            'J' to SceneColors.Plum,
            'l' to SceneColors.Petal,
            'g' to SceneColors.Peach,
            'G' to Art.blush,
            'd' to Art.blush,
            'D' to SceneColors.Plum,
            't' to SceneColors.Peach,
            'T' to Art.blush,
            'o' to SceneColors.Plum,
        )

        /** Fog in the dark, which only lamps shine through. */
        private val NightFog = arrayOf(
            '1' to ScreenColors.NightDivider,
            '2' to ScreenColors.NightDivider,
            '3' to ScreenColors.NightDivider,
            'v' to ScreenColors.Dusk,
            'H' to SceneColors.NightMossShade,
            'J' to SceneColors.NightMossShade,
            'l' to SceneColors.NightMoss,
            'g' to SceneColors.NightMoss,
            'G' to SceneColors.NightMossShade,
            'q' to SceneColors.NightMoss,
            'Q' to SceneColors.NightMossShade,
            'd' to SceneColors.NightMoss,
            'D' to SceneColors.NightMossShade,
            'o' to ScreenColors.NightSurface,
        )

        private val Foggy = SceneLight.entries.associateWith { light ->
            val fog = when (light) {
                SceneLight.Dusk -> DuskFog
                SceneLight.Night -> NightFog
                else -> PaleFog
            }
            of(light).with(*fog)
        }

        /** Returns the colours of everything in [light] that stands behind fog. */
        fun inFog(light: SceneLight): SceneMaterials = Foggy.getValue(light)

        /** Returns the colours of everything in [light], away from any lantern. */
        fun of(light: SceneLight): SceneMaterials = when (light) {
            SceneLight.Morning -> Morning
            SceneLight.Day -> Day
            SceneLight.Dusk -> Dusk
            SceneLight.Night -> Night
            SceneLight.Cloudy -> Cloudy
            SceneLight.Misty -> Misty
        }

        /** Like [of], but for things in a room, where the fog that pales a yard does not reach. */
        fun indoors(light: SceneLight): SceneMaterials =
            if (light == SceneLight.Misty) Day else of(light)
    }
}

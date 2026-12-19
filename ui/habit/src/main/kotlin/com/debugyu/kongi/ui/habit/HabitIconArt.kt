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

package com.debugyu.kongi.ui.habit

import androidx.compose.ui.graphics.Color
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.domain.habit.model.HabitIcon

/**
 * The habit icons as [SIZE] by [SIZE] grids of art pixels, painted in the same colours as Kongi.
 *
 * Every icon has an ink outline and is centred in its grid, about eleven pixels across, so icons
 * of different shapes look the same size side by side. Thin parts such as arms and rays are
 * painted in a fill colour rather than in ink alone, so that they stay visible on the dark
 * theme's background.
 *
 * Symbols: `o` ink, `b` tan, `s` tan shade, `h` cream, `p` blush, `g` leaf, `G` leaf dark, `l` leaf
 * light, `f` coral, `y` gold, `w` blue, `W` blue dark, and `.` empty.
 */
internal object HabitIconArt {
    const val SIZE = 13

    /** The colour of each symbol the icons use. */
    val colors: Map<Char, Color> = with(ArtColors.Grove) {
        mapOf(
            'o' to ink,
            'b' to tan,
            's' to tanShade,
            'h' to cream,
            'p' to blush,
            'g' to leaf,
            'G' to leafDark,
            'l' to leafLight,
            'f' to coral,
            'y' to gold,
            'w' to blue,
            'W' to blueDark,
        )
    }

    val palette: PixelPalette = PixelPalette(colors)

    /** Returns the grid [icon] is drawn from. */
    fun of(icon: HabitIcon): PixelGrid = when (icon) {
        HabitIcon.BAMBOO -> Bamboo
        HabitIcon.WATER -> Water
        HabitIcon.BOOK -> Book
        HabitIcon.PENCIL -> Pencil
        HabitIcon.RUN -> Run
        HabitIcon.DUMBBELL -> Dumbbell
        HabitIcon.STRETCH -> Stretch
        HabitIcon.MOON -> Moon
        HabitIcon.SUN -> Sun
        HabitIcon.PILL -> Pill
        HabitIcon.APPLE -> Apple
        HabitIcon.TOOTHBRUSH -> Toothbrush
        HabitIcon.BROOM -> Broom
        HabitIcon.COIN -> Coin
        HabitIcon.MUSIC -> Music
        HabitIcon.HEART -> Heart
    }

    /** A bamboo stalk in three sections with a leaf on each side, the habit's default. */
    private val Bamboo = PixelGrid.parse(
        """
            ....ooooo....
            ....olgGo..oo
            ....olgGo.ogo
            ....olgGoogGo
            ...ooooooGGo.
            oo..olgGooo..
            ogo.olgGo....
            oGgoolgGo....
            .oGGoooooo...
            ..ooolgGo....
            ....olgGo....
            ....olgGo....
            ....ooooo....
        """,
    )

    /** A glass, half full of water. */
    private val Water = PixelGrid.parse(
        """
            .............
            .ooooooooooo.
            .ohhhhhhhhho.
            .ohhhhhhhhho.
            .owwwwwwwwwo.
            ..owhwwwwWo..
            ..owhwwwwWo..
            ..owwwwwwWo..
            ...owwwwWo...
            ...owwwwWo...
            ...owwwwWo...
            ...oWWWWWo...
            ...ooooooo...
        """,
    )

    /** A book lying open. */
    private val Book = PixelGrid.parse(
        """
            .............
            .............
            .ooo.....ooo.
            ohhhoo.oohhho
            ohsshhohhssho
            ohhhhhohhhhho
            ohsshhohhssho
            ohhhhhohhhhho
            ohsshhohhssho
            ohhhhhohhhhho
            oWoooooooooWo
            oWWWWWoWWWWWo
            .ooooo.ooooo.
        """,
    )

    /** A pencil pointing down to the left, its eraser at the top. */
    private val Pencil = PixelGrid.parse(
        """
            .............
            ..........oo.
            .........oppo
            ........oppo.
            .......ohho..
            ......oyso...
            .....oyso....
            ....oyso.....
            ...oyso......
            ..obso.......
            .obbo........
            .oo..........
            .............
        """,
    )

    /** A running shoe seen from the side, its toe to the right. */
    private val Run = PixelGrid.parse(
        """
            .............
            .............
            .............
            .oooo........
            .owwwo.......
            .owhwwo......
            .owwhwwo.....
            .owhwwwwooo..
            .owwwwwwwwwo.
            .owwwwwwwwwwo
            .ohhhhhhhhhho
            .oooooooooooo
            .............
        """,
    )

    /** A dumbbell lying on its side. */
    private val Dumbbell = PixelGrid.parse(
        """
            .............
            .............
            .ooo.....ooo.
            oowWo...owWoo
            owwWo...owWWo
            owwWoooooWWWo
            owwWohhhoWWWo
            owwWoooooWWWo
            owwWo...owWWo
            oowWo...owWoo
            .ooo.....ooo.
            .............
            .............
        """,
    )

    /** A person stretching, arms up. */
    private val Stretch = PixelGrid.parse(
        """
            .............
            .s...ooo...s.
            ..s.obbbo.s..
            ...sobbbos...
            ....sooos....
            ....oyyyo....
            ....oyyyo....
            ....oyyyo....
            ....oWWWo....
            ....oWoWo....
            ...oWo.oWo...
            ...oWo.oWo...
            ...oo...oo...
        """,
    )

    /** A crescent moon. */
    private val Moon = PixelGrid.parse(
        """
            .............
            ....oooo.....
            ..ooyyyo.....
            .oyyyyo......
            .oyyyo.......
            oyyyyo.......
            oyyyyo.......
            oyyyyyo......
            .oyyyyyoooo..
            .oyyyyyyyyo..
            ..ooyyyyoo...
            ....oooo.....
            .............
        """,
    )

    /** The sun and its rays. */
    private val Sun = PixelGrid.parse(
        """
            ......f......
            .f....f....f.
            ..f.ooooo.f..
            ...oyyyyyo...
            ..oyhyyyyyo..
            ..oyyyyyyyo..
            f.oyyyyyyyo.f
            ..oyyyyyyso..
            ..oyyyyysso..
            ...osyyyso...
            ..f.ooooo.f..
            .f....f....f.
            ......f......
        """,
    )

    /** A capsule, half cream and half red. */
    private val Pill = PixelGrid.parse(
        """
            .............
            .............
            .............
            ...ooooooo...
            ..ohhhoffffo.
            .ohhhhoffffo.
            .ohhhhofffffo
            .ohhhhofffffo
            .ohhhhoffffo.
            ..ohhhoffffo.
            ...ooooooo...
            .............
            .............
        """,
    )

    /** An apple with a leaf on its stem. */
    private val Apple = PixelGrid.parse(
        """
            ......o......
            .....oGo.oo..
            ......oGoglo.
            ...oooGoooo..
            ..offfofffo..
            .offhffffffo.
            .ofhffffffso.
            .offffffffso.
            .offffffffso.
            ..offffffso..
            ..offfffsso..
            ...oooooooo..
            .............
        """,
    )

    /** A toothbrush lying on its side, its bristles up at the right. */
    private val Toothbrush = PixelGrid.parse(
        """
            .............
            .............
            .............
            ......o.o.o..
            .....ohohoho.
            .....ohhhhho.
            ooooooooooooo
            owwwwwwwwwwWo
            oWWWWWWWWWWWo
            ooooooooooooo
            .............
            .............
            .............
        """,
    )

    /** A broom, its handle leaning to the right. */
    private val Broom = PixelGrid.parse(
        """
            .........oo..
            ........obo..
            ........obo..
            .......obo...
            .......obo...
            ......obo....
            ....ooooo....
            ...oyyyyyo...
            ..oyyyyyyso..
            ..oyyyyyyso..
            .oyyyyyyyyso.
            .oysysysysso.
            .ooooooooooo.
        """,
    )

    /** A gold coin. */
    private val Coin = PixelGrid.parse(
        """
            .............
            ....ooooo....
            ...oyyyyyo...
            ..oyhyyyyso..
            .oyhyysyyyso.
            .oyyysssyyso.
            .oyyysysyyso.
            .oyyysssyyso.
            .oyyyysyyyso.
            ..oyyyyyysso.
            ...osyyysso..
            ....ooooo....
            .............
        """,
    )

    /** A musical note. */
    private val Music = PixelGrid.parse(
        """
            .............
            .....oooo....
            .....oWWoo...
            .....oWWWWo..
            .....oWooWWo.
            .....oWo.oWo.
            .....oWo..oo.
            .....oWo.....
            ..ooooWo.....
            .oWWWWWo.....
            .oWwWWWo.....
            .oWWWWo......
            ..oooo.......
        """,
    )

    /** A heart. */
    private val Heart = PixelGrid.parse(
        """
            .............
            ..ooo...ooo..
            .offfo.offfo.
            ofphffofffffo
            ofpffffffffso
            offffffffffso
            .offffffffso.
            ..offffffso..
            ...offffso...
            ....offso....
            .....oso.....
            ......o......
            .............
        """,
    )
}

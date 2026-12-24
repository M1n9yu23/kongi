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

import com.debugyu.kongi.core.pixelart.PixelGrid

/**
 * The furniture, each piece trimmed to its own box. See [SceneMaterials] for the symbols.
 */
internal object FurnitureArt {
    /** A wooden bed, made. */
    val Bed: PixelGrid = PixelGrid.parse(
        """
            .ooo...........................................
            odddo..........................................
            odddo..........................................
            odddo..........................................
            odddo..........................................
            odddo.ooooooooooo..............................
            odddoonnnnnnnnnnno.............................
            odddoonnnnnnnnnnnooooooooooooooooooooooooo.....
            odddoonnnnnnnnnnnowwwwcwwwwwcwwwwwcwwwwwcwoooo.
            odddoonnnnnnnnnnnohhhhhhhhhhhhhhhhhhhhhhhhodddo
            odddonoooooooooooowwwwcwwwwwcwwwwwcwwwwwcwodddo
            odddonnnnnnnnnnnnowwwwcwwwwwcwwwwwcwwwwwcwodddo
            odddonnnnnnnnnnnnowwwwcwwwwwcwwwwwcwwwwwcwodddo
            odddonnnnnnnnnnnnowwwwcwwwwwcwwwwwcwwwwwcwodddo
            odddoooooooooooooowwwwcwwwwwcwwwwwcwwwwwcwodddo
            odddoDDDDDDDDDDDDowwwwcwwwwwcwwwwwcwwwwwcwodddo
            odddoDDDDDDDDDDDDDooooooooooooooooooooooooodddo
            odddoDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDodddo
            odddoDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDodddo
            odddooooooooooooooooooooooooooooooooooooooodddo
            odddo.....................................odddo
            .ooo.......................................ooo.
        """,
    )

    /** A bookshelf with a plant and a basket on it. */
    val Bookshelf: PixelGrid = PixelGrid.parse(
        """
            .oooooooooooooooooo.
            oDDDDDDDDDDDDDDDDDDo
            oDiiiiiiiiiiiiiiiiDo
            oDffrriiiiiiyoiiiiDo
            oDffrriiiiiiyoiiggDo
            oDffrrrrGGwwyowoggDo
            oDffrrrrGGwwyowoggDo
            oDffrrrrGGwwyowoggDo
            oDffrrrrGGwwyowoggDo
            oDffrrrrGGwwyowoggDo
            oddddddddddddddddddo
            oooooooooooooooooooo
            oDiiiiiiiiiiiiiiiiDo
            oDiiiiiiiiiiiigiliDo
            oDiigoiiiiiiiiigiiDo
            oDgggoyygoyoiioooiDo
            oDgggoyygoyoiofffoDo
            oDgggoyygoyoiofffoDo
            oDgggoyygoyoiofffoDo
            oDgggoyygoyoiioooiDo
            oddddddddddddddddddo
            oooooooooooooooooooo
            oDiiiiiiiiiiiiiiiiDo
            oDiiiiiiiiiiiiiiiiDo
            oDiiiiiiiiiiiiiiiiDo
            oDiiiiiiiiiiiiiiiiDo
            oDiiiooooooooooiiiDo
            oDiiobbbbbbbbbboiiDo
            oDiiobbbssssbbboiiDo
            oDiiobbbbbbbbbboiiDo
            oddddooooooooooddddo
            oooooooooooooooooooo
            oDDDDDDDDDDDDDDDDDDo
            .oooooooooooooooooo.
        """,
    )

    /** An iron stove with a kettle on top, its pipe leading into the wall and its fire flickering. */
    val Stove: List<PixelGrid> = listOf(
        PixelGrid.parse(
            """
                ....................ooo
                ....................oto
                .............ooooooooto
                ............oTttttttoto
                ............oTTTTTTToto
                ............oTTTTTTToto
                ............oTTToooooto
                ............otTTo...oto
                ............otTTo...ooo
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                .....oo.....otTTo......
                ....oooo....otTTo......
                ...offffo...otTTo......
                .oooffffoo..otTTo......
                ..offhfffo..otTTo......
                ..offffrro..otTTo......
                ...oooooo...otTTo......
                oooooooooooooooooooooo.
                otttttttttttttttttttto.
                oooooooooooooooooooooo.
                .oTTTTTTTTTTTTTTTTTTo..
                .oTTTTTTTTTTTTTTTTTTo..
                .oTTTooooooooooooTTTo..
                .oTTooooooooooooooTTo..
                .oTTooooooroooooooTTo..
                .oTTooooorroorooooTTo..
                .oTTooororfrorroooTTo..
                .oTTooorrfffrfroooTTo..
                .oTTooorffyyffroooTTo..
                .oTToorffyyyyffrooTTo..
                .oTToorfyyhhyyfrooTTo..
                .oTToDDDDDDDDDDDDoTTo..
                .oTTTooooooooooooTTTo..
                .oTTTTTTTTTTTTTTTTTTo..
                ..oooooooooooooooooo...
                ...oo............oo....
                ...oo............oo....
                ...oo............oo....
                ...oo............oo....
            """,
        ),
        PixelGrid.parse(
            """
                ....................ooo
                ....................oto
                .............ooooooooto
                ............oTttttttoto
                ............oTTTTTTToto
                ............oTTTTTTToto
                ............oTTToooooto
                ............otTTo...oto
                ............otTTo...ooo
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                ............otTTo......
                .....oo.....otTTo......
                ....oooo....otTTo......
                ...offffo...otTTo......
                .oooffffoo..otTTo......
                ..offhfffo..otTTo......
                ..offffrro..otTTo......
                ...oooooo...otTTo......
                oooooooooooooooooooooo.
                otttttttttttttttttttto.
                oooooooooooooooooooooo.
                .oTTTTTTTTTTTTTTTTTTo..
                .oTTTTTTTTTTTTTTTTTTo..
                .oTTTooooooooooooTTTo..
                .oTTooooooooooooooTTo..
                .oTTooooorooooooooTTo..
                .oTTooooorroroooooTTo..
                .oTToooorfrorrorooTTo..
                .oTTooorfffrffroooTTo..
                .oTTooorfyyyffroooTTo..
                .oTToorffyyyyffrooTTo..
                .oTToorfyyhhyyfrooTTo..
                .oTToDDDDDDDDDDDDoTTo..
                .oTTTooooooooooooTTTo..
                .oTTTTTTTTTTTTTTTTTTo..
                ..oooooooooooooooooo...
                ...oo............oo....
                ...oo............oo....
                ...oo............oo....
                ...oo............oo....
            """,
        ),
    )

    /** Three stalks of bamboo in a pot. */
    val PottedBamboo: PixelGrid = PixelGrid.parse(
        """
            ...........GG.................
            .........GGlGGGGGGG...........
            .......GGggG.GlgGGlGG.........
            ......GggGG..GlgG.GggGG.......
            ......GGG....GlgG..GGggG......
            .............GlgG....GGG......
            .............GlgG..GGGG.......
            .............GlgG..GlgG.......
            .............GGGG..GlgGGG.....
            .......GGGG..GllG..GlgGGlGG...
            .......GlgG..GlgG..GGGG.GggGG.
            .....GGGlgG..GlgG..GllG..GGggG
            ...GGlGGlgG..GlgG..GlgG....GGG
            .GGggG.GlgG..GlgG..GlgG.......
            GggGG..GGGG..GlgG..GlgG.......
            GGG....GllG..GGGG..GlgG.......
            .......GlgG..GllG..GlgG.......
            .......GlgG..GlgG..GGGGGG.....
            .......GlgG..GlgG..GllGGlGG...
            .....GGGlgG..GlgG..GlgG.GggGG.
            ...GGlGGlgG..GlgG..GlgG..GGggG
            .GGggG.GGGG..GlgG..GlgG....GGG
            GggGG..GllG..GGGG..GlgG.......
            GGG....GlgG..GllG..GlgG.......
            .......GlgG..GlgG..GGGG.......
            .......GlgG..GlgG..GllG.......
            .......ooooooooooooooooo......
            .......offfffffffffffffo......
            .......ooooooooooooooooo......
            .........offfffffffffo........
            .........offfffffffffo........
            .........offfffffffffo........
            .........ofhhhhhhhhhfo........
            .........offfffffffffo........
            .........offfffffffffo........
            ..........ooooooooooo.........
        """,
    )

    /** A low table laid with a teapot and a cup. */
    val TeaTable: PixelGrid = PixelGrid.parse(
        """
            .......ooo..................
            ......ooooo.................
            ...oo.ohhhho.o..............
            ...ohoohhhhooo..............
            ...ohhohllhoo....ooooooo....
            ....ohhhllho.....ohgggho....
            .....ohhhho.......ohhho.....
            oooooooooooooooooooooooooooo
            oddddddddddddddddddddddddddo
            oooooooooooooooooooooooooooo
            ..oDo..................oDo..
            ..oDo..................oDo..
            ..oDo..................oDo..
            ..oDo..................oDo..
            ..ooo..................ooo..
        """,
    )

    /** A patterned rug with a fringe at both ends. */
    val Rug: PixelGrid = PixelGrid.parse(
        """
            hhoooooooooooooooooooooooooooooooooooooooooooooooooooooohh
            ..offffffffffffffffffffffffffffffffffffffffffffffffffffo..
            hhofhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhfohh
            ..ofhffffffffffffffffffffffffffffffffffffffffffffffffhfo..
            hhofhffffffffffffffffffffffffffffffffffffffffffffffffhfohh
            ..ofhffffffffffffffffffffffffffffffffffffffffffffffffhfo..
            hhofhfffffhfffffhfffffhfffffhfffffhfffffhfffffhffffffhfohh
            ..ofhffffhyhfffhyhfffhyhfffhyhfffhyhfffhyhfffhyhfffffhfo..
            hhofhfffffhfffffhfffffhfffffhfffffhfffffhfffffhffffffhfohh
            ..ofhffffffffffffffffffffffffffffffffffffffffffffffffhfo..
            hhofhffffffffffffffffffffffffffffffffffffffffffffffffhfohh
            ..ofhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhfo..
            hhoffffffffffffffffffffffffffffffffffffffffffffffffffffohh
            ..oooooooooooooooooooooooooooooooooooooooooooooooooooooo..
        """,
    )

    /** A paper lantern with a tassel, without the cord it hangs from. */
    val PaperLantern: PixelGrid = PixelGrid.parse(
        """
            .....ooooo.....
            .....ooooo.....
            ....oooLooo....
            ..ooLLLLLLLoo..
            .oLeLeLeLeLeLo.
            .oLLLLLLLLLLLo.
            .oLLLLLLLLLLLo.
            oLLeLeLeLeLeLLo
            .oLLLLLLLLLLLo.
            .oLLLLLLLLLLLo.
            .oLeLeLeLeLeLo.
            ..ooLLLLLLLoo..
            ....oooLooo....
            .....ooooo.....
            .....ooooo.....
            .......f.......
            .......f.......
            .......f.......
        """,
    )

    /** A framed picture of a sailing boat. */
    val SeaPicture: PixelGrid = PixelGrid.parse(
        """
            ooooooooooooooo
            ossssssssssssso
            osoooooooooooso
            osocccccccccoso
            osocccccccyyoso
            osocccocccyyoso
            osoccnocccccoso
            osocnnocccccoso
            osonnnocccccoso
            osocccocccccoso
            osorrrrrrcccoso
            osowrrrrwwwwoso
            osowwwwwwwwwoso
            osowwwwwwwwwoso
            osoooooooooooso
            ossssssssssssso
            ooooooooooooooo
        """,
    )

    /** A framed picture of a bamboo leaf. */
    val LeafPicture: PixelGrid = PixelGrid.parse(
        """
            ooooooooooooooo
            ossssssssssssso
            osoooooooooooso
            osohhhhhhhhhoso
            osohhhhhhhhhoso
            osohhhhhhoohoso
            osohhhhoolohoso
            osohhholggohoso
            osohhoggGohhoso
            osohoGGoohhhoso
            osohooohhhhhoso
            osohhhhhhhhhoso
            osohhhhhhhhhoso
            osohhhhhhhhhoso
            osoooooooooooso
            ossssssssssssso
            ooooooooooooooo
        """,
    )

    /** A sofa for two. */
    val Sofa: PixelGrid = PixelGrid.parse(
        """
            ....oooooooooooooooooooooooo....
            ...oggggggggggggggggggggggggo...
            ..ogggggggggggggGggggggggggggo..
            ..ogggggggggggggGggggggggggggo..
            ..ogggggggggggggGggggggggggggo..
            .oooooggggggggggGgggggggggooooo.
            ogggggogggggggggGggggggggogggggo
            ogggggogggggggggGggggggggogggggo
            ogggggooooooooooGooooooooogggggo
            ogggggolllllllllGllllllllogggggo
            ogggggolllllllllGllllllllogggggo
            ogggggolllllllllGllllllllogggggo
            ogggggolllllllllGllllllllogggggo
            ogggggoooooooooooooooooooogggggo
            .ooooo....................ooooo.
            ...oDo....................oDo...
            ...ooo....................ooo...
        """,
    )

    /** A desk with a lamp and an open book on it. */
    val Desk: PixelGrid = PixelGrid.parse(
        """
            ...ooooo....................
            ..ouuuuuo...................
            ..ooooooo...................
            .....o........ooooooo.......
            .....o........ohhohho.......
            .....o........osshsso.......
            ...ooooo......ooooooo.......
            oooooooooooooooooooooooooooo
            oddddddddddddddddddddddddddo
            oooooooooooooooooooooooooooo
            .odddddddo..............oDo.
            .odddddddo..............oDo.
            .oddyyyddo..............oDo.
            .odddddddo..............oDo.
            .odddddddo..............oDo.
            .ooooooooo..............oDo.
            .odddddddo..............oDo.
            .oddyyyddo..............oDo.
            .odddddddo..............oDo.
            .odddddddo..............oDo.
            .ooooooooo..............ooo.
        """,
    )

    /** A round wall clock. */
    val Clock: PixelGrid = PixelGrid.parse(
        """
            ....oooo....
            ..oohhhhoo..
            .ohhhhhhheo.
            .ohhhohhheo.
            ohhhhohhhheo
            ohhhhohhhheo
            ohhhhooooheo
            ohhhhhhhhheo
            .ohhhhhhheo.
            .oeehhhheeo.
            ..ooeeeeoo..
            ....oooo....
        """,
    )

    /** A round floor cushion. */
    val Cushion: PixelGrid = PixelGrid.parse(
        """
            .......oooooooooo.......
            ...oooowwccccccwwoooo...
            ..owwwWwwwwwwwwwwWwwwo..
            .owwwwwWWwwwwwwWWwwwwwo.
            owwwwwwwwwwnnwwwwwwwwwwo
            owwwWWWwwwwnnwwwwWWWwwwo
            oowwwwwwWwwwwwwWwwwwwwoo
            oWowwwWWwwwwwwwwWWwwwoWo
            oWWoooowwwwwwwwwwooooWWo
            .oWWWWWooooooooooWWWWWo.
            ..oWWWWWWWWWWWWWWWWWWo..
            ...ooooWWWWWWWWWWoooo...
            .......oooooooooo.......
        """,
    )

    /** A floor lamp with a wide shade. */
    val FloorLamp: PixelGrid = PixelGrid.parse(
        """
            ...ooooooooo...
            ...ouuuuuuuo...
            ...ouuuuuuuo...
            ..ouuhhhhhuuo..
            ..ouuuuuuuuuo..
            ..ouuuuuuuuuo..
            .ouuuuuuuuuuuo.
            .ouuuuuuuuuuuo.
            .ouuuuuuuuuuuo.
            ouuuuuuuuuuuuuo
            ooooooooooooooo
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ......oDo......
            ...ooooooooo...
            ...oDDDDDDDo...
            ...ooooooooo...
        """,
    )
}

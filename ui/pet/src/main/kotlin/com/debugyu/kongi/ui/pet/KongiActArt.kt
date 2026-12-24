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
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * What Kongi wears, holds and has in front of it while it follows a habit, and its body without its
 * arms, for the acts that need the arms elsewhere. [KongiActs] puts them together.
 *
 * Each [Prop] is at its place on the canvas of [KongiArt] for [KongiStage.Little], and may reach
 * beyond it on every side. Symbols are those of [KongiArt] and `h` paper, `e` bar and ferrule, `b`
 * pale wood, `s` twigs and lines of writing, `d` wood, `D` dark wood, `T` iron, `r` dark red, `w`
 * water, and `c` the edge of foam, bubbles and water.
 */
@OptIn(InternalPaletteApi::class)
internal object KongiActArt {
    /** The colour of each symbol the grids use, the same in every light. */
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

    /** The colours of [KongiArt], with the letters Kongi snores light enough for a wall at night. */
    val inBedPalette: PixelPalette = PixelPalette(KongiArt.colors + ('W' to ScreenColors.Sky))

    /** The nose alone, for a face with its mouth pressed shut. */
    val Nose: PixelGrid = PixelGrid.parse(
        """
            ...................oo...................
        """,
    )

    private val LittleWithoutArms = Layer(
        top = 17,
        art = """
            ...........ooo............ooo...........
            ..........okkkooooooooooookkko..........
            ..........okooonnnnnnnnnaoooko..........
            ..........okoonnnnnnnnnnnnooko..........
            ..........oonnnnnnnnnnnnnnnaoo..........
            ...........onnnnnnnnnnnnnnnao...........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ...........onnnnnnnnnnnnnnnao...........
            ...........oaannnnnnnnnnnnaao...........
            ............ooannnnnnnnnnaoo............
            ..............oaaaaaaaaaao..............
            .............onooooooooooao.............
            .............onnnnnnnnnnnao.............
            .............oannnnnnnnnnao.............
            ..............oaannnnnnaao..............
            .............okooaaaaaaooko.............
            .............oooooooooooooo.............
        """,
    )

    /** An open book, lines of writing on both pages and a paw on each side of it. */
    val Book = Prop(
        left = 8,
        top = 28,
        art = """
            ...ooooooooo.ooooooooo...
            ...ofhhhhhhhohhhhhhhfo...
            ...ofhsssshhohssssshfo...
            ...ofhhhhhhhohhhhhhhfo...
            .ooofhssssshohsssshhfooo.
            okkkohhhhhhhohhhhhhhokkko
            okkkohsssshhohssssshokkko
            okkkohhhhhhhohhhhhhhokkko
            .oooffffffffoffffffffooo.
            ....ooooooooooooooooo....
        """,
    )

    /** A glass of water held up to the mouth, the paws reaching for it from both sides. */
    val Glass = Prop(
        left = 9,
        top = 28,
        art = """
            ......ooooooooooo.....
            ......onnnnnnnnno.....
            ......onnnnnnnnno.....
            ......occccccccco.....
            ...ooooownwwwwWoooo...
            .ookkkoownwwwwWokkkoo.
            okkkkkoownwwwwWokkkkko
            okkkkko.owwwwWookkkkko
            okkkoo..ooooooo.ookkko
            oooo..............oooo
        """,
    )

    /** The bottle of water beside Kongi. */
    val Bottle = Prop(
        left = 35,
        top = 24,
        art = """
            ...oooo...
            ...oWWo...
            ...oooo...
            ...onno...
            ..onnnno..
            .onnnnnno.
            onnnnnnnno
            occcccccco
            ownwwwwwWo
            ownwwwwwWo
            ownwwwwwWo
            ownwwwwwWo
            ownwwwwwWo
            ownwwwwwWo
            owwwwwwwWo
            .oooooooo.
        """,
    )

    /** Both arms stretched up to a bar. */
    val RaisedArms = Prop(
        left = 1,
        top = 11,
        art = """
            okoooo.........................ooooko
            .okoooo.......................ooooko.
            .okoooo.......................ooooko.
            ..okoooo.....................ooooko..
            ..okoooo.....................ooooko..
            ..okoooo.....................ooooko..
            ...okoooo...................ooooko...
            ...okoooo...................ooooko...
            ...okoooo...................ooooko...
            ....okoooo.................ooooko....
            ....okoooo.................ooooko....
            .....okoooo...............ooooko.....
            .....okoooo...............ooooko.....
            .....okoooo...............ooooko.....
            ......okoooo.............ooooko......
            ......okoooo.............ooooko......
            ......okoooo.............ooooko......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
        """,
    )

    /** A barbell, the paws closed around its bar. */
    val Barbell = Prop(
        left = -8,
        top = 6,
        art = """
            ....oooo........................................oooo.....
            ...owwwwo......................................owwwwo....
            .ooowwwwo......................................owwwwo.oo.
            oTTowwwwo..ooo............................ooo..owwwwooTTo
            oTTowwwwo.okkko..........................okkko.owwwwooTTo
            oTTowwwwookkkkkooooooooooooooooooooooooookkkkkoowwwwooTTo
            oTTowwwwookkkkkoeeeeeeeeeeeeeeeeeeeeeeeeokkkkkoowwwwooTTo
            oTTowwwwookkkkkoeeeeeeeeeeeeeeeeeeeeeeeeokkkkkoowwwwooTTo
            oTTowwwwoookkkooooooooooooooooooooooooooookkkooowwwwooTTo
            oTTowwwwo..ooo............................ooo..owwwwooTTo
            oTTowwwwo......................................owwwwooTTo
            .ooowwwwo......................................owwwwo.oo.
            ...owwwwo......................................owwwwo....
            ....oooo........................................oooo.....
        """,
    )

    /** A red kerchief tied around the head, its ends at the right ear. */
    val Kerchief = Prop(
        left = 12,
        top = 15,
        art = """
            ...ooooooooo.........
            .oofffffffffoo.......
            offffffffffffoo.oo.oo
            offfffffffffffooffofo
            offhfffhfffhfffofffo.
            ooooooooooooooooooffo
            ..................oo.
        """,
    )

    /** A broom of twigs held in the right paw, sweeping, and the dust it raises. */
    val Broom = Prop(
        left = 26,
        top = 7,
        art = """
            .......obbo.........................
            .......obbo.........................
            .......obbo.........................
            .......obbo.........................
            .......obbo.........................
            ........obbo........................
            ........obbo........................
            ........obbo........................
            ........obbo........................
            ........obbo........................
            .........obbo.......................
            .........obbo.......................
            .........obbo.......................
            .........obbo.......................
            .........obbo.......................
            ........oooobo......................
            .......okkkobo......................
            .....ookkkkobo......................
            ....okkkkkkobo......................
            ...okkkkkoobbo......................
            .ookkkkko..obbo..........nn.........
            okkkkkko...obbo.....................
            okkkkoo....obbo.......nn............
            okkko....oooooo.....................
            oooo....orrrrrro....................
            ........oooooooo....................
            .......oyysyysyyo...................
            ......oyysyyysyyyo..................
            ......oysyyysyyysyo...............nn
            .....oyysyyysyyysyyo................
            .....oysyyyysyyyysyo................
            .....oyo.oyo.oyo.oyo................
            ......o...o...o...o..nn.............
            ................................nn..
        """,
    )

    /** Fallen leaves in front of the broom. */
    val Litter = Prop(
        left = 49,
        top = 31,
        art = """
            .......ff
            ......fff
            ......ff.
            ......r..
            ...yy....
            .yysy....
            ysyy.....
            s....sss.
            ......sDs
            .......s.
        """,
    )

    /** A low desk with a notebook on it, and the right paw writing with a long pencil. */
    val Desk = Prop(
        left = 1,
        top = 17,
        art = """
            ......................................o..
            .....................................opp.
            ....................................opppo
            ...................................oeepo.
            ..................................oyyeo..
            .................................oyyyo...
            ................................oyyyo....
            ...............................oyyyo.....
            ............................oooyyyo......
            ...........................okoyyyo.......
            ..........................okoyyyo........
            .........................okoyyyoo........
            .......oooo..............ooyyyoko........
            .......okko..............oyyyoko.........
            ......okoooooooooooooooooobyoko..........
            ......oohhhhhhhhhohhhhhhoboooo...........
            ......oohsssssshhohsssshooho.............
            ......oohhhhhhhhhohhhhhhhhho.............
            oooooooooooooooooooooooooooooooooooooooo.
            oddddddddddddddddddddddddddddddddddddddo.
            oooooooooooooooooooooooooooooooooooooooo.
            ...oDDo...........................oDDo...
            ...oDDo...........................oDDo...
            ...oooo...........................oooo...
        """,
    )

    /** Headphones over the head, a cup on each ear. */
    val Headphones = Prop(
        left = 6,
        top = 14,
        art = """
            .........ooooooooooo........
            ......ooofffffffffffooo.....
            ..ffoofffooooooooooofffooff.
            ..ffffooo...........oooffff.
            ..ffoo.................ooff.
            .off....................off.
            offfo..................offfo
            offfo..................offfo
            offfo..................offfo
            offfo..................offfo
            offfo..................offfo
            offfo..................offfo
            offfo..................offfo
            offfo..................offfo
            .ooo....................ooo.
        """,
    )

    /** Two joined notes, to the right of the head. */
    val BigNote = Prop(
        left = 36,
        top = 17,
        art = """
            ..WWWWW
            ..W...W
            ..W...W
            ..W...W
            WWW.WWW
            WWW.WWW
        """,
    )

    /** One note, to the left of the head. */
    val SmallNote = Prop(
        left = -2,
        top = 16,
        art = """
            ..WW
            ..W.
            ..W.
            WWW.
            WWW.
        """,
    )

    /** Foam around the mouth and a toothbrush in it, held in the right paw. */
    val Toothbrush = Prop(
        left = 13,
        top = 27,
        art = """
            ......ooooooo.............
            ..ccc.oncncno.............
            .cnnnconcncnooooooooooooo.
            cnnnnnoggggggggggoooogggGo
            cnnnnnoooooooooookkkoooooo
            .cnncnnc........okkko.....
            ..cc.cc........okkkko.....
            ..............okkkko......
            ..............okkko.......
            ..............okkko.......
            ..............oooo........
        """,
    )

    /** A large and a small soap bubble on either side of the head. */
    val RisingBubbles = Prop(
        left = -1,
        top = 16,
        art = """
            ....................................cc.
            ..ccc..............................cnnc
            .cnnnc.............................cnnc
            cnnnnnc.............................cc.
            cnnnnnc................................
            cnnnnnc................................
            .cnnnc.................................
            ..ccc..................................
        """,
    )

    /** A small soap bubble above the left ear. */
    val SinkingBubble = Prop(
        left = 3,
        top = 10,
        art = """
            .cc.
            cnnc
            cnnc
            .cc.
        """,
    )

    /** Returns Kongi's body at [stage] without its arms, or null for a stage that has no acts. */
    fun bodyWithoutArms(stage: KongiStage): Layer? = when (stage) {
        KongiStage.Little -> LittleWithoutArms
        else -> null
    }
}

/** A thing drawn on Kongi's canvas with its top left pixel at column [left] and row [top]. */
internal class Prop(val left: Int, val top: Int, art: String) {
    val grid: PixelGrid = PixelGrid.parse(art)
}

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

/** The things that look the same at two stages or more, each stage with its own place for them. */
internal object SharedProps {
    /** Fallen leaves in front of the broom. */
    const val LITTER = """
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
        """

    /** Two joined notes, to the right of the head. */
    const val BIG_NOTE = """
            ..WWWWW
            ..W...W
            ..W...W
            ..W...W
            WWW.WWW
            WWW.WWW
        """

    /** One note, to the left of the head. */
    const val SMALL_NOTE = """
            ..WW
            ..W.
            ..W.
            WWW.
            WWW.
        """

    /** A small soap bubble above the left ear. */
    const val SINKING_BUBBLE = """
            .cc.
            cnnc
            cnnc
            .cc.
        """

    /** Crumbs of the bamboo shoot, flying off. */
    const val SHOOT_CRUMBS = """
            ............................oo....
            ...........................olo....
            .oo........................oo.....
            olo...............................
            oo................................
            ................................oo
            ...............................olo
            ...............................oo.
        """

    /** Two seeds, spat out to the right. */
    const val SEEDS_RIGHT = """
            ......oo.
            ......ono
            .......oo
            oo.......
            ono......
            .oo......
        """

    /** A seed, spat out to the left. */
    const val SEED_LEFT = """
            oo.
            ono
            .oo
        """

    /** Steam on either side of the head. */
    const val POTATO_STEAM = """
            .an..........................an.
            an..........................an..
            an..........................an..
            .an..........................an.
            ..an..........................an
            ..an..........................an
            .an..........................an.
        """

    /** A snowflake and a glint on either side of the head. */
    const val FROST = """
            .....................................w.
            ..w.................................wcw
            w.w.w................................w.
            .wcw...................................
            w.w.w..................................
            ..w....................................
        """

    /** Wavy lines on either side of a shivering head. */
    const val SHIVERS = """
            w...........................w
            .w.........................w.
            w...........................w
            .w.........................w.
            w...........................w
        """

    /** A piece of cake with a strawberry on top, in both paws. */
    const val SMALL_STRAWBERRY_CAKE = """
            .......gGg.......
            ......offfo......
            .ooo..ofpfo..ooo.
            okkkooofffoookkko
            okkkobbbbbbbokkko
            .ooofnnffnnffooo.
            .ooooooooooooooo.
        """

    /** A heart, to the left of the head. */
    const val BIG_HEART = """
            .oo...oo.
            offo.offo
            ofpfofffo
            offfffffo
            .offfffo.
            ..offfo..
            ...ofo...
            ....o....
        """

    /** A smaller heart, to the right of the head. */
    const val SMALL_HEART = """
            .oo.oo.
            offoffo
            ofpfffo
            .offfo.
            ..ofo..
            ...o...
        """

    /** An open book with lines of writing, and a paw on each side of it. */
    const val BOOK = """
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
        """

    /** A barbell, the paws closed around its bar. */
    const val BARBELL = """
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
        """

    /** A low desk with a notebook on it, and a long pencil writing. */
    const val DESK = """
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
        """

    /** A large and a small soap bubble on either side of the head. */
    const val RISING_BUBBLES = """
            ....................................cc.
            ..ccc..............................cnnc
            .cnnnc.............................cnnc
            cnnnnnc.............................cc.
            cnnnnnc................................
            cnnnnnc................................
            .cnnnc.................................
            ..ccc..................................
        """

    /** A bamboo shoot in both paws. */
    const val BAMBOO_SHOOT = """
            ...........o..........
            ..........ogo.........
            ...oooo..ogglo.oooo...
            .ookkko..osbgo.okkkoo.
            okkkkko.ossbbdookkkkko
            okkkkko.obbsddookkkkko
            okkkoo.osssbbddoookkko
            oooo...obbbsdddo..oooo
            ........ooooooo.......
        """

    /** A slice of watermelon in both paws. */
    const val WATERMELON = """
            ...ooooo.......ooooo..
            ...olhffo.....offhlo..
            oooolhfffooooofffhoooo
            okkoolhffofffoffhlokko
            okko.olhhfffffhhlookko
            okko..oglhhhhhlgo.okko
            okko...ooooooooo..okko
            oooo..............oooo
        """

    /** A roasted sweet potato in both paws, half peeled. */
    const val SWEET_POTATO = """
            ..........ooo.........
            .........oyyyo........
            ....oooooyhyyyoooo....
            ..ookkkooyyhyyokkkoo..
            ookkkkkoyyyyyyokkkkkoo
            okkkkkooryyryyookkkkko
            okkkoo.orryrryroookkko
            oooo...orfrrrrro..oooo
            ........orfrrro.......
            .........orrro........
            ..........ooo.........
        """

    /** An ice pop in both paws. */
    const val ICE_POP = """
            ........ooooo.........
            ........oncccoo.......
            ....ooooonccccoooo....
            ..ookkkoonccwwokkkoo..
            ookkkkkoonccwwokkkkkoo
            okkkkkoooccwwwookkkkko
            okkkoo..ooooooo.ookkko
            oooo......obo.....oooo
            ..........ooo.........
        """

    /** Foam around the mouth, and a toothbrush in the right paw. */
    const val TOOTHBRUSH = """
            .........ocnco.....ooo.....
            .cc......ocncooooookkkoooo.
            cnnc.....oggggggggokkkoggGo
            cnnnc....ooooooooookkkooooo
            .ccc...........okkkooo.....
            ..............okkkkko......
            ..............okkkko.......
            ..............okkko........
            ..............oooo.........
        """

    /** A piece of cake with a strawberry on top, in both paws. */
    const val STRAWBERRY_CAKE = """
            ...oooo........oooo...
            .ookkko...gGg..okkkoo.
            okkkkko..offfo.okkkkko
            okkkkko..ofpfo.okkkkko
            okkkoooooofffoooookkko
            oooo.onnnnnnnnnnnooooo
            .....obbbbbbbbbbbo....
            .....offnnffnnffno....
            .....obbbbbbbbbbbo....
            ....ooooooooooooooo...
        """
}

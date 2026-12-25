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
}

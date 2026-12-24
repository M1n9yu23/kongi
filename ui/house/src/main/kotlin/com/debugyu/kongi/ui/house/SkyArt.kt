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
 * What hangs in the sky. See [SceneMaterials] for the symbols.
 */
internal object SkyArt {
    /** The sun high in the sky. */
    val DaySun: PixelGrid = PixelGrid.parse(
        """
            ....yyyyyy....
            ...yyyyyyyy...
            ..yyuuuuyyyy..
            .yyuuuuuuyyyy.
            yyuuuuuuuuyyyy
            yyuuuuuuuuyyyy
            yyuuuuuuuuyyyy
            yyuuuuuuuuyyyy
            yyyuuuuuuyyyyy
            yyyyuuuuyyyyyy
            .yyyyyyyyyyyy.
            ..yyyyyyyyyy..
            ...yyyyyyyy...
            ....yyyyyy....
        """,
    )

    /** The sun near the horizon, larger and plainer. */
    val LowSun: PixelGrid = PixelGrid.parse(
        """
            .....vvvvvv.....
            ...vvvvvvvvvv...
            ..vvvvvvvvvvvv..
            .vvvvvvvvvvvvvv.
            .vvvvvvvvvvvvvv.
            vvvvvvvvvvvvvvvv
            vvvvvvvvvvvvvvvv
            vvvvvvvvvvvvvvvv
            vvvvvvvvvvvvvvvv
            vvvvvvvvvvvvvvvv
            vvvvvvvvvvvvvvvv
            .vvvvvvvvvvvvvv.
            .vvvvvvvvvvvvvv.
            ..vvvvvvvvvvvv..
            ...vvvvvvvvvv...
            .....vvvvvv.....
        """,
    )

    /** A crescent moon. */
    val Moon: PixelGrid = PixelGrid.parse(
        """
            ....vvv.....
            ...vvv......
            ..vvv.......
            .vvvv.......
            vvvvv.......
            vvvvv.......
            vvvvv.......
            vvvvv.......
            vvvvvv......
            vvvvvvv.....
            .vvvvvvv....
            ..vvvvvvvvvv
            ...vvvvvvvv.
            ....vvvvvv..
        """,
    )

    /** A small flat cloud. */
    val Cloud: PixelGrid = PixelGrid.parse(
        """
            ...vvvv......
            .vvvvvvvv.vv.
            vvvvvvvvvvvvv
        """,
    )

    /** The underside of an overcast sky. Repeats sideways, aligned to column 0. */
    val CloudBank = SceneArt(
        left = 0,
        top = -86,
        art = """
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            KKK.KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
            .....KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK.KKKKKKKKKKKKKK....
            ........KKKKKK.KKKKKKKKKKKKKK.........KKKKKKKKKKKK.....
            ................KKKKKKKKKKKK.............KKKKKK........
            ...................KKKKKK..............................
        """,
    )

    /** The stars of a clear night, none of them near the moon. */
    val Stars = SceneArt(
        left = -15,
        top = -69,
        art = """
            ............................................v.............................................................................................................................................
            ............................................................................................v.............................................................................................
            ...................v......................................................................................................................................................................
            ...................................................................v..............................................v......................................................................v
            ..........................................................................................................................................................................................
            .................................................................................................................................................................v........................
            .........v......................v.........................................................................................................................................................
            .......................................................................................................v..................................................................................
            ..........................................................................................................................................................................................
            ........................................................v......................................................................................................................v..........
            .............................................................................................................................v............................................................
            ..........................................................................................................................................................................................
            ..............................................................................v...........................................................................................................
            ..........................................................................................................................................................................................
            v....................................................................................................................................................v....................................
            ...........................v..............................................................................................................................................................
            ..........................................................................................................................................................................................
            ...................................................v......................................................................................................................................
            ..........................................................................................................................................................................................
            .....................................................................................v....................................................................................................
        """,
    )
}

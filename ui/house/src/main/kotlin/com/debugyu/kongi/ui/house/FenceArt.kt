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

/**
 * What stands between the backdrop and the yard. A fence is one piece that repeats sideways,
 * aligned to column 0. See [SceneMaterials] for the symbols.
 */
internal object FenceArt {
    /** A stone wall under a row of roof tiles. */
    val StoneWall = SceneArt(
        left = 0,
        top = -13,
        art = """
            oooooooooooooooooooooooooooooooooooo
            tTTTtTTTtTTTtTTTtTTTtTTTtTTTtTTTtTTT
            oTTToTTToTTToTTToTTToTTToTTToTTToTTT
            oooooooooooooooooooooooooooooooooooo
            TttttttttTttttttttTttttttttTtttttttt
            TttttttttTttttttttTttttttttTtttttttt
            TTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTT
            tttttTttttttttTttttttttTttttttttTttt
            tttttTttttttttTttttttttTttttttttTttt
            TTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTT
            ttTttttttttTttttttttTttttttttTtttttt
            ttTttttttttTttttttttTttttttttTtttttt
            TTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTT
        """,
    )

    /** A stone wall under a row of roof tiles, under snow. */
    val SnowyStoneWall = SceneArt(
        left = 0,
        top = -15,
        art = """
            EEEEEE...EEEEEE...EEEEEE...EEEEEE...
            EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE
            EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE
            tTTTtTTTtTTTtTTTtTTTtTTTtTTTtTTTtTTT
            oTTToTTToTTToTTToTTToTTToTTToTTToTTT
            oooooooooooooooooooooooooooooooooooo
            TttttttttTttttttttTttttttttTtttttttt
            TttttttttTttttttttTttttttttTtttttttt
            TTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTT
            tttttTttttttttTttttttttTttttttttTttt
            tttttTttttttttTttttttttTttttttttTttt
            TTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTT
            ttTttttttttTttttttttTttttttttTtttttt
            ttTttttttttTttttttttTttttttttTtttttt
            TTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTT
        """,
    )

    /** A picket fence the backdrop shows through. */
    val WoodenFence = SceneArt(
        left = 0,
        top = -16,
        art = """
            oo.......
            sso.....o
            ssso...os
            ssdo...os
            ssdooooos
            ssdodddos
            ssdodddos
            ssdooooos
            ssdo...os
            ssdo...os
            ssdooooos
            ssdodddos
            ssdodddos
            ssdooooos
            ssdo...os
            ssdo...os
        """,
    )

    /** A picket fence the backdrop shows through, under snow. */
    val SnowyWoodenFence = SceneArt(
        left = 0,
        top = -16,
        art = """
            oo.......
            EEo.....o
            EEEo...oE
            EEEo...oE
            ssdooooos
            ssdodddos
            ssdodddos
            ssdooooos
            ssdo...os
            ssdo...os
            ssdooooos
            ssdodddos
            ssdodddos
            ssdooooos
            ssdo...os
            ssdo...os
        """,
    )

    /** The gate where a path meets a fence. */
    val Gate = SceneArt(
        left = 97,
        top = -22,
        art = """
            ....oooooooooooo....
            ..ooTTTTTTTTTTTToo..
            ooTTTTTTTTTTTTTTTToo
            oooooooooooooooooooo
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDyyoodyydddo..
            ..odddDyyoodyydddo..
            ..odddDyyoodyydddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
            ..odddDddooddDdddo..
        """,
    )
}

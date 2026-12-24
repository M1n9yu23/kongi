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
 * What drifts through the air of a scene. See [SceneMaterials] for the symbols.
 */
internal object EffectArt {
    /** A cherry petal as it turns over in the wind. */
    val Petals: List<PixelGrid> = listOf(
        PixelGrid.parse(
            """
                .BB
                Bpp
                pp.
            """,
        ),
        PixelGrid.parse(
            """
                BB.
                pBB
                .pp
            """,
        ),
        PixelGrid.parse(
            """
                BBp
                .Bp
            """,
        ),
        PixelGrid.parse(
            """
                .B
                BB
                pB
                p.
            """,
        ),
    )

    /** Fallen leaves: ginkgo, maple and oak. */
    val Leaves: List<PixelGrid> = listOf(
        PixelGrid.parse(
            """
                ...yy
                .yysy
                yysyy
                ysyy.
                s....
            """,
        ),
        PixelGrid.parse(
            """
                ..f..
                f.f.f
                fffff
                .fff.
                ..r..
            """,
        ),
        PixelGrid.parse(
            """
                sss..
                sDss.
                ssDss
                .ssDs
                ....D
            """,
        ),
    )

    /** A butterfly with its wings open and closed. Its wings are [Material.WING]. */
    val Butterfly: List<PixelGrid> = listOf(
        PixelGrid.parse(
            """
                cc...cc
                ccc.ccc
                .ccocc.
                ..coc..
                .cc.cc.
            """,
        ),
        PixelGrid.parse(
            """
                .cc.cc.
                .cc.cc.
                ..coc..
                ..coc..
                ..c.c..
            """,
        ),
    )

    /** A cherry petal that lies on the grass. */
    val FallenPetal: PixelGrid = PixelGrid.parse(
        """
            Bp
        """,
    )

    /** The front of a shooting star. */
    val StarHead: PixelGrid = PixelGrid.parse(
        """
            .V.
            VVV
            .V.
        """,
    )

    /** A raindrop that has just hit the ground. */
    val Splash: PixelGrid = PixelGrid.parse(
        """
            N.N
            .N.
        """,
    )

    /** The same splash a moment later. */
    val WideSplash: PixelGrid = PixelGrid.parse(
        """
            N...N
            .....
            .NNN.
        """,
    )

    /** The light of a firefly. */
    val Firefly: PixelGrid = PixelGrid.parse(
        """
            .u.
            uVu
            .u.
        """,
    )

    /** The faint light around a firefly when it glows brightest. */
    val Halo: PixelGrid = PixelGrid.parse(
        """
            .R.R.
            R...R
            .....
            R...R
            .R.R.
        """,
    )
}

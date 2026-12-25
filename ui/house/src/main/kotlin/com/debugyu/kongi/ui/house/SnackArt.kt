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
 * The snacks in the list. See [SceneMaterials] for the symbols.
 */
internal object SnackArt {
    /** A bamboo shoot, its green tip still closed. */
    val BambooShoot: PixelGrid = PixelGrid.parse(
        """
            ....o....
            ...ogo...
            ..ogglo..
            ..osbgo..
            .ossbbdo.
            .obbsddo.
            osssbbddo
            obbbsdddo
            .ooooooo.
        """,
    )

    /** A slice of watermelon. */
    val Watermelon: PixelGrid = PixelGrid.parse(
        """
            ooooo.......ooooo
            olhffo.....offhlo
            olhfffooooofffhlo
            .olhffofffoffhlo.
            ..olhhfffffhhlo..
            ...oglhhhhhlgo...
            ....ooooooooo....
        """,
    )

    /** A roasted sweet potato, half peeled. */
    val SweetPotato: PixelGrid = PixelGrid.parse(
        """
            ...ooo...
            ..oyyyo..
            .oyhyyyo.
            .oyyhyyo.
            oyyyyyyyo
            oryyryyro
            orryrryro
            orfrrrrro
            .orfrrro.
            ..orrro..
            ...ooo...
        """,
    )

    /** A blue ice pop on a stick. */
    val IcePop: PixelGrid = PixelGrid.parse(
        """
            ooooo..
            oncccoo
            oncccco
            onccwwo
            onccwwo
            occwwwo
            ooooooo
            ..obo..
            ..ooo..
        """,
    )

    /** A piece of cake with a strawberry on top. */
    val StrawberryCake: PixelGrid = PixelGrid.parse(
        """
            ......gGg......
            .....offfo.....
            .....ofpfo.....
            ..oooofffoooo..
            .onnnnnnnnnnno.
            .obbbbbbbbbbbo.
            .offnnffnnffno.
            .obbbbbbbbbbbo.
            ooooooooooooooo
        """,
    )
}

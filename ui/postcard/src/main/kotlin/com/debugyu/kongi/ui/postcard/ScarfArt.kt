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

package com.debugyu.kongi.ui.postcard

/** A red knitted scarf, in Kongi's size at every stage. Its end hangs down on the right. */
internal object ScarfArt {
    val Newborn = Garment(
        left = 12,
        top = 36,
        art = """
            off..........ffo
            offffffffffffffo
            .ofrfrfrfrfrffo.
            ..ooooooooofrffo
            ..........offfo.
            ..........orfro.
            ...........ooo..
        """,
    )

    val Baby = Garment(
        left = 13,
        top = 34,
        art = """
            offffffffffffo
            ofrfrfrfrfrffo
            .ooooooofrffo.
            ........offo..
            ........orfo..
            .........oo...
        """,
    )

    val Little = Garment(
        left = 12,
        top = 31,
        art = """
            offffffffffffffo
            ofrfrfrfrfrfrffo
            .oooooooofrffoo.
            ........offfo...
            ........offfo...
            ........orfro...
            .........ooo....
        """,
    )

    val Young = Garment(
        left = 11,
        top = 30,
        art = """
            offffffffffffffffo
            ofrfrfrfrfrfrfrffo
            .ooooooooofrffooo.
            ..........offfo...
            ..........offfo...
            ..........offfo...
            ..........orfro...
            ...........ooo....
        """,
    )

    val Grown = Garment(
        left = 10,
        top = 28,
        art = """
            offffffffffffffffffo
            offffffffffffffffffo
            ofrfrfrfrfrfrfrfrffo
            .ooooooooooofrffooo.
            ...........offffo...
            ...........offffo...
            ...........offffo...
            ...........orfrfo...
            ............oooo....
        """,
    )
}

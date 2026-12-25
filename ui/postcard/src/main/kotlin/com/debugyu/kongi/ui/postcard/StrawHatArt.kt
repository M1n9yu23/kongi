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

/** A straw hat with a red band, in Kongi's size at every stage. It hides most of the ears. */
internal object StrawHatArt {
    val Newborn = Garment(
        left = 10,
        top = 20,
        art = """
            ......oooooooo......
            .....oyyyyyyyyo.....
            ....oyyyyyyyyyyo....
            ....offffffffffo....
            .ooooyyyyyyyyyyoooo.
            oysysysysysysysysyso
            .oooooooooooooooooo.
        """,
    )

    val Baby = Garment(
        left = 10,
        top = 15,
        art = """
            ......oooooooo......
            .....oyyyyyyyyo.....
            ....oyyyyyyyyyyo....
            ....offffffffffo....
            .ooooyyyyyyyyyyoooo.
            oysysysysysysysysyso
            .oooooooooooooooooo.
        """,
    )

    val Little = Garment(
        left = 10,
        top = 13,
        art = """
            ......oooooooo......
            .....oyyyyyyyyo.....
            ....oyyyyyyyyyyo....
            ....offffffffffo....
            .ooooyyyyyyyyyyoooo.
            oysysysysysysysysyso
            .oooooooooooooooooo.
        """,
    )

    val Young = Garment(
        left = 9,
        top = 9,
        art = """
            .......oooooooo.......
            ......oyyyyyyyyo......
            .....oyyyyyyyyyyo.....
            ....oyyyyyyyyyyyyo....
            ....offffffffffffo....
            .ooooyyyyyyyyyyyyoooo.
            oysysysysysysysysysyso
            .oooooooooooooooooooo.
        """,
    )

    val Grown = Garment(
        left = 7,
        top = 5,
        art = """
            ........oooooooooo........
            ......ooyyyyyyyyyyoo......
            .....oyyyyyyyyyyyyyyo.....
            .....oyyyyyyyyyyyyyyo.....
            .....offffffffffffffo.....
            .....offffffffffffffo.....
            .ooooyyyyyyyyyyyyyyyyoooo.
            oysysysysysysysysysysysyso
            .oooooooooooooooooooooooo.
        """,
    )
}

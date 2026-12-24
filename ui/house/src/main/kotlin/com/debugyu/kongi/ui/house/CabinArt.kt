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
 * The room itself, before any furniture. See [SceneMaterials] for the symbols.
 */
internal object CabinArt {
    /** Striped wallpaper with a small leaf pattern. Repeats in both directions. */
    val Wallpaper = SceneArt(
        left = 0,
        top = -72,
        art = """
            MMMmmmMMmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmMmmm
            MMMmmmmmmmmmMMMmmmmMmmmm
            MMMmmmmmmmmmMMMmmmMMmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmmmmmMMMmmmmmmmmm
            MMMmmmmmMmmmMMMmmmmmmmmm
            MMMmmmmMmmmmMMMmmmmmmmmm
        """,
    )

    /** The floorboards and, above row 0, the skirting board. Repeats sideways. */
    val WoodenFloor = SceneArt(
        left = 0,
        top = -5,
        art = """
            ooooooooooooooooooooooooooooooooooooo
            ddddddddddddddddddddddddddddddddddddd
            ddddddddddddddddddddddddddddddddddddd
            ddddddddddddddddddddddddddddddddddddd
            DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD
            ooooooooooooooooooooooooooooooooooooo
            xxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
            XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
            xxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxxxxx
            XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
            xxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxxxxx
            XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
            xxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxxxxx
            XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            xxxxxxxxxxxxXxxxxxxxxxxxxxxxxxxxxxxxx
            XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
            xxxxxxxxxxxxxxxxxxxxxxxxxxxxxXxxxxxxx
        """,
    )

    /** The round window, its pane filled with [Material.GLASS]. */
    val Window = SceneArt(
        left = 47,
        top = -67,
        art = """
            ....................oooooooooo....................
            ................ooooddddddddddoooo................
            ..............ooddddddddddddddddddoo..............
            ............ooddddddooooooooooddddddoo............
            ...........odddddooo##########oooddddDo...........
            .........ooddddoo################ooddddoo.........
            ........oddddoo####################oodddDo........
            .......oddddo########################odddDo.......
            ......odddoo##########################ooddDo......
            .....odddo##############################oddDo.....
            .....oddo################################odDo.....
            ....odddo################################oddDo....
            ...odddo##################################oddDo...
            ...oddo####################################odDo...
            ..odddo####################################oddDo..
            ..oddo######################################odDo..
            .odddo######################################oddDo.
            .oddo########################################odDo.
            .oddo########################################odDo.
            .oddo########################################odDo.
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            oddo##########################################odDo
            .oddo########################################odDo.
            .oddo########################################odDo.
            .oddo########################################odDo.
            .odddo######################################oddDo.
            ..oddo######################################odDo..
            ..odddo####################################oddDo..
            ...oddo####################################odDo...
            ...oDddo##################################oddDo...
            ....odddo################################oddDo....
            .....oddo################################odDo.....
            .....oDddo##############################oddDo.....
            ......oDddoo##########################ooddDo......
            .......oDdddo########################odddDo.......
            ........oDDddoo####################ooddDDo........
            .........ooDdddoo################oodddDoo.........
            ...........oDDdddooo##########ooodddDDo...........
            ............ooDDddddooooooooooddddDDoo............
            ..............ooDDDDddddddddddDDDDoo..............
            ................ooooDDDDDDDDDDoooo................
            ....................oooooooooo....................
        """,
    )
}

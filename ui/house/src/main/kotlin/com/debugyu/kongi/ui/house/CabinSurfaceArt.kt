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
 * The wallpapers and floors a room can have in place of those of [CabinArt]. See [SceneMaterials] for
 * the symbols.
 */
internal object CabinSurfaceArt {
    /** Wallpaper with a large and a small cloud. Repeats in both directions. */
    val Clouds = SceneArt(
        left = 0,
        top = -72,
        art = """
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444455544444444444444444444444444444
            4444445555555455444444444444444444444444
            4444455555555555544444444444444444444444
            4444555555555555544444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444554444444444
            4444444444444444444444444445555544444444
            4444444444444444444444444455555554444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
            4444444444444444444444444444444444444444
        """,
    )

    /** Wallpaper with a flower in blossom and a bud. Repeats in both directions. */
    val Flowers = SceneArt(
        left = 0,
        top = -72,
        art = """
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666676666666666666666666666
            666666777666666666666666666666
            666677777776666666666666666666
            666677787776666666666666666666
            666667878766666666666666666666
            666667777766666666666666666666
            666667767766666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666776g66666
            666666666666666666667877g66666
            66666666666666666666777g666666
            6666666666666666666667g6666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
            666666666666666666666666666666
        """,
    )

    /**
     * Wallpaper of mulberry paper with bamboo leaves pressed into it. Repeats in both directions.
     */
    val LeafPaper = SceneArt(
        left = 0,
        top = -72,
        art = """
            999999999999999999999999
            999999999999999999999999
            999999999999999999999999
            999999jj9999999999999999
            999jjjj99999999999999999
            9999jj999999999999999999
            99999jjj9999999999999999
            999j99999999999999999999
            999999999999999999999999
            999999999999999999999999
            999999999999999999999999
            999999999999999999999999
            999999999999999999999999
            999999999999999jj9999999
            99999999999999999jj99999
            999999999999999999999999
            999999999999999999999999
            999999999999999999999999
            999999999999999999999999
            999999999999999999999999
        """,
    )

    /** The wooden panels below the [LeafPaper]. Repeats sideways. */
    val WoodPanels = SceneArt(
        left = 0,
        top = -24,
        art = """
            oooooooooooo
            kkkkkkkkkkkk
            kkkkkkkkkkkk
            UUUUUUUUUUUU
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
            Ukkkkkkkkkkk
        """,
    )

    /** Checked tiles and, above row 0, the skirting board. Repeats sideways. */
    val CheckedTiles = SceneArt(
        left = 0,
        top = -5,
        art = """
            oooooooooooooooooooooo
            dddddddddddddddddddddd
            dddddddddddddddddddddd
            dddddddddddddddddddddd
            DDDDDDDDDDDDDDDDDDDDDD
            oooooooooooooooooooooo
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            YYYYYYYYYYYZZZZZZZZZZZ
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
            ZZZZZZZZZZZYYYYYYYYYYY
        """,
    )

    /** Large sheets of oiled paper and, above row 0, the skirting board. Repeats sideways. */
    val OiledPaper = SceneArt(
        left = 0,
        top = -5,
        art = """
            oooooooooooooooooooooooooooooooooooooooooooooooo
            dddddddddddddddddddddddddddddddddddddddddddddddd
            dddddddddddddddddddddddddddddddddddddddddddddddd
            dddddddddddddddddddddddddddddddddddddddddddddddd
            DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD
            oooooooooooooooooooooooooooooooooooooooooooooooo
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
            zzzzzzzzzzzzzzzzzzzzzzzzzzzzz~zzzzzzzzzzzzzzzzzz
        """,
    )
}

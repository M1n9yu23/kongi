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

/** The materials the painter lays down by name; [SceneMaterials] lists them all. */
internal object Material {
    const val SKY_TOP = '1'
    const val SKY_MIDDLE = '2'
    const val SKY_BOTTOM = '3'
    const val STAR = 'v'
    const val FAR_HILL = 'H'
    const val HILL = 'J'
    const val GRASS = 'q'
    const val GRASS_TUFT = 'Q'
    const val SAND = 'b'
    const val SNOW = 'E'
    const val SNOW_SHADE = 'C'
    const val WATER = 'w'
    const val RIPPLE = 'c'
    const val WALL = 'm'
    const val WALL_PATTERN = 'M'
    const val FLOORBOARD = 'x'
    const val FLOOR_GAP = 'X'
    const val PAPER = 'h'
    const val SKY_PAPER = '4'
    const val PAPER_CLOUD = '5'
    const val FLOWER_PAPER = '6'
    const val PAPER_FLOWER = '7'
    const val MULBERRY_PAPER = '9'
    const val PRESSED_LEAF = 'j'
    const val PANEL = 'k'
    const val PANEL_GAP = 'U'
    const val DARK_FLOORBOARD = 'I'
    const val DARK_FLOOR_GAP = 'O'
    const val TILE = 'Y'
    const val GREEN_TILE = 'Z'
    const val OILED_PAPER = 'z'
    const val OILED_PAPER_SEAM = '~'
    const val PLANK = 's'
    const val SUNLIT_WALL = 'S'
    const val SUNLIT_FLOOR = 'b'
    const val OUTLINE = 'o'
    const val FOG = 'F'
    const val FOAM = 'N'
    const val STARLIGHT = 'V'
    const val GOLD = 'y'
    const val FIREFLY = 'u'
    const val RED = 'f'

    /** Stands for the wings of a butterfly, which come in several colours. */
    const val WING = 'c'

    /** Stands for whatever is seen through a window. Has no colour: the painter replaces it. */
    const val GLASS = '#'
}

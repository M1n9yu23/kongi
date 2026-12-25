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

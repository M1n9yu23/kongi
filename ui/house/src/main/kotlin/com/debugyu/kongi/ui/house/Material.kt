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
    const val HILL = 'J'
    const val GRASS = 'q'
    const val GRASS_TUFT = 'Q'
    const val SAND = 'b'
    const val SNOW = 'E'
    const val SNOW_SHADE = 'C'
    const val OUTLINE = 'o'

    /** Stands for whatever is seen through a window. Has no colour: the painter replaces it. */
    const val GLASS = '#'
}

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

import androidx.compose.ui.graphics.Color
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.ItemColor

/**
 * Turns a piece of furniture into another of its [Furniture.colors] by painting it with other
 * materials, [swaps] from those of the art. These have a colour in every light already, so a blue
 * sofa gets dark at night as everything blue does.
 */
@JvmInline
internal value class Dye private constructor(private val swaps: Map<Char, Char>) {

    /** Returns what is painted where the art has [material]. */
    operator fun get(material: Char): Char = swaps[material] ?: material

    /** Returns the colour of every symbol of dyed art, given what undyed art has in [colors]. */
    fun appliedTo(colors: Map<Char, Color>): Map<Char, Color> =
        colors + swaps.mapValues { (_, dyed) -> colors.getValue(dyed) }

    companion object {
        /** Leaves everything as it is in the art. */
        val None: Dye = Dye(emptyMap())

        /** Returns what gives [item] the look of [color], or [None] for its own colour or null. */
        fun of(item: Furniture, color: ItemColor?): Dye {
            val own = item.colors.firstOrNull()
            if (color == null || own == null || color == own) return None
            return if (item == Furniture.FloorLamp) {
                Dye(mapOf(Material.FIREFLY to checkNotNull(color.shades.light)))
            } else {
                Dye(own.shades.to(color.shades))
            }
        }
    }
}

/** The materials that make up one colour; not every one has something [light] to go with it. */
private class Shades(val main: Char, val dark: Char, val light: Char? = null) {

    fun to(other: Shades): Map<Char, Char> = buildMap {
        put(main, other.main)
        put(dark, other.dark)
        if (light != null && other.light != null) put(light, other.light)
    }
}

private val ItemColor.shades: Shades
    get() = when (this) {
        ItemColor.Green -> Shades(main = 'g', dark = 'G', light = 'l')
        ItemColor.Blue -> Shades(main = 'w', dark = 'W', light = 'c')
        ItemColor.Red -> Shades(main = 'f', dark = 'r', light = 'p')
        ItemColor.Yellow -> Shades(main = 'y', dark = 'd', light = 'b')
        ItemColor.Wood -> Shades(main = 'd', dark = 'D')
        ItemColor.DarkWood -> Shades(main = 'D', dark = 'i')
        ItemColor.White -> Shades(main = 'h', dark = 'a')
    }

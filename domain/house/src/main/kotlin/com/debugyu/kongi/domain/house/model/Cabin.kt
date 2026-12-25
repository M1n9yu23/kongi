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

package com.debugyu.kongi.domain.house.model

/**
 * How the room inside Kongi's house is laid out.
 *
 * @property view what the window looks out on, chosen independently of the yard's own backdrop.
 * @property colors the colours the user picked, of furniture that is put away too: it comes back
 *   out the way it was. See [colorOf] for the colour a piece has.
 */
data class Cabin(
    val view: YardBackdrop,
    val furniture: List<PlacedFurniture>,
    val colors: Map<Furniture, ItemColor> = emptyMap(),
    val wallpaper: CabinWallpaper = CabinWallpaper.LeafStripes,
    val floor: CabinFloor = CabinFloor.Floorboards,
) {

    /** Returns where [item] is, or null while it is not in the room. */
    operator fun get(item: Furniture): PlacedFurniture? = furniture.find { it.item == item }

    /**
     * Returns this room with [placed] in it, moved there if the room already has that item. Of two
     * pieces standing equally close, the one put down last covers the other.
     */
    fun put(placed: PlacedFurniture): Cabin = copy(furniture = without(placed.item) + placed)

    /** Returns this room without [item]. */
    fun putAway(item: Furniture): Cabin = copy(furniture = without(item))

    /** Returns this room with [item] mirrored where it stands. */
    fun flip(item: Furniture): Cabin = copy(
        furniture = furniture.map { if (it.item == item) it.copy(flipped = !it.flipped) else it },
    )

    /**
     * Returns the colour [item] has, in the room or put away, or null if it comes in one look only.
     */
    fun colorOf(item: Furniture): ItemColor? = colors[item] ?: item.colors.firstOrNull()

    /**
     * Returns this room with [item] in the next of its [Furniture.colors], and in the first again
     * after the last.
     */
    fun recolor(item: Furniture): Cabin {
        val choices = item.colors
        if (choices.isEmpty()) return this
        val next = choices[(choices.indexOf(colorOf(item)) + 1) % choices.size]
        // The first is not kept, so a room gone through all colours equals the one before.
        val isFirst = next == choices.first()
        return copy(colors = if (isFirst) colors - item else colors + (item to next))
    }

    private fun without(item: Furniture) = furniture.filter { it.item != item }

    companion object {
        /** Columns of the room that every screen shows, in art pixels: as many as of the yard. */
        const val COLUMNS: Int = Yard.COLUMNS

        /** The room everyone starts with. */
        val Default: Cabin = Cabin(
            view = YardBackdrop.BambooGrove,
            furniture = listOf(
                PlacedFurniture(Furniture.SeaPicture, column = 6, row = -38),
                PlacedFurniture(Furniture.LeafPicture, column = 6, row = -18),
                PlacedFurniture(Furniture.Clock, column = 108, row = -41),
                PlacedFurniture(Furniture.PaperLantern, column = 27, row = -45),
                PlacedFurniture(Furniture.Bed, column = 3, row = 8),
                PlacedFurniture(Furniture.Bookshelf, column = 109, row = 2),
                PlacedFurniture(Furniture.Stove, column = 131, row = 5),
                PlacedFurniture(Furniture.PottedBamboo, column = 82, row = 3),
                PlacedFurniture(Furniture.Rug, column = 49, row = 31),
                PlacedFurniture(Furniture.TeaTable, column = 118, row = 25),
                PlacedFurniture(Furniture.Cushion, column = 18, row = 25),
            ),
        )
    }
}

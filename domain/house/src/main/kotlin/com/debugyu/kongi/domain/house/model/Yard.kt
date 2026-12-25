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
 * How the yard of Kongi's house is laid out. The parts are independent: any backdrop goes with any
 * fence, ground and items.
 */
data class Yard(
    val backdrop: YardBackdrop,
    val fence: YardFence,
    val ground: YardGround,
    val items: List<PlacedYardItem>,
) {

    /** Returns where [item] is, or null while it is not in the yard. */
    operator fun get(item: YardItem): PlacedYardItem? = items.find { it.item == item }

    /**
     * Returns this yard with [placed] in it, moved there if the yard already has that item. Of two
     * items standing equally close, the one put down last covers the other.
     */
    fun put(placed: PlacedYardItem): Yard = copy(items = without(placed.item) + placed)

    /** Returns this yard without [item]. */
    fun putAway(item: YardItem): Yard = copy(items = without(item))

    /** Returns this yard with [item] mirrored where it stands. */
    fun flip(item: YardItem): Yard = copy(
        items = items.map { if (it.item == item) it.copy(flipped = !it.flipped) else it },
    )

    private fun without(item: YardItem) = items.filter { it.item != item }

    companion object {
        /** Columns of the yard that every screen shows, in art pixels. */
        const val COLUMNS: Int = 155

        /** The yard everyone starts with. */
        val Default: Yard = Yard(
            backdrop = YardBackdrop.BambooGrove,
            fence = YardFence.StoneWall,
            ground = YardGround.Grass,
            items = listOf(
                PlacedYardItem(YardItem.Jars, column = 6, row = 7),
                PlacedYardItem(YardItem.StoneLantern, column = 124, row = 9),
                PlacedYardItem(YardItem.Deck, column = 54, row = 22),
                PlacedYardItem(YardItem.Pond, column = 100, row = 33),
            ),
        )
    }
}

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
 * An [item] at its place in the cabin or the yard, measured in art pixels so that the place means the
 * same on every screen.
 */
sealed interface PlacedItem {
    val item: PlaceableItem

    /**
     * The item's leftmost column. Every screen shows the first [Yard.COLUMNS] from 0 on; a wider one
     * shows a little more on either side.
     */
    val column: Int

    /**
     * The item's lowest row, counted down from the back edge of the floor and negative up on a wall.
     * Of two items standing on the floor, the one with the greater row is closer and covers the other.
     */
    val row: Int

    /** Whether the item is mirrored left to right. */
    val flipped: Boolean

    /** Returns the same item moved to [column] and [row]. */
    fun at(column: Int, row: Int): PlacedItem
}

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
 * An [item] at its place in the cabin, measured in art pixels so that the place means the same on
 * every screen.
 *
 * @property column the item's leftmost column. Columns `0 until Cabin.COLUMNS` are visible on
 *   every screen; a wider one shows a little more on either side.
 * @property row the item's lowest row, counted down from where the floor meets the wall and
 *   negative up on the wall. Of two items standing on the floor, the one with the greater row is
 *   closer and covers the other.
 * @property flipped whether the item is mirrored left to right.
 */
data class PlacedFurniture(
    val item: Furniture,
    val column: Int,
    val row: Int,
    val flipped: Boolean = false,
)

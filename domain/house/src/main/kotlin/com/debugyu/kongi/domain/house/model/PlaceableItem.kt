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

/** A [HouseItem] that has a place in the house, where the user puts it. There is one of each. */
sealed interface PlaceableItem : HouseItem {

    /** Whether it hangs on a wall or from the ceiling instead of standing on the floor. */
    val hangs: Boolean

    /** Whether it can be mirrored. */
    val isFlippable: Boolean

    /**
     * The colours to choose from, starting with the one it has until the user picks another. Empty
     * for an item that comes in one look only.
     */
    val colors: List<ItemColor>
}

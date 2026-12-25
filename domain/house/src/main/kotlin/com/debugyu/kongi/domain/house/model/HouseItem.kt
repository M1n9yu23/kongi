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
 * Something Kongi's house can have. Everyone has the ones with no [price] from the start; the
 * others are brought home with bamboo leaves or come as gifts, once each, and are never lost again.
 */
sealed interface HouseItem {

    /** The constant's name. Stored on the device, so a released constant is never renamed. */
    val name: String

    /** The bamboo leaves it costs, or 0 for what every house starts with. */
    val price: Int

    companion object {
        /** Everything there is, whether the user has it or not. */
        val all: List<HouseItem> =
            Furniture.entries + YardItem.entries + YardBackdrop.entries + YardFence.entries +
                YardGround.entries + CabinWallpaper.entries + CabinFloor.entries

        /** What every house has from the start. */
        val starters: Set<HouseItem> = all.filterTo(mutableSetOf()) { it.price == 0 }
    }
}

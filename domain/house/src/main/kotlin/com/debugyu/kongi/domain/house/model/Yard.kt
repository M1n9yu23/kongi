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
    companion object {
        /** Columns of the yard that every screen shows, in art pixels. */
        const val COLUMNS: Int = 155

        /** The yard everyone starts with. */
        val Default: Yard = Yard(
            backdrop = YardBackdrop.BambooGrove,
            fence = YardFence.StoneWall,
            ground = YardGround.Grass,
            items = listOf(
                PlacedYardItem(YardItem.Jars, column = 6, depth = 7),
                PlacedYardItem(YardItem.StoneLantern, column = 124, depth = 9),
                PlacedYardItem(YardItem.Deck, column = 54, depth = 22),
                PlacedYardItem(YardItem.Pond, column = 100, depth = 33),
            ),
        )
    }
}

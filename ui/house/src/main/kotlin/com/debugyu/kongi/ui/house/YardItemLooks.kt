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

import com.debugyu.kongi.domain.house.model.YardItem

/** The [ItemLook] of everything that can stand in the yard. */
internal object YardItemLooks {
    private val looks = YardItem.entries.associateWith { item ->
        when (item) {
            YardItem.Jars -> ItemLook(YardItemArt.Jars)

            YardItem.Deck -> ItemLook(YardItemArt.Deck)

            YardItem.StoneLantern -> ItemLook(
                grid = YardItemArt.StoneLantern,
                light = ItemLight(
                    column = 8,
                    height = 15,
                    glow = Glow(columns = 26, rows = 26),
                ),
            )

            YardItem.Pond -> ItemLook(
                grid = YardItemArt.Pond,
                catchesSnow = false,
                frozen = YardItemArt.FrozenPond,
            )

            YardItem.FlowerBed -> ItemLook(YardItemArt.FlowerBed)

            YardItem.VegetablePatch -> ItemLook(YardItemArt.VegetablePatch)

            YardItem.Campfire -> ItemLook(
                frames = YardItemArt.Campfire,
                ticksPerFrame = 2,
                catchesSnow = false,
                light = ItemLight(
                    column = 11,
                    height = 6,
                    glow = Glow(columns = 30, rows = 20),
                ),
            )

            YardItem.PersimmonTree -> ItemLook(YardItemArt.PersimmonTree)

            // Swings in the wind, so nothing stays on it.
            YardItem.Swing -> {
                val (rest, right, left) = YardItemArt.Swing
                ItemLook(
                    frames = listOf(rest, right, right, rest, left, left),
                    ticksPerFrame = 4,
                    catchesSnow = false,
                )
            }
        }
    }

    fun of(item: YardItem): ItemLook = looks.getValue(item)
}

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

import com.debugyu.kongi.domain.house.model.Furniture

/** The [ItemLook] of every piece of furniture. */
internal object FurnitureLooks {
    private val looks = Furniture.entries.associateWith { item ->
        when (item) {
            Furniture.Bed -> ItemLook(FurnitureArt.Bed)

            Furniture.Bookshelf -> ItemLook(FurnitureArt.Bookshelf)

            Furniture.Stove -> ItemLook(
                frames = FurnitureArt.Stove,
                ticksPerFrame = 3,
                light = ItemLight(column = 11, height = 11, glow = Glow(26, 26)),
                steam = SteamSource(column = 3, row = 31),
            )

            Furniture.PottedBamboo -> ItemLook(FurnitureArt.PottedBamboo)

            Furniture.TeaTable -> ItemLook(
                grid = FurnitureArt.TeaTable,
                steam = SteamSource(column = 18, row = 12),
            )

            Furniture.Rug -> ItemLook(FurnitureArt.Rug)

            Furniture.PaperLantern -> ItemLook(
                grid = FurnitureArt.PaperLantern,
                light = ItemLight(column = 7, height = 7, glow = Glow(40, 38)),
            )

            Furniture.SeaPicture -> ItemLook(FurnitureArt.SeaPicture)

            Furniture.LeafPicture -> ItemLook(FurnitureArt.LeafPicture)

            Furniture.Sofa -> ItemLook(FurnitureArt.Sofa)

            Furniture.Desk -> ItemLook(
                grid = FurnitureArt.Desk,
                light = ItemLight(column = 5, height = 17, glow = Glow(22, 20)),
            )

            Furniture.Clock -> ItemLook(FurnitureArt.Clock)

            Furniture.Cushion -> ItemLook(FurnitureArt.Cushion)

            Furniture.FloorLamp -> ItemLook(
                grid = FurnitureArt.FloorLamp,
                light = ItemLight(column = 7, height = 28, glow = Glow(32, 32)),
            )
        }
    }

    fun of(item: Furniture): ItemLook = looks.getValue(item)
}

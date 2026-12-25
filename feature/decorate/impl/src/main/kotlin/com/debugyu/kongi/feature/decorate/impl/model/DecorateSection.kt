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

package com.debugyu.kongi.feature.decorate.impl.model

import androidx.annotation.StringRes
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.feature.decorate.impl.R

/** A tab of the list: what it changes about [place]. */
internal enum class DecorateSection(val place: HousePlace) {
    Furniture(HousePlace.Cabin),
    WallsAndFloor(HousePlace.Cabin),

    /** What the window of the room looks out on. */
    View(HousePlace.Cabin),

    /** What is in the air, in the room or outside its window. */
    CabinEffects(HousePlace.Cabin),

    /** What Kongi can be given to eat, wherever it is. */
    CabinSnacks(HousePlace.Cabin),
    YardItems(HousePlace.Yard),
    Backdrop(HousePlace.Yard),
    FenceAndGround(HousePlace.Yard),
    YardEffects(HousePlace.Yard),
    YardSnacks(HousePlace.Yard),
    ;

    companion object {
        /** Returns the sections of [place]. The first one is where it opens. */
        fun of(place: HousePlace): List<DecorateSection> = entries.filter { it.place == place }
    }
}

@get:StringRes
internal val DecorateSection.labelRes: Int
    get() = when (this) {
        DecorateSection.Furniture -> R.string.decorate_section_furniture

        DecorateSection.WallsAndFloor -> R.string.decorate_section_walls_and_floor

        DecorateSection.View -> R.string.decorate_section_view

        DecorateSection.YardItems -> R.string.decorate_section_yard_items

        DecorateSection.Backdrop -> R.string.decorate_section_backdrop

        DecorateSection.FenceAndGround -> R.string.decorate_section_fence_and_ground

        DecorateSection.CabinEffects, DecorateSection.YardEffects ->
            R.string.decorate_section_effects

        DecorateSection.CabinSnacks, DecorateSection.YardSnacks -> R.string.decorate_section_snacks
    }

/**
 * What the section lists: what costs leaves first, unless the order is one of its own. Nothing where
 * it has [effects] or snacks instead.
 */
internal val DecorateSection.items: List<HouseItem>
    get() = when (this) {
        DecorateSection.Furniture -> FurnitureOrder

        DecorateSection.WallsAndFloor -> CabinWallpaper.entries + CabinFloor.entries

        DecorateSection.View, DecorateSection.Backdrop -> BackdropOrder

        DecorateSection.YardItems -> YardItemOrder

        DecorateSection.FenceAndGround -> YardFence.entries + YardGround.entries

        DecorateSection.CabinEffects,
        DecorateSection.CabinSnacks,
        DecorateSection.YardEffects,
        DecorateSection.YardSnacks,
        -> emptyList()
    }

/** The effects the section turns on and off: those that can be seen in its place, closest first. */
internal val DecorateSection.effects: List<HouseEffect>
    get() = when (this) {
        DecorateSection.CabinEffects ->
            HouseEffect.entries.filter { it.isIndoors } + HouseEffect.outdoors

        DecorateSection.YardEffects -> HouseEffect.outdoors

        DecorateSection.Furniture,
        DecorateSection.WallsAndFloor,
        DecorateSection.View,
        DecorateSection.CabinSnacks,
        DecorateSection.YardItems,
        DecorateSection.Backdrop,
        DecorateSection.FenceAndGround,
        DecorateSection.YardSnacks,
        -> emptyList()
    }

/** Whether the section lists the snacks, which are the same in the room and in the yard. */
internal val DecorateSection.hasSnacks: Boolean
    get() = this == DecorateSection.CabinSnacks || this == DecorateSection.YardSnacks

private val FurnitureOrder = listOf(
    Furniture.Sofa,
    Furniture.Desk,
    Furniture.FloorLamp,
    Furniture.PottedBamboo,
    Furniture.Bed,
    Furniture.Stove,
    Furniture.Bookshelf,
    Furniture.Clock,
    Furniture.Cushion,
    Furniture.TeaTable,
    Furniture.Rug,
    Furniture.PaperLantern,
    Furniture.SeaPicture,
    Furniture.LeafPicture,
)

private val YardItemOrder = listOf(
    YardItem.FlowerBed,
    YardItem.VegetablePatch,
    YardItem.Campfire,
    YardItem.PersimmonTree,
    YardItem.Swing,
    YardItem.Jars,
    YardItem.Deck,
    YardItem.StoneLantern,
    YardItem.Pond,
)

private val BackdropOrder = listOf(
    YardBackdrop.BambooGrove,
    YardBackdrop.CherryRiver,
    YardBackdrop.MapleMountain,
    YardBackdrop.SummerSea,
    YardBackdrop.SnowyVillage,
)

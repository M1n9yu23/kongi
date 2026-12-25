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
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.feature.decorate.impl.R

/** What the thing is called. */
@get:StringRes
internal val HouseItem.nameRes: Int
    get() = when (this) {
        is Furniture -> furnitureNameRes
        is YardItem -> yardItemNameRes
        is YardBackdrop -> backdropNameRes
        is YardFence -> fenceNameRes
        is YardGround -> groundNameRes
        is CabinWallpaper -> wallpaperNameRes
        is CabinFloor -> floorNameRes
    }

@get:StringRes
internal val Snack.nameRes: Int
    get() = when (this) {
        Snack.BambooShoot -> R.string.decorate_bamboo_shoot
        Snack.Watermelon -> R.string.decorate_watermelon
        Snack.SweetPotato -> R.string.decorate_sweet_potato
        Snack.IcePop -> R.string.decorate_ice_pop
        Snack.StrawberryCake -> R.string.decorate_strawberry_cake
    }

@get:StringRes
internal val ItemColor.nameRes: Int
    get() = when (this) {
        ItemColor.Green -> R.string.decorate_color_green
        ItemColor.Blue -> R.string.decorate_color_blue
        ItemColor.Red -> R.string.decorate_color_red
        ItemColor.Yellow -> R.string.decorate_color_yellow
        ItemColor.Wood -> R.string.decorate_color_wood
        ItemColor.DarkWood -> R.string.decorate_color_dark_wood
        ItemColor.White -> R.string.decorate_color_white
    }

private val Furniture.furnitureNameRes: Int
    get() = when (this) {
        Furniture.Bed -> R.string.decorate_bed
        Furniture.Bookshelf -> R.string.decorate_bookshelf
        Furniture.Stove -> R.string.decorate_stove
        Furniture.PottedBamboo -> R.string.decorate_potted_bamboo
        Furniture.TeaTable -> R.string.decorate_tea_table
        Furniture.Rug -> R.string.decorate_rug
        Furniture.PaperLantern -> R.string.decorate_paper_lantern
        Furniture.SeaPicture -> R.string.decorate_sea_picture
        Furniture.LeafPicture -> R.string.decorate_leaf_picture
        Furniture.Sofa -> R.string.decorate_sofa
        Furniture.Desk -> R.string.decorate_desk
        Furniture.Clock -> R.string.decorate_clock
        Furniture.Cushion -> R.string.decorate_cushion
        Furniture.FloorLamp -> R.string.decorate_floor_lamp
    }

private val YardItem.yardItemNameRes: Int
    get() = when (this) {
        YardItem.Jars -> R.string.decorate_jars
        YardItem.Deck -> R.string.decorate_deck
        YardItem.StoneLantern -> R.string.decorate_stone_lantern
        YardItem.Pond -> R.string.decorate_pond
        YardItem.FlowerBed -> R.string.decorate_flower_bed
        YardItem.VegetablePatch -> R.string.decorate_vegetable_patch
        YardItem.Campfire -> R.string.decorate_campfire
        YardItem.PersimmonTree -> R.string.decorate_persimmon_tree
        YardItem.Swing -> R.string.decorate_swing
    }

private val YardBackdrop.backdropNameRes: Int
    get() = when (this) {
        YardBackdrop.BambooGrove -> R.string.decorate_bamboo_grove
        YardBackdrop.CherryRiver -> R.string.decorate_cherry_river
        YardBackdrop.SummerSea -> R.string.decorate_summer_sea
        YardBackdrop.MapleMountain -> R.string.decorate_maple_mountain
        YardBackdrop.SnowyVillage -> R.string.decorate_snowy_village
    }

private val YardFence.fenceNameRes: Int
    get() = when (this) {
        YardFence.StoneWall -> R.string.decorate_stone_wall
        YardFence.WoodenFence -> R.string.decorate_wooden_fence
        YardFence.None -> R.string.decorate_no_fence
    }

private val YardGround.groundNameRes: Int
    get() = when (this) {
        YardGround.Grass -> R.string.decorate_grass
        YardGround.DirtPath -> R.string.decorate_dirt_path
        YardGround.SteppingStones -> R.string.decorate_stepping_stones
        YardGround.Sand -> R.string.decorate_sand
        YardGround.Snow -> R.string.decorate_snow
    }

private val CabinWallpaper.wallpaperNameRes: Int
    get() = when (this) {
        CabinWallpaper.LeafStripes -> R.string.decorate_leaf_stripes
        CabinWallpaper.Clouds -> R.string.decorate_clouds
        CabinWallpaper.Flowers -> R.string.decorate_flowers
        CabinWallpaper.WoodPanels -> R.string.decorate_wood_panels
    }

private val CabinFloor.floorNameRes: Int
    get() = when (this) {
        CabinFloor.Floorboards -> R.string.decorate_floorboards
        CabinFloor.DarkFloorboards -> R.string.decorate_dark_floorboards
        CabinFloor.CheckedTiles -> R.string.decorate_checked_tiles
        CabinFloor.OiledPaper -> R.string.decorate_oiled_paper
    }

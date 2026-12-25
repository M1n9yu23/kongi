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

import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.ui.house.placeFor

/** Everything about the house that the user arranges by hand. */
internal data class HouseLayout(val cabin: Cabin, val yard: Yard, val ambience: Ambience) {

    /** Returns where [item] is, or null while it is put away. */
    operator fun get(item: PlaceableItem): PlacedItem? = when (item) {
        is Furniture -> cabin[item]
        is YardItem -> yard[item]
    }

    fun put(placed: PlacedItem): HouseLayout = when (placed) {
        is PlacedFurniture -> copy(cabin = cabin.put(placed))
        is PlacedYardItem -> copy(yard = yard.put(placed))
    }

    fun putAway(item: PlaceableItem): HouseLayout = when (item) {
        is Furniture -> copy(cabin = cabin.putAway(item))
        is YardItem -> copy(yard = yard.putAway(item))
    }

    fun flip(item: PlaceableItem): HouseLayout = when (item) {
        is Furniture -> copy(cabin = cabin.flip(item))
        is YardItem -> copy(yard = yard.flip(item))
    }

    /** Returns the colour [item] has, or null if it comes in one look only. */
    fun colorOf(item: HouseItem): ItemColor? = if (item is Furniture) cabin.colorOf(item) else null

    /** Returns this layout with [item] in the next of its [PlaceableItem.colors], if it has any. */
    fun recolor(item: PlaceableItem): HouseLayout = when (item) {
        is Furniture -> copy(cabin = cabin.recolor(item))
        is YardItem -> this
    }

    /** Whether [item] is what the user sees where [section] changes something. */
    fun uses(item: HouseItem, section: DecorateSection): Boolean = when (item) {
        is PlaceableItem -> this[item] != null

        is YardBackdrop ->
            item == if (section == DecorateSection.View) cabin.view else yard.backdrop

        is YardFence -> item == yard.fence

        is YardGround -> item == yard.ground

        is CabinWallpaper -> item == cabin.wallpaper

        is CabinFloor -> item == cabin.floor
    }

    /**
     * Returns this layout with [item] in use where [section] changes something: put at a good place, or
     * instead of the one of its kind that was there.
     */
    fun using(item: HouseItem, section: DecorateSection): HouseLayout = when {
        uses(item, section) -> this

        else -> when (item) {
            is Furniture -> put(cabin.placeFor(item))

            is YardItem -> put(yard.placeFor(item))

            is YardBackdrop -> if (section == DecorateSection.View) {
                copy(cabin = cabin.copy(view = item))
            } else {
                copy(yard = yard.copy(backdrop = item))
            }

            is YardFence -> copy(yard = yard.copy(fence = item))

            is YardGround -> copy(yard = yard.copy(ground = item))

            is CabinWallpaper -> copy(cabin = cabin.copy(wallpaper = item))

            is CabinFloor -> copy(cabin = cabin.copy(floor = item))
        }
    }

    /**
     * Returns the section that changes what is different in [other], or null if that can be seen in the
     * room and in the yard alike, as the light and the rain can.
     */
    fun sectionOfChangeTo(other: HouseLayout): DecorateSection? = when {
        cabin.view != other.cabin.view -> DecorateSection.View

        cabin.wallpaper != other.cabin.wallpaper || cabin.floor != other.cabin.floor ->
            DecorateSection.WallsAndFloor

        cabin != other.cabin -> DecorateSection.Furniture

        yard.backdrop != other.yard.backdrop -> DecorateSection.Backdrop

        yard.fence != other.yard.fence || yard.ground != other.yard.ground ->
            DecorateSection.FenceAndGround

        yard != other.yard -> DecorateSection.YardItems

        ambience.indoors != other.ambience.indoors -> DecorateSection.CabinEffects

        else -> null
    }
}

private val Ambience.indoors: Set<HouseEffect> get() = effects.filter { it.isIndoors }.toSet()

/** The part of the house this can be put in. */
internal val PlaceableItem.place: HousePlace
    get() = when (this) {
        is Furniture -> HousePlace.Cabin
        is YardItem -> HousePlace.Yard
    }

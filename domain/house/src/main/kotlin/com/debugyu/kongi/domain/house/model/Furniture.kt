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
 * A thing that can be put in the cabin.
 *
 * @property spot the part of the room it belongs to.
 */
enum class Furniture(val spot: FurnitureSpot, override val price: Int = 0) : PlaceableItem {
    Bed(FurnitureSpot.Floor),
    Bookshelf(FurnitureSpot.Floor),

    /** An iron stove that is always lit, and lights the room around it at night. */
    Stove(FurnitureSpot.Floor),
    PottedBamboo(FurnitureSpot.Floor),

    /** A low table with a teapot and a cup. */
    TeaTable(FurnitureSpot.Floor),
    Rug(FurnitureSpot.FloorCovering),

    /** Lights the room around it at night. */
    PaperLantern(FurnitureSpot.Ceiling),

    /** A framed picture of a sailing boat. */
    SeaPicture(FurnitureSpot.Wall),

    /** A framed picture of a bamboo leaf. */
    LeafPicture(FurnitureSpot.Wall),
    Sofa(FurnitureSpot.Floor, price = 40),

    /** Has a small lamp on it, which lights the room around it at night. */
    Desk(FurnitureSpot.Floor, price = 50),
    Clock(FurnitureSpot.Wall),
    Cushion(FurnitureSpot.Floor),

    /** Lights the room around it at night. */
    FloorLamp(FurnitureSpot.Floor, price = 30),
    ;

    override val hangs: Boolean
        get() = spot == FurnitureSpot.Wall || spot == FurnitureSpot.Ceiling

    /** A mirrored clock would tell the wrong time. */
    override val isFlippable: Boolean get() = this != Clock

    /**
     * Leaves out the two that lose their colour at night: a yellow rug turns grey, and a red
     * lampshade purple.
     */
    override val colors: List<ItemColor>
        get() = when (this) {
            Sofa -> listOf(ItemColor.Green, ItemColor.Blue, ItemColor.Red, ItemColor.Yellow)

            Bed, Cushion ->
                listOf(ItemColor.Blue, ItemColor.Green, ItemColor.Red, ItemColor.Yellow)

            Rug -> listOf(ItemColor.Red, ItemColor.Green, ItemColor.Blue)

            FloorLamp -> listOf(ItemColor.Yellow, ItemColor.Green, ItemColor.Blue)

            PottedBamboo ->
                listOf(ItemColor.Red, ItemColor.Blue, ItemColor.Yellow, ItemColor.White)

            Desk, Bookshelf, TeaTable ->
                listOf(ItemColor.Wood, ItemColor.DarkWood, ItemColor.White)

            Stove, PaperLantern, SeaPicture, LeafPicture, Clock -> emptyList()
        }
}

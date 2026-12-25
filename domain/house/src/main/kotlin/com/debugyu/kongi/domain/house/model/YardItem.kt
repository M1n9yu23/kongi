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

/** A thing that can stand in the yard. */
enum class YardItem(override val price: Int = 0) : PlaceableItem {
    /** Three earthenware jars for sauces. */
    Jars,

    /** A low wooden deck Kongi can sit on. */
    Deck,

    /** Lights the yard around it at night. */
    StoneLantern,

    /** Freezes over in the snow. */
    Pond,
    FlowerBed(price = 25),
    VegetablePatch(price = 30),

    /** Lights the yard around it at night. */
    Campfire(price = 35),
    PersimmonTree(price = 45),
    Swing(price = 50),
    ;

    override val hangs: Boolean get() = false
    override val isFlippable: Boolean get() = true
    override val colors: List<ItemColor> get() = emptyList()
}

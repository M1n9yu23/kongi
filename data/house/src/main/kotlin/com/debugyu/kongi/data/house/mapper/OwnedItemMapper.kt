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

package com.debugyu.kongi.data.house.mapper

import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem

/** The row for [this] item, paid for at its current price. */
internal fun HouseItem.toOwnedEntity(): OwnedItemEntity {
    val kind = when (this) {
        is Furniture -> "furniture"
        is YardItem -> "yard_item"
        is YardBackdrop -> "backdrop"
        is YardFence -> "fence"
        is YardGround -> "ground"
        is CabinWallpaper -> "wallpaper"
        is CabinFloor -> "cabin_floor"
    }
    return OwnedItemEntity(kind = kind, item = name, leavesSpent = price)
}

/** The item a stored row stands for, or null for one this version of the app does not know. */
internal fun OwnedItemEntity.toItemOrNull(): HouseItem? = itemsByKey[kind to item]

private val itemsByKey: Map<Pair<String, String>, HouseItem> =
    HouseItem.all.associateBy { item -> item.toOwnedEntity().let { it.kind to it.item } }

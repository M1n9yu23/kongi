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

import com.debugyu.kongi.data.house.dto.PlacedItemDto
import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.CabinEntity
import com.debugyu.kongi.data.house.entity.YardEntity
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import kotlinx.serialization.json.Json

/** Lets a field added by a newer version of the app pass, as after restoring its data here. */
private val layoutJson = Json { ignoreUnknownKeys = true }

private const val EFFECT_SEPARATOR = ","

/**
 * Reads a stored cabin. Furniture this version does not know is left out, and an unknown view,
 * wallpaper or floor becomes the one every house starts with. A piece in a colour it does not come in has its first
 * one.
 */
internal fun CabinEntity.toCabin(): Cabin = Cabin(
    view = enumOrNull(view) ?: Cabin.Default.view,
    furniture = furniture.toPlacedItems().mapNotNull { placed ->
        enumOrNull<Furniture>(placed.item)?.let {
            PlacedFurniture(it, placed.column, placed.row, placed.flipped)
        }
    },
    colors = layoutJson.decodeFromString<Map<String, String>>(colors).mapNotNull { (item, color) ->
        val furniture = enumOrNull<Furniture>(item) ?: return@mapNotNull null
        enumOrNull<ItemColor>(color)?.takeIf { it in furniture.colors }?.let { furniture to it }
    }.toMap(),
    wallpaper = enumOrNull(wallpaper) ?: Cabin.Default.wallpaper,
    floor = enumOrNull(floor) ?: Cabin.Default.floor,
)

/** The row for [this] cabin, changed at [updatedAt] in epoch milliseconds. */
internal fun Cabin.toEntity(updatedAt: Long): CabinEntity = CabinEntity(
    view = view.name,
    furniture = furniture
        .map { PlacedItemDto(it.item.name, it.column, it.row, it.flipped) }
        .toJson(),
    colors = layoutJson.encodeToString(
        colors.entries.associate { (item, color) -> item.name to color.name },
    ),
    wallpaper = wallpaper.name,
    floor = floor.name,
    updatedAt = updatedAt,
)

/** Reads a stored yard, treating what this version does not know as [toCabin] does. */
internal fun YardEntity.toYard(): Yard = Yard(
    backdrop = enumOrNull(backdrop) ?: Yard.Default.backdrop,
    fence = enumOrNull(fence) ?: Yard.Default.fence,
    ground = enumOrNull(ground) ?: Yard.Default.ground,
    items = items.toPlacedItems().mapNotNull { placed ->
        enumOrNull<YardItem>(placed.item)?.let {
            PlacedYardItem(it, placed.column, placed.row, placed.flipped)
        }
    },
)

internal fun Yard.toEntity(updatedAt: Long): YardEntity = YardEntity(
    backdrop = backdrop.name,
    fence = fence.name,
    ground = ground.name,
    items = items.map { PlacedItemDto(it.item.name, it.column, it.row, it.flipped) }.toJson(),
    updatedAt = updatedAt,
)

/**
 * Reads the stored air, treating what this version does not know as [toCabin] does. At a time of day
 * it does not know, the house follows the clock.
 */
internal fun AmbienceEntity.toAmbience(): Ambience = Ambience(
    effects = effects.split(EFFECT_SEPARATOR).mapNotNullTo(mutableSetOf()) { enumOrNull(it) },
    strength = enumOrNull(strength) ?: Ambience.Default.strength,
    time = time?.let { enumOrNull<HouseTime>(it) },
    changesDaily = changesDaily,
)

internal fun Ambience.toEntity(updatedAt: Long): AmbienceEntity = AmbienceEntity(
    effects = effects.sorted().joinToString(EFFECT_SEPARATOR) { it.name },
    strength = strength.name,
    time = time?.name,
    changesDaily = changesDaily,
    updatedAt = updatedAt,
)

private fun String.toPlacedItems(): List<PlacedItemDto> = layoutJson.decodeFromString(this)

private fun List<PlacedItemDto>.toJson(): String = layoutJson.encodeToString(this)

private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? =
    enumValues<T>().find { it.name == name }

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

package com.debugyu.kongi.data.watchtoday.mapper

import com.debugyu.kongi.data.watchsync.protocol.dto.HomeAirDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiHomeDto
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedFurniture

/**
 * Reads the room the phone sent. Things only a newer phone app knows are left out, and an unknown
 * view, wallpaper or floor becomes the one every house starts with, until the watch app catches up.
 */
internal fun KongiHomeDto.toCabin(): Cabin = Cabin(
    view = enumOrNull(view) ?: Cabin.Default.view,
    furniture = furniture.mapNotNull { placed ->
        enumOrNull<Furniture>(placed.item)?.let {
            PlacedFurniture(it, placed.column, placed.row, placed.flipped)
        }
    },
    colors = colors.mapNotNull { (item, color) ->
        val furniture = enumOrNull<Furniture>(item) ?: return@mapNotNull null
        enumOrNull<ItemColor>(color)?.takeIf { it in furniture.colors }?.let { furniture to it }
    }.toMap(),
    wallpaper = enumOrNull(wallpaper) ?: Cabin.Default.wallpaper,
    floor = enumOrNull(floor) ?: Cabin.Default.floor,
)

/** Reads the air the phone sent. At a time of day this app does not know, it follows the clock. */
internal fun HomeAirDto.toAmbience(): Ambience = Ambience(
    effects = effects.mapNotNullTo(mutableSetOf()) { enumOrNull(it) },
    strength = enumOrNull(strength) ?: Ambience.Default.strength,
    time = time?.let { enumOrNull<HouseTime>(it) },
    changesDaily = changesDaily,
)

private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? =
    enumValues<T>().find { it.name == name }

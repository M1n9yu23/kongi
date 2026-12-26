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

package com.debugyu.kongi.data.watchsync.mapper

import com.debugyu.kongi.data.watchsync.protocol.dto.HomeAirDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HomeFurnitureDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiHomeDto
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.House

/** Returns the part of the house the watch shows: the room and the air, without the yard. */
internal fun House.toKongiHomeDto(): KongiHomeDto = KongiHomeDto(
    view = cabin.view.name,
    wallpaper = cabin.wallpaper.name,
    floor = cabin.floor.name,
    furniture = cabin.furniture.map {
        HomeFurnitureDto(it.item.name, it.column, it.row, it.flipped)
    },
    colors = cabin.colors.entries.associate { (item, color) -> item.name to color.name },
    air = ambience.toHomeAirDto(),
)

private fun Ambience.toHomeAirDto() = HomeAirDto(
    // Sorted, so that the same air is the same bytes and is not sent again.
    effects = effects.sorted().map { it.name },
    strength = strength.name,
    time = time?.name,
    changesDaily = changesDaily,
)

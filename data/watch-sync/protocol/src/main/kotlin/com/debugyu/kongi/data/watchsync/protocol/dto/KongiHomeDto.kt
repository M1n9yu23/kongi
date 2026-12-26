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

package com.debugyu.kongi.data.watchsync.protocol.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Kongi's room as the user arranged it, and the air of the house. The yard stays on the phone.
 *
 * Everything in it travels by its Kotlin name, as in [TodaySnapshotDto]. A reader leaves out the
 * furniture, colours and effects it does not know, and shows what every house starts with in place
 * of an unknown view, wallpaper, floor or strength.
 *
 * @property colors the colour of each piece the user recoloured, by the name of the piece.
 */
@Serializable
data class KongiHomeDto(
    @SerialName("view") val view: String,
    @SerialName("wallpaper") val wallpaper: String,
    @SerialName("floor") val floor: String,
    @SerialName("furniture") val furniture: List<HomeFurnitureDto> = emptyList(),
    @SerialName("colors") val colors: Map<String, String> = emptyMap(),
    @SerialName("air") val air: HomeAirDto? = null,
)

/**
 * A piece of furniture at its place, in the art pixels of the room.
 *
 * @property row the lowest row of the piece, counted down from the back edge of the floor.
 */
@Serializable
data class HomeFurnitureDto(
    @SerialName("item") val item: String,
    @SerialName("column") val column: Int,
    @SerialName("row") val row: Int,
    @SerialName("flipped") val flipped: Boolean = false,
)

/**
 * What is in the air of the house.
 *
 * @property time the time of day it always is, or null to follow the watch's own clock.
 * @property changesDaily whether the outdoor effect follows from the date, which the watch works out
 *   for its own today.
 */
@Serializable
data class HomeAirDto(
    @SerialName("effects") val effects: List<String> = emptyList(),
    @SerialName("strength") val strength: String,
    @SerialName("time") val time: String? = null,
    @SerialName("changesDaily") val changesDaily: Boolean = false,
)

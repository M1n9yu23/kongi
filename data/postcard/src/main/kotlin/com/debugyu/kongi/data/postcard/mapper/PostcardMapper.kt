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

package com.debugyu.kongi.data.postcard.mapper

import com.debugyu.kongi.data.postcard.dto.KeptHabitDto
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.KeptHabit
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import kotlinx.serialization.json.Json

/** Lets a field added by a newer version of the app pass, as after restoring its data here. */
private val postcardJson = Json { ignoreUnknownKeys = true }

/**
 * Reads a stored postcard. One from a place this version does not know becomes one from the bamboo
 * grove rather than disappearing, so the week's record stays and the week does not get another.
 */
internal fun PostcardEntity.toPostcard(): Postcard = Postcard(
    firstDay = firstDay,
    place = PostcardPlace.entries.find { it.name == place } ?: PostcardPlace.BambooGrove,
    stage = KongiStage.entries.find { it.name == stage } ?: KongiStage.Newborn,
    keptHabits = postcardJson.decodeFromString<List<KeptHabitDto>>(keptHabits).map { habit ->
        KeptHabit(
            name = habit.name,
            icon = HabitIcon.entries.find { it.name == habit.icon } ?: HabitIcon.BAMBOO,
            days = habit.days,
        )
    },
    opensBackdrop = opensBackdrop,
    returnedLeaves = returnedLeaves,
    isRead = isRead,
)

internal fun Postcard.toEntity(): PostcardEntity = PostcardEntity(
    firstDay = firstDay,
    place = place.name,
    stage = stage.name,
    keptHabits = postcardJson.encodeToString(
        keptHabits.map { KeptHabitDto(it.name, it.icon.name, it.days) },
    ),
    opensBackdrop = opensBackdrop,
    returnedLeaves = returnedLeaves,
    isRead = isRead,
)

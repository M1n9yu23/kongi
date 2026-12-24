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

package com.debugyu.kongi.data.habit.mapper

import com.debugyu.kongi.data.habit.entity.CheckInEntity
import com.debugyu.kongi.data.habit.entity.LeafEntity
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import java.time.Instant

/** Reads a stored row. */
internal fun CheckInEntity.toCheckIn(): CheckIn = CheckIn(
    habitId = HabitId(habitId),
    date = date,
    count = count,
    target = target,
)

/** The row that stores [this] day as changed on this device at [updatedAt]. */
internal fun CheckIn.toEntity(updatedAt: Instant): CheckInEntity = CheckInEntity(
    habitId = habitId.value,
    date = date,
    count = count,
    target = target,
    updatedAt = updatedAt,
)

/** The leaf [this] day earns the habit with [habitSyncId], or null when the day is not filled. */
internal fun CheckInEntity.earnedLeaf(habitSyncId: String): LeafEntity? =
    if (toCheckIn().isFilled) LeafEntity(habitSyncId, date) else null

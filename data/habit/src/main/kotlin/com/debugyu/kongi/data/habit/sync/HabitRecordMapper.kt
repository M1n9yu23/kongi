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

package com.debugyu.kongi.data.habit.sync

import com.debugyu.kongi.data.habit.entity.CheckInEntity
import com.debugyu.kongi.data.habit.entity.HabitEntity
import java.time.Instant

/** The habit's fields as the backup keeps them. */
internal fun HabitEntity.toRecord(): HabitRecord = HabitRecord(
    name = name,
    icon = icon,
    scheduleDays = scheduleDays,
    timesPerWeek = timesPerWeek,
    dailyTarget = dailyTarget,
    reminderTimes = reminderTimes.orEmpty(),
    archived = archived,
    createdOn = createdOn,
    createdAt = createdAt,
    position = position,
)

/** What the backup should hear about this pending habit. */
internal fun HabitEntity.toChange(): HabitChange =
    if (deleted) HabitChange.Deleted(updatedAt) else HabitChange.Saved(toRecord(), updatedAt)

/**
 * [this] row with the fields of a habit the backup changed at [updatedAt]. The row is not pending:
 * it now matches the backup.
 */
internal fun HabitEntity.withRecord(record: HabitRecord, updatedAt: Instant): HabitEntity = copy(
    name = record.name,
    icon = record.icon,
    scheduleDays = record.scheduleDays,
    timesPerWeek = record.timesPerWeek,
    dailyTarget = record.dailyTarget,
    reminderTimes = record.reminderTimes.ifEmpty { null },
    archived = record.archived,
    createdOn = record.createdOn,
    createdAt = record.createdAt,
    position = record.position,
    updatedAt = updatedAt,
    pending = false,
    deleted = false,
)

/** A new row for a habit that so far exists only in the backup. */
internal fun HabitRecord.toNewEntity(syncId: String, updatedAt: Instant): HabitEntity = HabitEntity(
    name = name,
    icon = icon,
    scheduleDays = scheduleDays,
    timesPerWeek = timesPerWeek,
    dailyTarget = dailyTarget,
    reminderTimes = reminderTimes.ifEmpty { null },
    archived = archived,
    createdOn = createdOn,
    createdAt = createdAt,
    position = position,
    syncId = syncId,
    updatedAt = updatedAt,
    pending = false,
)

internal fun CheckInEntity.toDayRecord(): DayRecord = DayRecord(date, count, target, updatedAt)

/** The row for a day the backup changed, matching the backup. */
internal fun DayRecord.toEntity(habitId: Long): CheckInEntity = CheckInEntity(
    habitId = habitId,
    date = date,
    count = count,
    target = target,
    updatedAt = updatedAt,
    pending = false,
)

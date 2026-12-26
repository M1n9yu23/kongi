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

import com.debugyu.kongi.data.habit.entity.HabitEntity
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Reads a stored row.
 *
 * An icon name this version does not know, such as one written by a newer app version and
 * restored here, falls back to [HabitIcon.BAMBOO], the icon of habits that fit no other.
 */
internal fun HabitEntity.toHabit(): Habit = Habit(
    id = HabitId(id),
    name = name,
    icon = HabitIcon.entries.find { it.name == icon } ?: HabitIcon.BAMBOO,
    schedule = scheduleOf(scheduleDays, timesPerWeek),
    dailyTarget = dailyTarget,
    reminderTimes = reminderTimes.orEmpty(),
    archived = archived,
    createdOn = createdOn,
)

/**
 * The row for a new, unarchived habit made on this device at [createdAt] and listed at
 * [position], waiting to be sent to the backup; SQLite assigns its id on insert.
 */
internal fun HabitDraft.toNewEntity(
    createdOn: LocalDate,
    createdAt: Instant,
    position: Long,
): HabitEntity = HabitEntity(
    name = name,
    icon = icon.name,
    scheduleDays = schedule.toDaysMask(),
    timesPerWeek = (schedule as? Schedule.TimesPerWeek)?.times,
    dailyTarget = dailyTarget,
    reminderTimes = reminderTimes.ifEmpty { null },
    archived = false,
    createdOn = createdOn,
    createdAt = createdAt,
    position = position,
    syncId = newSyncId(),
    updatedAt = createdAt,
)

/**
 * The row for [this] habit as changed on this device at [updatedAt], waiting to be sent to the
 * backup. The domain model leaves out what only storage and the backup need, so [stored], the
 * habit's current row, supplies its [HabitEntity.createdAt], [HabitEntity.position] and
 * [HabitEntity.syncId].
 */
internal fun Habit.toEntity(stored: HabitEntity, updatedAt: Instant): HabitEntity = HabitEntity(
    id = id.value,
    name = name,
    icon = icon.name,
    scheduleDays = schedule.toDaysMask(),
    timesPerWeek = (schedule as? Schedule.TimesPerWeek)?.times,
    dailyTarget = dailyTarget,
    reminderTimes = reminderTimes.ifEmpty { null },
    archived = archived,
    createdOn = createdOn,
    createdAt = stored.createdAt,
    position = stored.position,
    syncId = stored.syncId,
    updatedAt = updatedAt,
)

/** A random id for a habit in the backup: 32 hex digits, like the ones the migration made. */
internal fun newSyncId(): String = UUID.randomUUID().toString().replace("-", "")

/**
 * Daily is stored as null rather than all seven bits, so a weekly habit with every day chosen
 * reads back as weekly.
 */
private fun Schedule.toDaysMask(): Int? = when (this) {
    Schedule.Daily, is Schedule.TimesPerWeek -> null
    is Schedule.Weekly -> days.fold(0) { mask, day -> mask or day.bit }
}

private fun scheduleOf(daysMask: Int?, timesPerWeek: Int?): Schedule = when {
    daysMask != null ->
        Schedule.Weekly(DayOfWeek.entries.filterTo(mutableSetOf()) { daysMask and it.bit != 0 })

    timesPerWeek != null -> Schedule.TimesPerWeek(timesPerWeek)

    else -> Schedule.Daily
}

/** ISO numbers the days 1 (Monday) to 7 (Sunday). */
private val DayOfWeek.bit: Int get() = 1 shl (value - 1)

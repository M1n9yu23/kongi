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

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * One habit's document in the cloud backup: the habit and every day recorded for it, so a habit
 * and its days always arrive together.
 *
 * @property habit the habit's fields, or null in a deletion mark or a document that has only days.
 * @property updatedAt when [habit] or its deletion was last changed; null when the document has
 *   neither.
 * @property leaves the days the habit earned a leaf on, which outlive the days and the habit.
 */
internal data class HabitDocument(
    val syncId: String,
    val habit: HabitRecord?,
    val deleted: Boolean,
    val updatedAt: Instant?,
    val days: List<DayRecord>,
    val leaves: Set<LocalDate>,
)

/**
 * A habit's fields as the backup keeps them, in the same form as its `habit.db` row.
 *
 * @property createdAt when the habit was made; never changes once the habit exists.
 * @property position the habit's place in the user's order; lower comes first.
 */
internal data class HabitRecord(
    val name: String,
    val icon: String,
    val scheduleDays: Int?,
    val timesPerWeek: Int?,
    val dailyTarget: Int,
    val reminderTimes: List<LocalTime>,
    val archived: Boolean,
    val createdOn: LocalDate,
    val createdAt: Instant,
    val position: Long,
)

/** One day of one habit; a [count] of 0 marks a day undone. */
internal data class DayRecord(
    val date: LocalDate,
    val count: Int,
    val target: Int,
    val updatedAt: Instant,
)

/**
 * The backup documents written after the cursor the listening started from.
 *
 * @property fromServer whether the server confirmed these; false when they come from the device's
 *   cache, as they do offline, and may miss changes made elsewhere.
 * @property newestServerTime the newest server write time among [documents], for the next cursor.
 */
internal data class HabitBackupSnapshot(
    val documents: List<HabitDocument>,
    val fromServer: Boolean,
    val newestServerTime: Instant?,
)

/**
 * What one habit's document receives from the device.
 *
 * @property leaves the days to add to the ones the document lists. With a deletion, which replaces
 *   the document, every leaf the device knows of.
 */
internal data class HabitUpload(
    val syncId: String,
    val change: HabitChange?,
    val days: List<DayRecord>,
    val leaves: Set<LocalDate>,
)

internal sealed interface HabitChange {

    val updatedAt: Instant

    /** The habit as changed at [updatedAt]; replaces its fields and keeps its days. */
    data class Saved(val habit: HabitRecord, override val updatedAt: Instant) : HabitChange

    /**
     * The habit deleted at [updatedAt]; replaces the whole document with a deletion mark and the
     * habit's leaves.
     */
    data class Deleted(override val updatedAt: Instant) : HabitChange
}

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

package com.debugyu.kongi.data.habit.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * One row of the `habits` table.
 *
 * The id is an `AUTOINCREMENT` key, so SQLite never hands a deleted habit's id to a newer one.
 *
 * @property icon the [com.debugyu.kongi.domain.habit.model.HabitIcon] constant's name. Names
 *   survive constants being appended; ordinals would not survive a reorder.
 * @property scheduleDays a bit mask of the days the habit is due, bit 0 being Monday, or null for
 *   one that names no days.
 * @property timesPerWeek how many days a week the habit asks for when it names none. Null together
 *   with [scheduleDays] means every day; with both set, [scheduleDays] counts.
 * @property reminderTimes the times of day the habit reminds at, or null for none. The column is
 *   named for the single time it held at first, and one time is stored the same way as before.
 * @property createdAt when the habit was made, on whichever device made it.
 * @property position where lists show the habit: lower comes first, and habits that share one go
 *   by [createdAt]. It starts out as [createdAt] in epoch milliseconds, so a habit nobody moved
 *   needs nothing from the backup to have the same place on every device.
 * @property syncId the habit's id in the cloud backup, random so habits made on two devices never
 *   share one. The local [id] stays the key everything on the device uses.
 * @property updatedAt when the habit was last changed, on whichever device changed it. The later
 *   change wins when a device and the backup disagree.
 * @property pending whether the habit changed on this device since it was last sent to the backup.
 * @property deleted a deletion mark kept until the deletion reaches the backup. Its check-ins and
 *   name are already gone; nothing outside the sync reads a marked row.
 */
@Entity(tableName = "habits", indices = [Index(value = ["sync_id"], unique = true)])
internal data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    @ColumnInfo(name = "schedule_days") val scheduleDays: Int?,
    @ColumnInfo(name = "times_per_week") val timesPerWeek: Int?,
    @ColumnInfo(name = "daily_target") val dailyTarget: Int,
    @ColumnInfo(name = "reminder_time") val reminderTimes: List<LocalTime>?,
    val archived: Boolean,
    @ColumnInfo(name = "created_on") val createdOn: LocalDate,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    val position: Long,
    @ColumnInfo(name = "sync_id") val syncId: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    val pending: Boolean = true,
    val deleted: Boolean = false,
)

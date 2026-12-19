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
import androidx.room.ForeignKey
import androidx.room.Index
import java.time.Instant
import java.time.LocalDate

/**
 * One row of the `check_ins` table: the completions of one habit on one local date.
 *
 * Deleting a habit deletes its rows. The primary key starts with [habitId], which serves the
 * per-habit history; the index on [date] serves the date range every screen asks for.
 *
 * @property count the completions; 0 marks a day undone on this device, kept only until the undo
 *   reaches the cloud backup. The queries the screens read skip such rows.
 * @property updatedAt when the day was last changed, on whichever device changed it. The later
 *   change wins when a device and the backup disagree.
 * @property pending whether the day changed on this device since it was last sent to the backup.
 */
@Entity(
    tableName = "check_ins",
    primaryKeys = ["habit_id", "date"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("date")],
)
internal data class CheckInEntity(
    @ColumnInfo(name = "habit_id") val habitId: Long,
    val date: LocalDate,
    val count: Int,
    val target: Int,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    val pending: Boolean = true,
)

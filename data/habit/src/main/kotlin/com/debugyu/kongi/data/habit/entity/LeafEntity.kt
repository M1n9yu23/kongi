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
import java.time.LocalDate

/**
 * One row of the `leaves` table: the bamboo leaf one habit earned on one date.
 *
 * The primary key is what makes a day earn a leaf only once, however often it is filled and
 * undone. Rows are never deleted on their own, so nothing the user does takes a leaf back.
 *
 * @property habitSyncId the habit's id in the backup rather than its row id: every device calls
 *   the habit by it, and it means something after the habit is gone. There is no foreign key, so
 *   the leaf outlives the habit.
 * @property pending whether the backup may not have the leaf yet.
 */
@Entity(tableName = "leaves", primaryKeys = ["habit_sync_id", "date"])
internal data class LeafEntity(
    @ColumnInfo(name = "habit_sync_id") val habitSyncId: String,
    val date: LocalDate,
    val pending: Boolean = true,
)

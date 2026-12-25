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

package com.debugyu.kongi.data.postcard.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * One row of the `postcards` table.
 *
 * @property firstDay the first day of the week it is about. As the key it keeps a week from getting
 *   two.
 * @property place the constant's name.
 * @property stage the constant's name.
 * @property keptHabits a JSON list of [com.debugyu.kongi.data.postcard.dto.KeptHabitDto]. A postcard
 *   is always read whole, so its habits need no table of their own.
 */
@Entity(tableName = "postcards")
internal data class PostcardEntity(
    @PrimaryKey @ColumnInfo(name = "first_day") val firstDay: LocalDate,
    val place: String,
    val stage: String,
    @ColumnInfo(name = "kept_habits") val keptHabits: String,
    @ColumnInfo(name = "opens_backdrop") val opensBackdrop: Boolean,
    @ColumnInfo(name = "returned_leaves") val returnedLeaves: Int,
    @ColumnInfo(name = "is_read") val isRead: Boolean,
)

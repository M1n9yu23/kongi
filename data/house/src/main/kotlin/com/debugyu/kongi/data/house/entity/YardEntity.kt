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

package com.debugyu.kongi.data.house.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * The single row of the `yard` table: how the user arranged the yard. There is none until the
 * first save.
 *
 * [backdrop], [fence] and [ground] hold constant names.
 *
 * @property items the placed things as JSON, like [CabinEntity.furniture].
 * @property updatedAt as in [CabinEntity.updatedAt].
 */
@Entity(tableName = "yard")
internal data class YardEntity(
    @PrimaryKey val id: Int = ONLY_ID,
    val backdrop: String,
    val fence: String,
    val ground: String,
    val items: String,
    @ColumnInfo(name = "updated_at", defaultValue = "0") val updatedAt: Long = 0,
) {
    companion object {
        /** The id of the one row the table ever holds. */
        const val ONLY_ID: Int = 0
    }
}

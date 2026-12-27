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
 * The single row of the `cabin` table: how the user arranged the cabin. There is none until the
 * first save.
 *
 * @property view the backdrop's constant name.
 * @property furniture the placed furniture as JSON, a list of
 *   [com.debugyu.kongi.data.house.dto.PlacedItemDto]. The cabin is only ever read and replaced as
 *   a whole, so the list needs no table of its own.
 * @property colors the colours the user picked as a JSON object, from the furniture's constant name
 *   to the colour's.
 * @property wallpaper the constant's name.
 * @property floor the constant's name.
 * @property updatedAt when the user last changed it, in epoch milliseconds, which decides between
 *   two devices; 0 for a row from before this was kept.
 */
@Entity(tableName = "cabin")
internal data class CabinEntity(
    @PrimaryKey val id: Int = ONLY_ID,
    val view: String,
    val furniture: String,
    @ColumnInfo(defaultValue = "{}") val colors: String = "{}",
    @ColumnInfo(defaultValue = "LeafStripes") val wallpaper: String = "LeafStripes",
    @ColumnInfo(defaultValue = "Floorboards") val floor: String = "Floorboards",
    @ColumnInfo(name = "updated_at", defaultValue = "0") val updatedAt: Long = 0,
) {
    companion object {
        /** The id of the one row the table ever holds. */
        const val ONLY_ID: Int = 0
    }
}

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

package com.debugyu.kongi.data.pet.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * The single row of the `pet` table: the adopted Kongi.
 *
 * There is one Kongi per user, so [id] is always [ONLY_ID] and adopting again replaces the row.
 *
 * @property renamedAt when the user last renamed it, in epoch milliseconds, which decides between
 *   two names of the same Kongi in a sync; 0 while it has the name it was adopted with.
 */
@Entity(tableName = "pet")
internal data class PetEntity(
    @PrimaryKey val id: Int = ONLY_ID,
    val name: String,
    @ColumnInfo(name = "adopted_on") val adoptedOn: LocalDate,
    @ColumnInfo(name = "renamed_at", defaultValue = "0") val renamedAt: Long = 0,
) {
    companion object {
        /** The id of the one row the table ever holds. */
        const val ONLY_ID: Int = 0
    }
}

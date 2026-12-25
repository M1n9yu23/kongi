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
 * One row of the `given_snacks` table: a snack the user paid for. A row each rather than a total, so
 * that what two devices spent can be put together without counting anything twice.
 *
 * @property id a random UUID, unlike that of any row made on another device.
 * @property snack the constant's name.
 * @property leavesSpent the bamboo leaves paid for it, kept as in [OwnedItemEntity.leavesSpent].
 */
@Entity(tableName = "given_snacks")
internal data class GivenSnackEntity(
    @PrimaryKey val id: String,
    val snack: String,
    @ColumnInfo(name = "leaves_spent") val leavesSpent: Int,
)

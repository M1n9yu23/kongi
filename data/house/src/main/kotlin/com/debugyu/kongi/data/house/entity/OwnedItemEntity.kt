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

/**
 * One row of the `owned_items` table: a thing the user brought home. What every house starts with
 * has no row, so a later version can add to it without touching anyone's data.
 *
 * @property kind which of the [com.debugyu.kongi.domain.house.model.HouseItem] types [item]
 *   belongs to, since a yard's ground and fence could share a name.
 * @property item the constant's name.
 * @property leavesSpent the bamboo leaves paid for it, or 0 once it came as a gift. Kept rather than
 *   looked up, so a price changed in a later version does not change how many leaves a user has left.
 */
@Entity(tableName = "owned_items", primaryKeys = ["kind", "item"])
internal data class OwnedItemEntity(
    val kind: String,
    val item: String,
    @ColumnInfo(name = "leaves_spent") val leavesSpent: Int,
)

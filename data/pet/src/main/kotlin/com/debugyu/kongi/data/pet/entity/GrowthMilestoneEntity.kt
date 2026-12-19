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
 * One row of the `growth_milestones` table: the date Kongi first reached a stage.
 *
 * [stage] holds the `KongiStage` constant's name, not its ordinal, so adding a stage never
 * changes what a stored row means. It is the primary key: a stage is reached once.
 */
@Entity(tableName = "growth_milestones")
internal data class GrowthMilestoneEntity(
    @PrimaryKey val stage: String,
    @ColumnInfo(name = "reached_on") val reachedOn: LocalDate,
)

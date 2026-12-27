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

package com.debugyu.kongi.data.pet

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.debugyu.kongi.data.pet.dao.PetDao
import com.debugyu.kongi.data.pet.entity.GrowthMilestoneEntity
import com.debugyu.kongi.data.pet.entity.PetEntity
import com.debugyu.kongi.data.pet.entity.PetSyncStateEntity

/**
 * The pet domain's own database, stored as `pet.db`.
 *
 * Its schema is exported to `data/pet/schemas/` and committed for the auto-migrations. Version 2
 * added when Kongi was renamed to the `pet` table.
 */
@Database(
    entities = [PetEntity::class, GrowthMilestoneEntity::class, PetSyncStateEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@TypeConverters(PetTypeConverters::class)
internal abstract class PetDatabase : RoomDatabase() {

    abstract fun petDao(): PetDao

    companion object {
        /** The file name, also listed in the app's backup rules. */
        const val NAME: String = "pet.db"
    }
}

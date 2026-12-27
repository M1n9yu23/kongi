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

package com.debugyu.kongi.data.house

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.debugyu.kongi.data.house.dao.HouseDao
import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.CabinEntity
import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.entity.HouseSyncStateEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.entity.YardEntity

/**
 * The house domain's own database, stored as `house.db`.
 *
 * Its schema is exported to `data/house/schemas/` and committed for the auto-migrations. Version 2
 * added the time of day and the daily change to the `ambience` table, version 3 the colours of the
 * furniture to `cabin`, version 4 its wallpaper and floor, and the `given_snacks` table, and
 * version 5 when each arrangement was changed, and the `sync_state` table.
 */
@Database(
    entities = [
        OwnedItemEntity::class,
        CabinEntity::class,
        YardEntity::class,
        AmbienceEntity::class,
        GivenSnackEntity::class,
        HouseSyncStateEntity::class,
    ],
    version = 5,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
    ],
)
internal abstract class HouseDatabase : RoomDatabase() {

    abstract fun houseDao(): HouseDao

    companion object {
        /** The file name, also listed in the app's backup rules. */
        const val NAME: String = "house.db"
    }
}

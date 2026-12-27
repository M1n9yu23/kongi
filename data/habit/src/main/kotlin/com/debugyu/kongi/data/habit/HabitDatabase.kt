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

package com.debugyu.kongi.data.habit

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.debugyu.kongi.data.habit.dao.HabitDao
import com.debugyu.kongi.data.habit.dao.HabitSyncDao
import com.debugyu.kongi.data.habit.entity.CheckInEntity
import com.debugyu.kongi.data.habit.entity.HabitEntity
import com.debugyu.kongi.data.habit.entity.LeafEntity
import com.debugyu.kongi.data.habit.entity.SyncStateEntity

/**
 * The habit domain's own database, stored as `habit.db`.
 *
 * Its schema is exported to `data/habit/schemas/` and committed, so a later version can declare
 * an auto-migration from this one. Version 2 added the cloud backup's columns ([MIGRATION_1_2]),
 * version 3 the time each habit was made ([MIGRATION_2_3]), version 4 the leaves the habits
 * earned ([MIGRATION_3_4]), version 5 the user's own order of the habits ([MIGRATION_4_5]), version
 * 6 the habits done some times a week ([MIGRATION_5_6]), version 7 which leaves the backup has
 * ([MIGRATION_6_7]).
 */
@Database(
    entities = [
        HabitEntity::class,
        CheckInEntity::class,
        LeafEntity::class,
        SyncStateEntity::class,
    ],
    version = 7,
)
@TypeConverters(HabitTypeConverters::class)
internal abstract class HabitDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    abstract fun habitSyncDao(): HabitSyncDao

    companion object {
        /** The file name, also listed in the app's backup rules. */
        const val NAME: String = "habit.db"
    }
}

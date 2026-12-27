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

package com.debugyu.kongi.data.habit.di

import android.content.Context
import androidx.room.Room
import com.debugyu.kongi.data.habit.HabitDatabase
import com.debugyu.kongi.data.habit.MIGRATION_1_2
import com.debugyu.kongi.data.habit.MIGRATION_2_3
import com.debugyu.kongi.data.habit.MIGRATION_3_4
import com.debugyu.kongi.data.habit.MIGRATION_4_5
import com.debugyu.kongi.data.habit.MIGRATION_5_6
import com.debugyu.kongi.data.habit.MIGRATION_6_7
import com.debugyu.kongi.data.habit.dao.HabitDao
import com.debugyu.kongi.data.habit.dao.HabitSyncDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Builds `habit.db`. The database is opened on its first query, not when the graph is built, so
 * an app start that shows no habit pays nothing for it.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object HabitStorageModule {

    @Provides
    @Singleton
    fun habitDatabase(@ApplicationContext context: Context): HabitDatabase =
        Room.databaseBuilder(context, HabitDatabase::class.java, HabitDatabase.NAME)
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
            )
            .build()

    @Provides
    fun habitDao(database: HabitDatabase): HabitDao = database.habitDao()

    @Provides
    fun habitSyncDao(database: HabitDatabase): HabitSyncDao = database.habitSyncDao()
}

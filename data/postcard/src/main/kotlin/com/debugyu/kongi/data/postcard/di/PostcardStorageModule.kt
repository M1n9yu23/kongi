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

package com.debugyu.kongi.data.postcard.di

import android.content.Context
import androidx.room.Room
import com.debugyu.kongi.data.postcard.PostcardDatabase
import com.debugyu.kongi.data.postcard.dao.PostcardDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Builds `postcard.db`. The database is opened on its first query, not when the graph is built. */
@Module
@InstallIn(SingletonComponent::class)
internal object PostcardStorageModule {

    @Provides
    @Singleton
    fun postcardDatabase(@ApplicationContext context: Context): PostcardDatabase =
        Room.databaseBuilder(context, PostcardDatabase::class.java, PostcardDatabase.NAME).build()

    @Provides
    fun postcardDao(database: PostcardDatabase): PostcardDao = database.postcardDao()
}

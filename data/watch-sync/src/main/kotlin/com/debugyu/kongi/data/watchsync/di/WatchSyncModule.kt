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

package com.debugyu.kongi.data.watchsync.di

import com.debugyu.kongi.core.datalayer.DataItemListener
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.data.watchsync.WatchSync
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

/** One [WatchSync] starts with the app and hears from the watch through the listener service. */
@Module
@InstallIn(SingletonComponent::class)
internal interface WatchSyncModule {

    @Binds
    @IntoSet
    fun watchSyncInitializer(impl: WatchSync): AppInitializer

    @Binds
    @IntoSet
    fun watchSyncListener(impl: WatchSync): DataItemListener
}

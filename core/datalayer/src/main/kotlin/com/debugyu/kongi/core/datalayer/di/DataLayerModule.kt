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

package com.debugyu.kongi.core.datalayer.di

import android.content.Context
import com.debugyu.kongi.core.datalayer.DataItemListener
import com.debugyu.kongi.core.datalayer.DataLayerItems
import com.debugyu.kongi.core.datalayer.HorologistWatchConnection
import com.debugyu.kongi.core.datalayer.WatchConnection
import com.debugyu.kongi.core.datalayer.WearableDataLayerItems
import com.debugyu.kongi.core.domain.ApplicationScope
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.data.WearDataLayerRegistry
import com.google.android.horologist.datalayer.phone.PhoneDataLayerAppHelper
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataLayerModule {

    @Binds
    fun dataLayerItems(impl: WearableDataLayerItems): DataLayerItems

    /** Only the phone asks for it; the watch's graph leaves it unused. */
    @Binds
    fun watchConnection(impl: HorologistWatchConnection): WatchConnection

    /** An app with nothing to follow yet still gets an empty set. */
    @Multibinds
    fun dataItemListeners(): Set<DataItemListener>

    companion object {

        /** One set of Data Layer clients for the process, shared with Horologist's helpers. */
        @OptIn(ExperimentalHorologistApi::class)
        @Provides
        @Singleton
        fun wearDataLayerRegistry(
            @ApplicationContext context: Context,
            @ApplicationScope scope: CoroutineScope,
        ): WearDataLayerRegistry = WearDataLayerRegistry.fromContext(context, scope)

        @OptIn(ExperimentalHorologistApi::class)
        @Provides
        fun phoneDataLayerAppHelper(
            @ApplicationContext context: Context,
            registry: WearDataLayerRegistry,
        ): PhoneDataLayerAppHelper = PhoneDataLayerAppHelper(context, registry)
    }
}

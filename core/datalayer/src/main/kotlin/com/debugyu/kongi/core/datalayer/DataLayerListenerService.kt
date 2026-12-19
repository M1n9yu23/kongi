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

package com.debugyu.kongi.core.datalayer

import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.WearableListenerService
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import timber.log.Timber

/** Reaches the contributed listeners from the service the system creates. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface DataLayerEntryPoint {
    fun listeners(): Set<@JvmSuppressWildcards DataItemListener>
}

/**
 * Hands data item changes to the [DataItemListener]s that follow their paths.
 *
 * Google Play services starts the app for it when a paired device changes an item, so a check-in
 * made on the watch reaches the phone's storage even while the phone app is closed.
 */
internal class DataLayerListenerService : WearableListenerService() {

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        // The buffer is released when this returns; only the paths are needed past this line.
        val changedPaths = dataEvents.mapNotNull { it.dataItem.uri.path }.toSet()
        val listeners = EntryPointAccessors.fromApplication<DataLayerEntryPoint>(applicationContext)
            .listeners()
            .filter { it.path in changedPaths }
        if (listeners.isEmpty()) return

        // Play services calls this on a background thread of the service and may stop the service
        // as soon as it returns, so the work runs to completion here.
        runBlocking {
            listeners.forEach { listener ->
                try {
                    listener.onPeerItemsChanged()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Timber.e(e, "데이터 항목 변경을 처리하지 못했어요")
                }
            }
        }
    }
}

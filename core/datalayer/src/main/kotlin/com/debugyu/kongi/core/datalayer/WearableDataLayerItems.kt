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

import android.net.Uri
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.asEmptyOutcome
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.data.WearDataLayerRegistry
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * [DataLayerItems] on the Data Layer clients that [WearDataLayerRegistry] holds for the whole
 * process.
 *
 * Every Play services failure becomes a [DataLayerError] here, so no `ApiException` reaches the
 * callers.
 */
@OptIn(ExperimentalHorologistApi::class)
internal class WearableDataLayerItems @Inject constructor(
    private val registry: WearDataLayerRegistry,
) : DataLayerItems {

    override suspend fun put(path: String, data: ByteArray): EmptyOutcome<DataLayerError> =
        dataLayerCall {
            val request = PutDataRequest.create(path).setData(data).setUrgent()
            registry.dataClient.putDataItem(request).await()
        }.asEmptyOutcome()

    override suspend fun getOwn(path: String): Outcome<ByteArray?, DataLayerError> = dataLayerCall {
        val localNode = registry.nodeClient.localNode.await()
        val uri = WearDataLayerRegistry.buildUri(localNode.id, path)
        registry.dataClient.getDataItem(uri).await()?.data
    }

    override suspend fun getPeers(path: String): Outcome<List<ByteArray>, DataLayerError> =
        dataLayerCall {
            val localNodeId = registry.nodeClient.localNode.await().id
            // Without a host the URI matches the item at this path on every node.
            val uri = Uri.Builder().scheme(PutDataRequest.WEAR_URI_SCHEME).path(path).build()
            val buffer = registry.dataClient.getDataItems(uri).await()
            try {
                buffer
                    .filter { it.uri.host != localNodeId }
                    .mapNotNull { it.data }
            } finally {
                buffer.release()
            }
        }
}

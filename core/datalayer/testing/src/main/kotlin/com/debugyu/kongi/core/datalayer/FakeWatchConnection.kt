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

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/** A [WatchConnection] in memory: [watches] is what every collector sees. */
class FakeWatchConnection(
    initialWatches: Outcome<List<ConnectedWatch>, DataLayerError> = Outcome.Success(emptyList()),
) : WatchConnection {

    /** The watches in touch, or why they could not be read. */
    val watches = MutableStateFlow(initialWatches)

    /** How many times [observeWatches] was collected. */
    var collections = 0
        private set

    /** Every watch id [installApp] was asked about, oldest first. */
    val installRequests = mutableListOf<String>()

    /** [installApp] fails with this error while it is set. */
    var installFailure: DataLayerError? = null

    override fun observeWatches(): Flow<Outcome<List<ConnectedWatch>, DataLayerError>> = flow {
        collections++
        emitAll(watches)
    }

    override suspend fun installApp(watchId: String): EmptyOutcome<DataLayerError> {
        installRequests += watchId
        return installFailure?.let { Outcome.Failure(it) } ?: Outcome.Success(Unit)
    }
}

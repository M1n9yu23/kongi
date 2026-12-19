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

/** The Data Layer as one device sees it: its own items and the items of its paired devices. */
class FakeDataLayerItems : DataLayerItems {

    /** This device's items by path. */
    val own = mutableMapOf<String, ByteArray>()

    /** Every item [put] wrote, oldest first, as path and bytes. */
    val writes = mutableListOf<Pair<String, ByteArray>>()

    /** The paired devices' items by path, one entry per device. */
    val peers = mutableMapOf<String, List<ByteArray>>()

    /** Every call fails with this error while it is set. */
    var failure: DataLayerError? = null

    /** Only [getOwn] fails with this error while it is set. */
    var ownReadFailure: DataLayerError? = null

    override suspend fun put(path: String, data: ByteArray): EmptyOutcome<DataLayerError> =
        failure?.let { Outcome.Failure(it) } ?: run {
            own[path] = data
            writes += path to data
            Outcome.Success(Unit)
        }

    override suspend fun getOwn(path: String): Outcome<ByteArray?, DataLayerError> =
        (failure ?: ownReadFailure)?.let { Outcome.Failure(it) } ?: Outcome.Success(own[path])

    override suspend fun getPeers(path: String): Outcome<List<ByteArray>, DataLayerError> =
        failure?.let { Outcome.Failure(it) } ?: Outcome.Success(peers[path].orEmpty())
}

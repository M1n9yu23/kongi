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

/**
 * Data items this device shares with its paired devices through the Wearable Data Layer.
 *
 * Each device keeps its own item at a path, such as `/kongi/today`, and Google Play services
 * copies it to every paired device running this app. A copy that cannot be delivered right away,
 * because the devices are apart, is delivered when they reconnect, and it survives either app
 * being stopped. A path holds one item per device, so the same path on two devices names two
 * items.
 *
 * Payloads are bytes; the format belongs to whoever writes them.
 */
interface DataLayerItems {

    /**
     * Replaces this device's item at [path] with [data] and asks for it to be delivered at once.
     * An item whose bytes did not change is not delivered again.
     */
    suspend fun put(path: String, data: ByteArray): EmptyOutcome<DataLayerError>

    /** Returns this device's item at [path], or null when it has none. */
    suspend fun getOwn(path: String): Outcome<ByteArray?, DataLayerError>

    /**
     * Returns the items the paired devices keep at [path], one per device that has one, in no
     * particular order. This device's own item is left out.
     */
    suspend fun getPeers(path: String): Outcome<List<ByteArray>, DataLayerError>
}

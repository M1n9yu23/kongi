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

/**
 * The phone's view of its watches: which are in touch, and whether this app is on them.
 *
 * A watch knows to have the app when the watch app declares itself through the Data Layer, which
 * the watch app does in its `wear.xml`.
 */
interface WatchConnection {

    /**
     * Emits the watches in touch with this phone when collected, and again whenever a watch with
     * this app comes into touch, leaves, or gets the app. A watch without the app coming or going
     * goes unnoticed until the flow is collected again, so a screen collects it anew each time it
     * comes to the front.
     *
     * Emits [DataLayerError.UNAVAILABLE] when the phone has no Wearable API, which is the case on
     * a phone that never had a watch, and [DataLayerError.FAILED] when the watches could not be
     * read. The flow goes on after a failure.
     */
    fun observeWatches(): Flow<Outcome<List<ConnectedWatch>, DataLayerError>>

    /**
     * Opens this app's Play Store page on the watch with [watchId], where the user can install it.
     * Succeeds once the page is asked to open; installing is up to the user.
     */
    suspend fun installApp(watchId: String): EmptyOutcome<DataLayerError>
}

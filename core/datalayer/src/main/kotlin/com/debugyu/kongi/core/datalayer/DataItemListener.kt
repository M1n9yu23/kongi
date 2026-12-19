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

/**
 * Work to do when a paired device changes its data item at [path].
 *
 * Contributed to a set: [DataLayerListenerService] calls every listener whose [path] was among
 * the changes, even when the app was not running. The service waits for [onPeerItemsChanged] to
 * return before letting the system stop it, so the work should finish in a few seconds.
 *
 * The call only says that something changed. The listener reads the items it needs through
 * [DataLayerItems], which also covers changes it missed while the app was killed.
 */
interface DataItemListener {

    /** The path this listener follows, such as `/kongi/check-requests`. */
    val path: String

    /**
     * Called after an item at [path] was changed or deleted. A change this device made itself may
     * call it too, so the listener must cope with finding nothing new.
     */
    suspend fun onPeerItemsChanged()
}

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

package com.debugyu.kongi.feature.settings.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.datalayer.ConnectedWatch

/** What the settings say about the user's watch. */
@Immutable
internal sealed interface WatchStatus {

    /** The watches have not been read yet. */
    data object Checking : WatchStatus

    /** No watch is in touch with the phone, or the phone cannot have one. */
    data object NoWatch : WatchStatus

    /** The watches could not be read; the screen reads them again when it comes back. */
    data object CheckFailed : WatchStatus

    /** One or more watches are in touch, each with or without the app. */
    data class Connected(val watches: List<ConnectedWatch>) : WatchStatus
}

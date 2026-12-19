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

package com.debugyu.kongi.core.remoteconfig

import kotlinx.coroutines.flow.Flow

/** The current state of each [FeatureFlag]. */
interface FeatureFlags {

    /**
     * Emits whether [flag] is on, and again each time it changes.
     *
     * The first value waits until the values fetched in an earlier start have been read from the
     * device, which takes a moment after the process starts, so a feature turned off remotely
     * never runs for that moment. A value fetched while the app runs takes effect at once.
     */
    fun observe(flag: FeatureFlag): Flow<Boolean>
}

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

/** Where the values of the flags come from. */
internal interface RemoteValues {

    /** Reads the values fetched and activated in an earlier start. */
    suspend fun load()

    /**
     * Fetches the latest values and makes them the active ones.
     *
     * @return whether newly fetched values became active. They can equal the ones they replace:
     *   Firebase activates any fetch newer than the active values.
     */
    suspend fun fetchAndActivate(): Boolean

    /** The active value of [flag], or its default when there is none. */
    fun valueOf(flag: FeatureFlag): Boolean
}

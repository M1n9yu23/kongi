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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * [FeatureFlags] whose values a test sets, for tests. Every flag starts at its
 * [FeatureFlag.defaultValue], as on a device that has never fetched a value.
 */
class FakeFeatureFlags : FeatureFlags {

    private val values = MutableStateFlow(FeatureFlag.entries.associateWith { it.defaultValue })

    /** Turns [flag] on or off; observers see the change at once. */
    fun set(flag: FeatureFlag, enabled: Boolean) {
        values.update { it + (flag to enabled) }
    }

    override fun observe(flag: FeatureFlag): Flow<Boolean> =
        values.map { it.getValue(flag) }.distinctUntilChanged()
}

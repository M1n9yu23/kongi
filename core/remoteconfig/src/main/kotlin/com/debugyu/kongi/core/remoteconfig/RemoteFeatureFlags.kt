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

import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Flags read from [values]. Once per process it reads the values activated in an earlier start,
 * then fetches the latest ones. Whatever fails along the way, the flags keep the last values that
 * were read, or their defaults.
 */
@Singleton
internal class RemoteFeatureFlags @Inject constructor(
    private val values: RemoteValues,
    @param:ApplicationScope private val scope: CoroutineScope,
) : FeatureFlags,
    AppInitializer {

    /** Counts the activations of fetched values; null until the stored ones have been read. */
    private val revision = MutableStateFlow<Int?>(null)

    override fun initialize() {
        scope.launch { refresh() }
    }

    override fun observe(flag: FeatureFlag): Flow<Boolean> = revision
        .filterNotNull()
        .map { values.valueOf(flag) }
        .distinctUntilChanged()

    private suspend fun refresh() {
        try {
            values.load()
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            logFailure("저장된 원격 설정을 읽지 못했어요", e)
        }
        revision.value = 0
        try {
            val activated = values.fetchAndActivate()
            if (activated) revision.update { (it ?: 0) + 1 }
            Timber.i("원격 설정을 가져왔어요 (새로 적용=%s)", activated)
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            logFailure("원격 설정을 가져오지 못했어요", e)
        }
    }

    // Offline is an ordinary reason to fail, so only the class is logged, and not as an error.
    private fun logFailure(message: String, e: Exception) {
        Timber.w("%s (%s)", message, e.javaClass.simpleName)
    }
}

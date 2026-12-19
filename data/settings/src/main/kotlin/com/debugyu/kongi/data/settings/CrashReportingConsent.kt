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

package com.debugyu.kongi.data.settings

import com.debugyu.kongi.core.crashreporting.CrashReporter
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Has crash reports follow the settings' crash report switch for as long as the process lives,
 * from its stored value at start: on, reports are sent; off, they stop and the unsent ones are
 * deleted. Until the stored value is read, the reporter keeps the choice it was last given.
 */
internal class CrashReportingConsent @Inject constructor(
    private val settings: SettingsRepository,
    private val reporter: CrashReporter,
    @param:ApplicationScope private val scope: CoroutineScope,
) : AppInitializer {

    override fun initialize() {
        scope.launch { follow() }
    }

    private suspend fun follow() {
        settings.observeSettings()
            .map { it.crashReportingEnabled }
            .distinctUntilChanged()
            // The switch then stays as last applied; the next start reads it again.
            .catch { e -> logReadFailure(e) }
            .collect { enabled -> applyChoice(enabled) }
    }

    // Logging from methods rather than the lambdas above keeps this class's name as the log tag.
    private fun applyChoice(enabled: Boolean) {
        reporter.setCollectionEnabled(enabled)
        Timber.i("크래시 리포트 보내기: %s", if (enabled) "켬" else "끔")
    }

    private fun logReadFailure(e: Throwable) {
        Timber.e(e, "크래시 리포트 설정을 읽지 못했어요")
    }
}

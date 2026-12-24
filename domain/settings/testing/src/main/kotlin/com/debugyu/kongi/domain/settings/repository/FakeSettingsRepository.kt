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

package com.debugyu.kongi.domain.settings.repository

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * An in-memory [SettingsRepository] that follows the real contract, for tests.
 *
 * [settings] can be read and replaced directly to arrange a scene. Set [writeFailure] to make
 * every write fail with that error without changing anything.
 */
class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {

    /** The stored settings. */
    val settings = MutableStateFlow(initial)

    /** When not null, every write fails with this error and stores nothing. */
    var writeFailure: DataError.Local? = null

    override fun observeSettings(): Flow<AppSettings> = settings

    override suspend fun setThemeMode(mode: ThemeMode): EmptyOutcome<DataError.Local> =
        write { it.copy(themeMode = mode) }

    override suspend fun setHapticsEnabled(enabled: Boolean): EmptyOutcome<DataError.Local> =
        write { it.copy(hapticsEnabled = enabled) }

    override suspend fun setRemindersEnabled(enabled: Boolean): EmptyOutcome<DataError.Local> =
        write { it.copy(remindersEnabled = enabled) }

    override suspend fun setExactReminders(enabled: Boolean): EmptyOutcome<DataError.Local> =
        write { it.copy(exactReminders = enabled) }

    override suspend fun setCrashReportingEnabled(
        enabled: Boolean,
    ): EmptyOutcome<DataError.Local> = write { it.copy(crashReportingEnabled = enabled) }

    private inline fun write(
        crossinline change: (AppSettings) -> AppSettings,
    ): EmptyOutcome<DataError.Local> = writeFailure?.let { Outcome.Failure(it) } ?: run {
        settings.update { change(it) }
        Outcome.Success(Unit)
    }
}

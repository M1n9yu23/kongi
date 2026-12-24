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

package com.debugyu.kongi.data.settings.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.settings.SettingsKeys
import com.debugyu.kongi.data.settings.toAppSettings
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.io.IOException

/**
 * Keeps [AppSettings] in the module's preferences DataStore, one key per setting.
 *
 * This class is the only holder of that DataStore in the graph, and it needs no scope of its own:
 * the DataStore instance is process-wide, so every holder reads and writes the same values.
 */
internal class DataStoreSettingsRepository(private val dataStore: DataStore<Preferences>) :
    SettingsRepository {

    // A file that cannot be read ends the flow with the defaults rather than an exception, which
    // would otherwise reach the screen collecting it. A damaged file is replaced before this point.
    override fun observeSettings(): Flow<AppSettings> = dataStore.data
        .catch { e ->
            if (e !is IOException) throw e
            Timber.e(e, "설정을 읽지 못해서 기본값을 썼어요")
            emit(emptyPreferences())
        }
        .map { it.toAppSettings() }

    override suspend fun setThemeMode(mode: ThemeMode): EmptyOutcome<DataError.Local> =
        edit { it[SettingsKeys.THEME_MODE] = mode.name }

    override suspend fun setHapticsEnabled(enabled: Boolean): EmptyOutcome<DataError.Local> =
        edit { it[SettingsKeys.HAPTICS_ENABLED] = enabled }

    override suspend fun setRemindersEnabled(enabled: Boolean): EmptyOutcome<DataError.Local> =
        edit { it[SettingsKeys.REMINDERS_ENABLED] = enabled }

    override suspend fun setExactReminders(enabled: Boolean): EmptyOutcome<DataError.Local> =
        edit { it[SettingsKeys.EXACT_REMINDERS] = enabled }

    override suspend fun setCrashReportingEnabled(
        enabled: Boolean,
    ): EmptyOutcome<DataError.Local> = edit { it[SettingsKeys.CRASH_REPORTING_ENABLED] = enabled }

    // DataStore reports a failed write as an IOException and has already left the file as it
    // was. Cancellation is not an IOException, so it passes through untouched.
    private suspend fun edit(change: (MutablePreferences) -> Unit): EmptyOutcome<DataError.Local> =
        try {
            dataStore.edit { change(it) }
            Outcome.Success(Unit)
        } catch (e: IOException) {
            Timber.e(e, "설정을 저장하지 못했어요")
            Outcome.Failure(DataError.Local.UNKNOWN)
        }
}

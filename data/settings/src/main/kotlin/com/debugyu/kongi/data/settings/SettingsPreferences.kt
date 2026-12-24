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

import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import timber.log.Timber

/**
 * The DataStore file this module owns. The backup rules name the file it becomes,
 * `datastore/settings_prefs.preferences_pb`, so renaming it drops the user's settings from backups.
 */
internal const val SETTINGS_PREFERENCES_NAME = "settings_prefs"

/**
 * The keys in [SETTINGS_PREFERENCES_NAME]. They are the stored format: renaming one loses the value
 * every installed copy has saved under the old name.
 */
internal object SettingsKeys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
    val EXACT_REMINDERS = booleanPreferencesKey("exact_reminders")
    val CRASH_REPORTING_ENABLED = booleanPreferencesKey("crash_reporting_enabled")
}

/**
 * Replaces a settings file that cannot be parsed with an empty one, so every setting falls back
 * to its default instead of failing on every read until the app's data is cleared.
 */
internal val settingsCorruptionHandler = ReplaceFileCorruptionHandler {
    Timber.w("설정 파일이 손상되어 기본값으로 되돌렸어요")
    emptyPreferences()
}

/**
 * Reads the stored values, using the [AppSettings] default for each one that is missing. A theme
 * this version does not know, such as one written by a newer version before a downgrade, reads as
 * [ThemeMode.SYSTEM].
 */
internal fun Preferences.toAppSettings(): AppSettings {
    val defaults = AppSettings()
    return AppSettings(
        themeMode = this[SettingsKeys.THEME_MODE]
            ?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
            ?: defaults.themeMode,
        hapticsEnabled = this[SettingsKeys.HAPTICS_ENABLED] ?: defaults.hapticsEnabled,
        remindersEnabled = this[SettingsKeys.REMINDERS_ENABLED] ?: defaults.remindersEnabled,
        exactReminders = this[SettingsKeys.EXACT_REMINDERS] ?: defaults.exactReminders,
        crashReportingEnabled = this[SettingsKeys.CRASH_REPORTING_ENABLED]
            ?: defaults.crashReportingEnabled,
    )
}

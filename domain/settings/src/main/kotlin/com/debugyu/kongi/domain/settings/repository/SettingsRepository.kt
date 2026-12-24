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
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Owns the device settings in [AppSettings].
 *
 * Each setter changes one value and leaves the others alone, so two screens writing different
 * settings at the same time cannot undo each other. Every write lands in storage before the call
 * returns, and [observeSettings] re-emits after it.
 */
interface SettingsRepository {

    /**
     * Emits the current settings, then again whenever one changes. Settings that cannot be read
     * emit as their defaults instead of failing, so a damaged file never keeps the app from
     * starting.
     */
    fun observeSettings(): Flow<AppSettings>

    suspend fun setThemeMode(mode: ThemeMode): EmptyOutcome<DataError.Local>

    suspend fun setHapticsEnabled(enabled: Boolean): EmptyOutcome<DataError.Local>

    suspend fun setRemindersEnabled(enabled: Boolean): EmptyOutcome<DataError.Local>

    suspend fun setExactReminders(enabled: Boolean): EmptyOutcome<DataError.Local>

    suspend fun setCrashReportingEnabled(enabled: Boolean): EmptyOutcome<DataError.Local>
}

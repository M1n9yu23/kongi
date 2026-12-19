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

package com.debugyu.kongi.data.settings.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.debugyu.kongi.data.settings.SETTINGS_PREFERENCES_NAME
import com.debugyu.kongi.data.settings.repository.DataStoreSettingsRepository
import com.debugyu.kongi.data.settings.settingsCorruptionHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

// One DataStore per file for the whole process, not per Hilt component: each Hilt device test
// builds a new component in the same process, and a second instance on the same file fails with
// "There are multiple DataStores active for the same file".
private val Context.settingsPreferences: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_PREFERENCES_NAME,
    corruptionHandler = settingsCorruptionHandler,
)

/**
 * Hands out the holder of `settings_prefs`. The graph never binds a bare
 * `DataStore<Preferences>`, which another module's preferences would collide with. The file is
 * read on the first collection, not when the graph is built.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object SettingsStorageModule {

    @Provides
    fun settingsRepository(@ApplicationContext context: Context): DataStoreSettingsRepository =
        DataStoreSettingsRepository(context.settingsPreferences)
}

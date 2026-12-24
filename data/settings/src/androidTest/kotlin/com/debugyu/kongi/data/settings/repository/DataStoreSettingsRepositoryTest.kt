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
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.settings.SettingsKeys
import com.debugyu.kongi.data.settings.settingsCorruptionHandler
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File

/**
 * The repository over a real preferences file on the device, held to the `SettingsRepository`
 * contract. These run on a device rather than the JVM because DataStore replaces its file by
 * renaming a scratch file over it, which the Android file system allows and a Windows host does
 * not.
 */
@RunWith(AndroidJUnit4::class)
internal class DataStoreSettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val runs = mutableListOf<Job>()

    private val file get() = File(folder.root, "settings_prefs.preferences_pb")

    @After
    fun tearDown() = runBlocking {
        runs.forEach { it.cancelAndJoin() }
    }

    @Test
    fun observeSettings_noFile_emitsDefaults() = runTest {
        val repository = DataStoreSettingsRepository(dataStore(file))

        assertThat(repository.observeSettings().first()).isEqualTo(AppSettings())
    }

    @Test
    fun setters_eachSetting_storesItAndKeepsTheOthers() = runTest {
        val repository = DataStoreSettingsRepository(dataStore(file))

        repository.observeSettings().test {
            assertThat(awaitItem()).isEqualTo(AppSettings())

            assertThat(repository.setThemeMode(ThemeMode.DARK)).isEqualTo(Outcome.Success(Unit))
            assertThat(awaitItem()).isEqualTo(AppSettings(themeMode = ThemeMode.DARK))

            assertThat(repository.setHapticsEnabled(false)).isEqualTo(Outcome.Success(Unit))
            assertThat(awaitItem())
                .isEqualTo(AppSettings(themeMode = ThemeMode.DARK, hapticsEnabled = false))

            assertThat(repository.setRemindersEnabled(false)).isEqualTo(Outcome.Success(Unit))
            awaitItem()
            assertThat(repository.setExactReminders(true)).isEqualTo(Outcome.Success(Unit))
            awaitItem()
            assertThat(repository.setCrashReportingEnabled(false))
                .isEqualTo(Outcome.Success(Unit))
            assertThat(awaitItem()).isEqualTo(
                AppSettings(
                    themeMode = ThemeMode.DARK,
                    hapticsEnabled = false,
                    remindersEnabled = false,
                    exactReminders = true,
                    crashReportingEnabled = false,
                ),
            )
        }
    }

    @Test
    fun observeSettings_newInstanceOnSameFile_readsWhatTheLastOneStored() = runTest {
        val firstRun = Job()
        DataStoreSettingsRepository(dataStore(file, firstRun)).setThemeMode(ThemeMode.LIGHT)
        firstRun.cancelAndJoin()

        val reopened = DataStoreSettingsRepository(dataStore(file))

        assertThat(reopened.observeSettings().first().themeMode).isEqualTo(ThemeMode.LIGHT)
    }

    @Test
    fun observeSettings_unknownStoredTheme_readsSystem() = runTest {
        val store = dataStore(file)
        store.edit {
            it[SettingsKeys.THEME_MODE] = "SEPIA"
            it[SettingsKeys.HAPTICS_ENABLED] = false
        }

        assertThat(DataStoreSettingsRepository(store).observeSettings().first())
            .isEqualTo(AppSettings(themeMode = ThemeMode.SYSTEM, hapticsEnabled = false))
    }

    @Test
    fun observeSettings_corruptedFile_emitsDefaultsAndAcceptsWrites() = runTest {
        file.writeBytes(CORRUPT_BYTES)
        val repository = DataStoreSettingsRepository(dataStore(file))

        assertThat(repository.observeSettings().first()).isEqualTo(AppSettings())
        assertThat(repository.setThemeMode(ThemeMode.DARK)).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.observeSettings().first().themeMode).isEqualTo(ThemeMode.DARK)
    }

    @Test
    fun setters_fileCannotBeWritten_failUnknownAndKeepDefaults() = runTest {
        // A regular file where the settings directory should be: nothing can be created inside.
        val blocker = folder.newFile("blocker")
        val repository = DataStoreSettingsRepository(
            dataStore(File(blocker, "settings_prefs.preferences_pb")),
        )

        assertThat(repository.setThemeMode(ThemeMode.DARK))
            .isEqualTo(Outcome.Failure(DataError.Local.UNKNOWN))
        assertThat(repository.observeSettings().first()).isEqualTo(AppSettings())
    }

    // Each DataStore runs in a job of its own, closed after the test, so the next test may open a
    // DataStore on a file of the same name.
    private fun dataStore(target: File, run: Job = Job()): DataStore<Preferences> {
        runs += run
        return PreferenceDataStoreFactory.create(
            corruptionHandler = settingsCorruptionHandler,
            scope = CoroutineScope(Dispatchers.IO + run),
            produceFile = { target },
        )
    }

    private companion object {
        /** Not a valid preferences protobuf: a field tag with a wire type that does not exist. */
        val CORRUPT_BYTES = byteArrayOf(-1, -1, -1, -1)
    }
}

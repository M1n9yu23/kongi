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

package com.debugyu.kongi

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import com.debugyu.kongi.domain.settings.usecase.SetThemeModeUseCase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import javax.inject.Inject

/**
 * The settings bindings through the app's real graph: the use cases over the real
 * `settings_prefs` file, which must be the one the backup rules name.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SettingsDataGraphTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var observeSettings: ObserveSettingsUseCase

    @Inject
    lateinit var setThemeMode: SetThemeModeUseCase

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun settingsBindings_realGraph_writeTheBackedUpFile() = runTest {
        val before = observeSettings().first().themeMode

        try {
            assertThat(setThemeMode(ThemeMode.DARK)).isEqualTo(Outcome.Success(Unit))
            assertThat(observeSettings().first().themeMode).isEqualTo(ThemeMode.DARK)

            val context = InstrumentationRegistry.getInstrumentation().targetContext
            assertThat(File(context.filesDir, BACKED_UP_PATH).exists()).isTrue()
        } finally {
            setThemeMode(before)
        }
    }

    private companion object {
        /** The path the backup rules include, under the `file` domain. */
        const val BACKED_UP_PATH = "datastore/settings_prefs.preferences_pb"
    }
}

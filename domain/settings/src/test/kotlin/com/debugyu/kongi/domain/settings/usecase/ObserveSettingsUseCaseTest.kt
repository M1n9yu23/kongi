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

package com.debugyu.kongi.domain.settings.usecase

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import com.debugyu.kongi.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class ObserveSettingsUseCaseTest {

    @Test
    fun invoke_noSettingsChanged_emitsDefaults() = runTest {
        val observe = ObserveSettingsUseCase(FakeSettingsRepository())

        observe().test {
            assertThat(awaitItem()).isEqualTo(AppSettings())
        }
    }

    @Test
    fun invoke_settingChanges_emitsNewSettings() = runTest {
        val repository = FakeSettingsRepository()
        val observe = ObserveSettingsUseCase(repository)

        observe().test {
            awaitItem()
            repository.setThemeMode(ThemeMode.DARK)

            assertThat(awaitItem()).isEqualTo(AppSettings(themeMode = ThemeMode.DARK))
        }
    }

    @Test
    fun invoke_storeRepeatsSameSettings_emitsOnce() = runTest {
        val dark = AppSettings(themeMode = ThemeMode.DARK)
        val repository = ReplayingSettingsRepository(dark, dark, AppSettings())

        ObserveSettingsUseCase(repository)().test {
            assertThat(awaitItem()).isEqualTo(dark)
            assertThat(awaitItem()).isEqualTo(AppSettings())
            awaitComplete()
        }
    }
}

/** Emits the given settings once each and completes, the way a store re-emitting a write would. */
private class ReplayingSettingsRepository(private vararg val emissions: AppSettings) :
    SettingsRepository by FakeSettingsRepository() {

    override fun observeSettings(): Flow<AppSettings> = flowOf(*emissions)
}

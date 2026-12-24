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

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.settings.error.SettingsError
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class SetSettingUseCasesTest {

    private val repository = FakeSettingsRepository()

    @Test
    fun setThemeMode_dark_changesOnlyTheme() = runTest {
        val result = SetThemeModeUseCase(repository)(ThemeMode.DARK)

        assertThat(result).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.settings.value).isEqualTo(AppSettings(themeMode = ThemeMode.DARK))
    }

    @Test
    fun setHapticsEnabled_false_changesOnlyHaptics() = runTest {
        SetHapticsEnabledUseCase(repository)(false)

        assertThat(repository.settings.value).isEqualTo(AppSettings(hapticsEnabled = false))
    }

    @Test
    fun setRemindersEnabled_false_changesOnlyReminders() = runTest {
        SetRemindersEnabledUseCase(repository)(false)

        assertThat(repository.settings.value).isEqualTo(AppSettings(remindersEnabled = false))
    }

    @Test
    fun setExactReminders_true_changesOnlyExactReminders() = runTest {
        SetExactRemindersUseCase(repository)(true)

        assertThat(repository.settings.value).isEqualTo(AppSettings(exactReminders = true))
    }

    @Test
    fun setCrashReportingEnabled_false_changesOnlyCrashReporting() = runTest {
        SetCrashReportingEnabledUseCase(repository)(false)

        assertThat(repository.settings.value)
            .isEqualTo(AppSettings(crashReportingEnabled = false))
    }

    @ParameterizedTest
    @EnumSource(DataError.Local::class)
    fun setters_storageFailure_failStorageAndKeepPreviousValues(failure: DataError.Local) =
        runTest {
            repository.writeFailure = failure
            val storageFailure = Outcome.Failure(SettingsError.STORAGE)

            assertThat(SetThemeModeUseCase(repository)(ThemeMode.LIGHT)).isEqualTo(storageFailure)
            assertThat(SetHapticsEnabledUseCase(repository)(false)).isEqualTo(storageFailure)
            assertThat(SetRemindersEnabledUseCase(repository)(false)).isEqualTo(storageFailure)
            assertThat(SetExactRemindersUseCase(repository)(true)).isEqualTo(storageFailure)
            assertThat(SetCrashReportingEnabledUseCase(repository)(false))
                .isEqualTo(storageFailure)
            assertThat(repository.settings.value).isEqualTo(AppSettings())
        }
}

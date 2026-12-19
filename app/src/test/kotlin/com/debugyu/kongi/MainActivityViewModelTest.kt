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

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.repository.PetRepository
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.io.IOException
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
internal class MainActivityViewModelTest {

    private val settings = FakeSettingsRepository()
    private val pets = FakePetRepository(initialPet = KONGI)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(): MainActivityViewModel {
        val viewModel = newViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        return viewModel
    }

    private fun newViewModel() =
        MainActivityViewModel(ObserveSettingsUseCase(settings), ObservePetUseCase(pets))

    @Test
    fun uiState_beforeCollection_isLoading() {
        val viewModel = newViewModel()

        assertThat(viewModel.uiState.value).isEqualTo(MainActivityUiState.Loading)
    }

    @Test
    fun uiState_settingsRead_isReadyWithStoredTheme() = runTest {
        settings.settings.value = AppSettings(themeMode = ThemeMode.DARK)

        assertThat(viewModel().uiState.value)
            .isEqualTo(MainActivityUiState.Ready(ThemeMode.DARK, StartDestination.TODAY))
    }

    @Test
    fun uiState_hapticsTurnedOff_isReadyWithoutHaptics() = runTest {
        val viewModel = viewModel()

        settings.setHapticsEnabled(false)

        assertThat(viewModel.uiState.value).isEqualTo(
            MainActivityUiState.Ready(
                themeMode = ThemeMode.SYSTEM,
                startDestination = StartDestination.TODAY,
                hapticsEnabled = false,
            ),
        )
    }

    @Test
    fun uiState_themeChanged_followsIt() = runTest {
        val viewModel = viewModel()

        settings.setThemeMode(ThemeMode.LIGHT)

        assertThat(viewModel.uiState.value)
            .isEqualTo(MainActivityUiState.Ready(ThemeMode.LIGHT, StartDestination.TODAY))
    }

    @Test
    fun uiState_noKongi_startsOnOnboarding() = runTest {
        pets.pet.value = null

        assertThat(viewModel().uiState.value)
            .isEqualTo(MainActivityUiState.Ready(ThemeMode.SYSTEM, StartDestination.ONBOARDING))
    }

    @Test
    fun uiState_kongiAdoptedDuringOnboarding_keepsOnboardingStart() = runTest {
        pets.pet.value = null
        val viewModel = viewModel()

        pets.pet.value = KONGI
        settings.setThemeMode(ThemeMode.DARK)

        assertThat(viewModel.uiState.value)
            .isEqualTo(MainActivityUiState.Ready(ThemeMode.DARK, StartDestination.ONBOARDING))
    }

    @Test
    fun uiState_kongiUnreadable_startsOnToday() = runTest {
        val broken = object : PetRepository by pets {
            override fun observePet(): Flow<Pet?> = flow { throw IOException("disk") }
        }
        val viewModel =
            MainActivityViewModel(ObserveSettingsUseCase(settings), ObservePetUseCase(broken))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertThat(viewModel.uiState.value)
            .isEqualTo(MainActivityUiState.Ready(ThemeMode.SYSTEM, StartDestination.TODAY))
    }

    @ParameterizedTest
    @CsvSource(
        "SYSTEM, false, false",
        "SYSTEM, true, true",
        "LIGHT, true, false",
        "DARK, false, true",
    )
    fun useDarkTheme_ready_followsChosenMode(mode: ThemeMode, systemDark: Boolean, dark: Boolean) {
        val state = MainActivityUiState.Ready(mode, StartDestination.TODAY)

        assertThat(state.useDarkTheme(systemDark)).isEqualTo(dark)
    }

    @Test
    fun useDarkTheme_loading_followsDevice() {
        assertThat(MainActivityUiState.Loading.useDarkTheme(systemInDarkTheme = true)).isTrue()
        assertThat(MainActivityUiState.Loading.useDarkTheme(systemInDarkTheme = false)).isFalse()
    }

    private companion object {
        val KONGI = Pet(name = "콩이", adoptedOn = LocalDate.of(2026, 12, 12))
    }
}

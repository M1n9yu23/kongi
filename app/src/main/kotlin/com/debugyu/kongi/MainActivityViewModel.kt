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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

/**
 * What [MainActivity] needs before it draws anything: the theme the user chose, whether controls
 * vibrate, and the screen to start on.
 *
 * The state stays [MainActivityUiState.Loading] until both are known, which the activity uses to
 * keep the splash screen up, so the first frame is already the right screen in the right theme.
 */
@HiltViewModel
internal class MainActivityViewModel @Inject constructor(
    observeSettings: ObserveSettingsUseCase,
    observePet: ObservePetUseCase,
) : ViewModel() {

    /**
     * Decided once per activity, from whether Kongi has been adopted: adopting Kongi in the middle
     * of onboarding must not pull the user out of it. A Kongi that cannot be read starts on the
     * today screen, so a storage problem never sends someone who already has a Kongi back through
     * onboarding.
     */
    private val startDestination: StateFlow<StartDestination?> = flow {
        val pet = observePet().first()
        emit(if (pet == null) StartDestination.ONBOARDING else StartDestination.TODAY)
    }
        .catch { e ->
            Timber.e(e, "콩이를 읽지 못해서 오늘 화면으로 시작해요")
            emit(StartDestination.TODAY)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, initialValue = null)

    val uiState: StateFlow<MainActivityUiState> = combine(
        observeSettings(),
        startDestination.filterNotNull(),
    ) { settings, start ->
        MainActivityUiState.Ready(
            themeMode = settings.themeMode,
            startDestination = start,
            hapticsEnabled = settings.hapticsEnabled,
        )
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MainActivityUiState.Loading,
        )

    private companion object {
        /** Keeps the settings subscription through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

/** The first screen of a fresh start. A restored back stack ignores it. */
internal enum class StartDestination {
    /** No Kongi has been adopted yet. */
    ONBOARDING,
    TODAY,
}

internal sealed interface MainActivityUiState {

    /** The settings or Kongi have not been read yet. */
    data object Loading : MainActivityUiState

    /** Everything is known. [hapticsEnabled] is false when the user turned vibration off. */
    data class Ready(
        val themeMode: ThemeMode,
        val startDestination: StartDestination,
        val hapticsEnabled: Boolean = true,
    ) : MainActivityUiState

    /**
     * Whether to draw the dark theme, given whether the device is in dark mode. While loading, the
     * device setting decides, which is also what a user who never changed the theme gets.
     */
    fun useDarkTheme(systemInDarkTheme: Boolean): Boolean = when (this) {
        Loading -> systemInDarkTheme

        is Ready -> when (themeMode) {
            ThemeMode.SYSTEM -> systemInDarkTheme
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    }
}

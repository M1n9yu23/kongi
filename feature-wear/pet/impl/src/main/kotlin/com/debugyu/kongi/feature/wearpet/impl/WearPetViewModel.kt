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

package com.debugyu.kongi.feature.wearpet.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.usecase.ObserveWatchDayUseCase
import com.debugyu.kongi.ui.watchtoday.toWatchProgressUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

/**
 * Kongi as the phone last described it, with how far the watch's today has come. It follows the
 * same copy of today as the today list, so a tap there shows here once this screen is back.
 */
@HiltViewModel
internal class WearPetViewModel @Inject constructor(observeWatchDay: ObserveWatchDayUseCase) :
    ViewModel() {

    val state: StateFlow<WearPetState> = observeWatchDay()
        .map { it.toState() }
        .catch { e ->
            Timber.e(e, "워치 콩이 화면이 오늘 사본을 읽지 못했어요")
            emit(WearPetState(content = WearPetContent.NOT_RECEIVED))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = WearPetState(),
        )

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun WatchDay.toState(): WearPetState = when (this) {
    WatchDay.NotReceived -> WearPetState(content = WearPetContent.NOT_RECEIVED)

    is WatchDay.Outdated -> WearPetState(
        content = WearPetContent.OUTDATED,
        name = kongi?.name,
        stage = kongi?.stage ?: WearPetState().stage,
        mood = kongi?.mood ?: WearPetState().mood,
    )

    is WatchDay.Current -> {
        val kongi = today.kongi
        if (kongi == null) {
            WearPetState(content = WearPetContent.NOT_ADOPTED)
        } else {
            WearPetState(
                content = WearPetContent.READY,
                name = kongi.name,
                stage = kongi.stage,
                mood = kongi.mood,
                progress = today.habits.toWatchProgressUi(),
            )
        }
    }
}

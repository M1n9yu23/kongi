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

package com.debugyu.kongi.feature.licenses.impl

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.licenses.OpenSourceNotices
import com.debugyu.kongi.feature.licenses.impl.mapper.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

/**
 * The open source notices, read once from the list bundled with the app when the screen first
 * shows, and which notice has its license text open. The open notice is kept in the
 * [SavedStateHandle], so it stays open after the process is recreated.
 */
@HiltViewModel
internal class LicensesViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    notices: OpenSourceNotices,
) : ViewModel() {

    private val loaded = flow {
        val list = notices.load().map { it.toUi() }
        Timber.d("오픈소스 고지 %d개를 불러왔어요", list.size)
        emit(LicensesState(content = LicensesContent.READY, notices = list))
    }.catch { e ->
        Timber.e(e, "오픈소스 고지 목록을 불러오지 못했어요")
        emit(LicensesState(content = LicensesContent.LOAD_FAILED))
    }.stateIn(viewModelScope, SharingStarted.Lazily, initialValue = LicensesState())

    val state: StateFlow<LicensesState> = combine(
        loaded,
        savedStateHandle.getStateFlow<String?>(KEY_EXPANDED, null),
    ) { loaded, expandedId -> loaded.copy(expandedId = expandedId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LicensesState(),
        )

    fun onAction(action: LicensesAction) {
        when (action) {
            is LicensesAction.OnNoticeClick -> {
                val open = savedStateHandle.get<String?>(KEY_EXPANDED)
                savedStateHandle[KEY_EXPANDED] = if (open == action.id) null else action.id
            }

            LicensesAction.OnBackClick -> Unit
        }
    }

    private companion object {
        const val KEY_EXPANDED = "expanded"

        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

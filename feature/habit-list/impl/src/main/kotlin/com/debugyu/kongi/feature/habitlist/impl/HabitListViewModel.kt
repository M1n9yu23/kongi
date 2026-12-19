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

package com.debugyu.kongi.feature.habitlist.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsUseCase
import com.debugyu.kongi.feature.habitlist.impl.model.toListItemUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

/**
 * Every habit, split into the ones the user keeps now and the archived ones, kept up to date as
 * habits are made, edited, archived or deleted, here or from the watch.
 */
@HiltViewModel
internal class HabitListViewModel @Inject constructor(observeHabits: ObserveHabitsUseCase) :
    ViewModel() {

    val state: StateFlow<HabitListState> = observeHabits()
        .map { habits ->
            val (archived, kept) = habits.partition { it.archived }
            HabitListState(
                content = HabitListContent.READY,
                habits = kept.map { it.toListItemUi() },
                archived = archived.map { it.toListItemUi() },
            )
        }
        .catch { e ->
            Timber.e(e, "습관 목록을 불러오지 못했어요")
            emit(HabitListState(content = HabitListContent.LOAD_FAILED))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HabitListState(),
        )

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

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
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.usecase.MoveHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsUseCase
import com.debugyu.kongi.feature.habitlist.impl.model.HabitListItemUi
import com.debugyu.kongi.feature.habitlist.impl.model.toListItemUi
import com.debugyu.kongi.ui.habit.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject

/**
 * Every habit, split into the ones the user keeps now and the archived ones, kept up to date as
 * habits are made, edited, moved, archived or deleted, here or from the watch.
 *
 * Either group can be put in another order. A dragged habit moves on the screen at once and is
 * stored when it is let go; if that fails it goes back to where it was.
 */
@HiltViewModel
internal class HabitListViewModel @Inject constructor(
    observeHabits: ObserveHabitsUseCase,
    private val moveHabit: MoveHabitUseCase,
) : ViewModel() {

    private val arrangement = MutableStateFlow<HabitArrangement?>(null)

    private val userMessage = MutableStateFlow<UiText?>(null)

    /** Held while a move is stored. It is fair, so moves are stored in the order they were made. */
    private val writing = Mutex()

    /** The stored habits, or null when they cannot be read. */
    private val stored: Flow<List<Habit>?> = observeHabits()
        .map<List<Habit>, List<Habit>?> { it }
        .catch { e ->
            Timber.e(e, "습관 목록을 불러오지 못했어요")
            emit(null)
        }

    val state: StateFlow<HabitListState> = combine(
        stored,
        arrangement,
        userMessage,
    ) { habits, arranged, message ->
        if (habits == null) {
            HabitListState(content = HabitListContent.LOAD_FAILED, userMessage = message)
        } else {
            val kept = habits.filterNot { it.archived }.map { it.toListItemUi() }
            val archived = habits.filter { it.archived }.map { it.toListItemUi() }
            if (arranged != null && listOf(kept, archived).none { arranged.isFor(it.ids()) }) {
                // The store moved on. Forgotten, or it would come back with the order it was for.
                arrangement.compareAndSet(arranged, null)
            }
            HabitListState(
                content = HabitListContent.READY,
                habits = kept.arrangedBy(arranged),
                archived = archived.arrangedBy(arranged),
                userMessage = message,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HabitListState(),
    )

    fun onAction(action: HabitListAction) {
        when (action) {
            is HabitListAction.OnHabitDragPast ->
                arrange(action.habitId) { it.moved(action.habitId, action.otherId, action.isBelow) }

            is HabitListAction.OnHabitDrop -> storeMove(action.habitId)

            is HabitListAction.OnMoveUpClick -> step(action.habitId, by = -1)

            is HabitListAction.OnMoveDownClick -> step(action.habitId, by = 1)

            HabitListAction.OnMessageShown -> userMessage.value = null

            is HabitListAction.OnHabitClick,
            HabitListAction.OnAddHabitClick,
            HabitListAction.OnBackClick,
            -> Unit
        }
    }

    /** Applies [change] to the order the group of [habitId] is shown in. */
    private fun arrange(habitId: Long, change: (HabitArrangement) -> HabitArrangement) {
        val current = arrangement.value?.takeIf { habitId in it.shown }
            ?: groupOf(habitId)?.let { HabitArrangement(stored = it) }
            ?: return
        arrangement.value = change(current)
    }

    private fun step(habitId: Long, by: Int) {
        arrange(habitId) { current ->
            val other = current.shown.getOrNull(current.shown.indexOf(habitId) + by)
            if (other == null) current else current.moved(habitId, other, isBelow = by > 0)
        }
        storeMove(habitId)
    }

    /** Stores where [habitId] is shown now, and shows it where it was if that fails. */
    private fun storeMove(habitId: Long) {
        val moved = arrangement.value?.takeIf { habitId in it.shown } ?: return
        if (moved.shown == moved.stored) return
        val after = moved.shown.getOrNull(moved.shown.indexOf(habitId) - 1)
        viewModelScope.launch {
            writing.withLock { moveHabit(HabitId(habitId), after?.let(::HabitId)) }
                .onSuccess { Timber.d("습관 순서를 바꿨어요 (habitId=%d)", habitId) }
                .onFailure { error ->
                    Timber.w("습관 순서를 바꾸지 못했어요 (habitId=%d, 오류=%s)", habitId, error)
                    arrangement.value = null
                    userMessage.value = error.toUiText()
                }
        }
    }

    /** The ids of the habits listed together with [habitId], as shown, or null if it is gone. */
    private fun groupOf(habitId: Long): List<Long>? = with(state.value) {
        listOf(habits, archived).map { it.ids() }.find { habitId in it }
    }

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun List<HabitListItemUi>.ids(): List<Long> = map { it.id }

private fun List<HabitListItemUi>.arrangedBy(arranged: HabitArrangement?): List<HabitListItemUi> {
    if (arranged == null || !arranged.isFor(ids())) return this
    val byId = associateBy { it.id }
    return arranged.shown.map(byId::getValue)
}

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

package com.debugyu.kongi.feature.weartoday.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.usecase.CheckInFromWatchUseCase
import com.debugyu.kongi.domain.watchtoday.usecase.ObserveWatchDayUseCase
import com.debugyu.kongi.domain.watchtoday.usecase.UndoCheckInFromWatchUseCase
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import com.debugyu.kongi.ui.watchtoday.toWatchProgressUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * The watch's today list. A tap is shown at once and sent to the phone, which stores it when the
 * two are in touch; the list itself always comes from the phone.
 */
@HiltViewModel
internal class WearTodayViewModel @Inject constructor(
    observeWatchDay: ObserveWatchDayUseCase,
    private val checkInFromWatch: CheckInFromWatchUseCase,
    private val undoCheckInFromWatch: UndoCheckInFromWatchUseCase,
) : ViewModel() {

    private val feedings = MutableStateFlow(0)
    private val userMessage = MutableStateFlow<UiText?>(null)

    /** Habits with a tap still being queued; another tap on them is ignored. */
    private val writing = MutableStateFlow(emptySet<HabitId>())

    val state: StateFlow<WearTodayState> = combine(
        observeWatchDay().catch { e ->
            Timber.e(e, "워치 오늘 목록을 읽지 못했어요")
            emit(WatchDay.NotReceived)
        },
        feedings,
        userMessage,
    ) { day, feedings, message ->
        day.toState().copy(feedings = feedings, userMessage = message)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = WearTodayState(),
        )

    fun onAction(action: WearTodayAction) {
        when (action) {
            is WearTodayAction.OnHabitClick -> {
                val habit = state.value.habits.find { it.id == action.habitId } ?: return
                tap(habit, isUndo = habit.isFilled)
            }

            is WearTodayAction.OnHabitLongClick -> {
                val habit = state.value.habits.find { it.id == action.habitId } ?: return
                if (habit.count > 0) tap(habit, isUndo = true)
            }

            WearTodayAction.OnMessageShown -> userMessage.value = null

            // Handled by the Root, which navigates.
            WearTodayAction.OnKongiClick, WearTodayAction.OnLicensesClick -> Unit
        }
    }

    private fun tap(habit: WearHabitUi, isUndo: Boolean) {
        val date = state.value.listDate ?: return
        val id = HabitId(habit.id)
        if (id in writing.value) return
        writing.update { it + id }
        viewModelScope.launch {
            val outcome = if (isUndo) undoCheckInFromWatch(id, date) else checkInFromWatch(id, date)
            outcome
                .onSuccess { if (!isUndo) feedings.update { it + 1 } }
                .onFailure {
                    userMessage.value = UiText.StringResource(R.string.wear_today_send_failed)
                }
            writing.update { it - id }
        }
    }

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun WatchDay.toState(): WearTodayState = when (this) {
    WatchDay.NotReceived -> WearTodayState(content = WearTodayContent.NOT_RECEIVED)

    // Yesterday's mood came from yesterday's feedings, so Kongi waits calmly for today's list.
    is WatchDay.Outdated -> WearTodayState(
        content = WearTodayContent.OUTDATED,
        stage = kongi?.stage ?: WearTodayState().stage,
    )

    is WatchDay.Current -> {
        val kongi = today.kongi
        if (kongi == null) {
            WearTodayState(content = WearTodayContent.NOT_ADOPTED)
        } else {
            WearTodayState(
                content = WearTodayContent.READY,
                listDate = today.date,
                stage = kongi.stage,
                mood = kongi.mood,
                habits = today.habits.map { it.toUi() },
                progress = today.habits.toWatchProgressUi()?.text,
            )
        }
    }
}

private fun WatchHabit.toUi(): WearHabitUi = WearHabitUi(
    id = id.value,
    name = name,
    icon = icon,
    count = count,
    target = target,
    isFilled = isFilled,
    week = weekProgress,
)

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

package com.debugyu.kongi.feature.habitdetail.impl

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.HabitMonth
import com.debugyu.kongi.domain.habit.model.HabitStats
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitMonthUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitStatsUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitUseCase
import com.debugyu.kongi.feature.habitdetail.impl.model.toCalendarUi
import com.debugyu.kongi.feature.habitdetail.impl.model.toDetailUi
import com.debugyu.kongi.feature.habitdetail.impl.model.toUi
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import java.time.LocalDate
import java.time.YearMonth

/**
 * The habit with [habitId] and its record, kept up to date as the habit or its check-ins change,
 * here or from the watch. The record is counted up to today and moves to the next day at
 * midnight, or when the user changes the time or the time zone.
 *
 * The calendar shows the current month until the user steps back to an earlier one, from the
 * month the habit was created on. The month stepped to is kept in the [SavedStateHandle] so that
 * it survives the process being stopped; stepping forward to the current month clears it, so the
 * calendar follows today into the next month again.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = HabitDetailViewModel.Factory::class)
internal class HabitDetailViewModel @AssistedInject constructor(
    @Assisted private val habitId: Long,
    private val savedStateHandle: SavedStateHandle,
    private val clock: AppClock,
    clockTicks: ClockTicks,
    observeHabit: ObserveHabitUseCase,
    observeHabitStats: ObserveHabitStatsUseCase,
    observeHabitMonth: ObserveHabitMonthUseCase,
) : ViewModel() {

    private val today: Flow<LocalDate> = clockTicks.ticks()
        .map { clock.today() }
        .distinctUntilChanged()
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(), replay = 1)

    private val stored: Flow<Stored> = observeHabit(HabitId(habitId))
        .map { habit -> if (habit == null) Stored.Missing else Stored.Found(habit) }
        .catch { e ->
            Timber.e(e, "습관을 불러오지 못했어요 (habitId=%d)", habitId)
            emit(Stored.Failed)
        }

    private val stats: Flow<Record> = today
        .flatMapLatest { today -> observeHabitStats(HabitId(habitId), today) }
        .map<HabitStats?, Record> { Record.Counted(it) }
        .catch { e ->
            Timber.e(e, "습관 기록을 불러오지 못했어요 (habitId=%d)", habitId)
            emit(Record.Failed)
        }

    private val calendar: Flow<Calendar> = combine(
        today,
        savedStateHandle.getStateFlow<String?>(KEY_MONTH, null),
    ) { today, stepped ->
        val current = YearMonth.from(today)
        // A clock set back can leave a stepped-to month in the future; it shows the current one.
        today to (stepped?.let(YearMonth::parse)?.takeIf { it < current } ?: current)
    }
        .distinctUntilChanged()
        .flatMapLatest { (today, month) ->
            observeHabitMonth(HabitId(habitId), month, today)
                .map<HabitMonth?, Calendar> { Calendar.Shown(it, today) }
        }
        .catch { e ->
            Timber.e(e, "습관 달력을 불러오지 못했어요 (habitId=%d)", habitId)
            emit(Calendar.Failed)
        }

    val state: StateFlow<HabitDetailState> = combine(
        stored,
        stats,
        calendar,
    ) { stored, record, calendar ->
        when (stored) {
            Stored.Missing -> HabitDetailState(content = HabitDetailContent.MISSING)

            Stored.Failed -> HabitDetailState(content = HabitDetailContent.LOAD_FAILED)

            is Stored.Found -> HabitDetailState(
                content = HabitDetailContent.FOUND,
                habit = stored.habit.toDetailUi(),
                stats = (record as? Record.Counted)?.stats?.toUi(),
                calendar = (calendar as? Calendar.Shown)?.let { shown ->
                    shown.month?.toCalendarUi(stored.habit.createdOn, shown.today)
                },
                isRecordFailed = record == Record.Failed || calendar == Calendar.Failed,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HabitDetailState(),
    )

    fun onAction(action: HabitDetailAction) {
        val shown = state.value.calendar ?: return
        when (action) {
            HabitDetailAction.OnPreviousMonthClick -> if (shown.canShowPrevious) {
                savedStateHandle[KEY_MONTH] = shown.month.minusMonths(1).toString()
            }

            HabitDetailAction.OnNextMonthClick -> if (shown.canShowNext) {
                val next = shown.month.plusMonths(1)
                savedStateHandle[KEY_MONTH] =
                    next.takeIf { it < YearMonth.from(shown.today) }?.toString()
            }

            HabitDetailAction.OnEditClick, HabitDetailAction.OnBackClick -> Unit
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(habitId: Long): HabitDetailViewModel
    }

    private sealed interface Stored {
        data class Found(val habit: Habit) : Stored

        data object Missing : Stored

        data object Failed : Stored
    }

    private sealed interface Record {
        /** The stats as of today, or null for the moment the habit is gone. */
        data class Counted(val stats: HabitStats?) : Record

        data object Failed : Record
    }

    private sealed interface Calendar {
        /** A month as of [today], or null for the moment the habit is gone. */
        data class Shown(val month: HabitMonth?, val today: LocalDate) : Calendar

        data object Failed : Calendar
    }

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L

        /** The month the user stepped to, as an ISO year and month such as "2026-11". */
        const val KEY_MONTH = "month"
    }
}

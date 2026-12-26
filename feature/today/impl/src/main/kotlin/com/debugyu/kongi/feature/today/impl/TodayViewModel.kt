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

package com.debugyu.kongi.feature.today.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.HabitProgress
import com.debugyu.kongi.domain.habit.usecase.CheckInHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsOnUseCase
import com.debugyu.kongi.domain.habit.usecase.UndoCheckInUseCase
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.usecase.ObserveHouseUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveLeafBalanceUseCase
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.postcard.usecase.ObservePostcardsUseCase
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import com.debugyu.kongi.feature.today.impl.model.toKongiAct
import com.debugyu.kongi.ui.habit.toUiText
import com.debugyu.kongi.ui.house.toSceneConditions
import com.debugyu.kongi.ui.pet.KongiAct
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Today's habits and Kongi at home, kept on the current day: the list moves to the next day at
 * midnight, the light in the house follows the hour, Kongi falls asleep at its bedtime and wakes up
 * in the morning, and all of them follow the user when they change the time or the time zone.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class TodayViewModel @Inject constructor(
    private val clock: AppClock,
    clockTicks: ClockTicks,
    observeHabitsOn: ObserveHabitsOnUseCase,
    observeKongiMood: ObserveKongiMoodUseCase,
    observeKongiGrowth: ObserveKongiGrowthUseCase,
    observePet: ObservePetUseCase,
    observeHouse: ObserveHouseUseCase,
    observeLeafBalance: ObserveLeafBalanceUseCase,
    observePostcards: ObservePostcardsUseCase,
    private val checkInHabit: CheckInHabitUseCase,
    private val undoCheckIn: UndoCheckInUseCase,
) : ViewModel() {

    private val feeding = MutableStateFlow(Feeding())
    private val userMessage = MutableStateFlow<UiText?>(null)

    /** Habits with a check-in or undo still being written; another tap on them is ignored. */
    private val writing = MutableStateFlow(emptySet<HabitId>())

    /**
     * The wall clock's hour, read on every tick. A day starts at midnight, and Kongi's bedtime and
     * wake-up and every change of light fall on the hour, so the habits and the mood are asked for
     * again only when it changes, not every minute.
     */
    private val hour: Flow<LocalDateTime> = clockTicks.ticks()
        .map { clock.localNow().truncatedTo(ChronoUnit.HOURS) }
        .distinctUntilChanged()

    private val day: Flow<Day> = hour.flatMapLatest { hour ->
        combine(
            observeHabitsOn(hour.toLocalDate()).catch { e ->
                loadFailed(e)
                emit(emptyList())
            },
            observeKongiMood(hour).catch { e ->
                loadFailed(e)
                emit(KongiMood.Calm)
            },
        ) { habits, mood -> Day(hour, habits, mood) }
    }

    private val home: Flow<Home> = combine(
        observeHouse().catch { e ->
            loadFailed(e)
            emit(House.Default)
        },
        observeLeafBalance().catch { e ->
            loadFailed(e)
            emit(0)
        },
        observeKongiGrowth().map { it.stage }.catch { e ->
            loadFailed(e)
            emit(KongiStage.Newborn)
        },
        observePet().map { it?.name }.catch { e ->
            loadFailed(e)
            emit(null)
        },
        // Without them the button stays away. Nothing else on the screen depends on them.
        observePostcards().map { list -> list.count { !it.isRead } }.catch { e ->
            Timber.e(e, "새로 온 엽서가 있는지 확인하지 못했어요")
            emit(0)
        },
        ::Home,
    )

    val state: StateFlow<TodayState> = combine(
        day,
        home,
        feeding,
        userMessage,
    ) { day, home, feeding, message ->
        TodayState(
            date = day.hour.toLocalDate(),
            house = home.house,
            conditions = home.house.ambience.toSceneConditions(day.hour),
            kongiName = home.kongiName,
            stage = home.stage,
            mood = day.mood,
            feedings = feeding.count,
            act = feeding.act,
            leaves = home.leaves,
            unreadPostcards = home.unreadPostcards,
            habits = day.habits.map { it.toUi() },
            progress = progressOf(day.habits),
            isLoading = false,
            userMessage = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = TodayState(date = clock.today()),
    )

    fun onAction(action: TodayAction) {
        when (action) {
            is TodayAction.OnCheckInClick -> write(HabitId(action.habitId), checkIn = true)

            is TodayAction.OnUndoClick -> write(HabitId(action.habitId), checkIn = false)

            TodayAction.OnMessageShown -> userMessage.value = null

            TodayAction.OnAddHabitClick,
            TodayAction.OnHabitListClick,
            is TodayAction.OnDecorateClick,
            TodayAction.OnPostcardsClick,
            TodayAction.OnKongiClick,
            TodayAction.OnSettingsClick,
            -> Unit
        }
    }

    private fun write(id: HabitId, checkIn: Boolean) {
        if (id in writing.value) return
        writing.update { it + id }
        val icon = state.value.habits.find { it.id == id.value }?.icon
        viewModelScope.launch {
            val outcome = if (checkIn) checkInHabit(id) else undoCheckIn(id)
            outcome
                .onSuccess { day ->
                    Timber.d("오늘 기록을 %d/%d로 바꿨어요 (habitId=%d)", day.count, day.target, id.value)
                    if (checkIn) feeding.update { Feeding(it.count + 1, icon?.toKongiAct()) }
                }
                .onFailure { error ->
                    Timber.w("오늘 기록을 바꾸지 못했어요 (habitId=%d, 오류=%s)", id.value, error)
                    userMessage.value = error.toUiText()
                }
            writing.update { it - id }
        }
    }

    private fun loadFailed(e: Throwable) {
        Timber.e(e, "오늘 화면에 보일 기록을 불러오지 못했어요")
        userMessage.value = UiText.StringResource(R.string.today_load_failed)
    }

    /** The habits due in [hour] of the user's clock with their counts, and Kongi's mood then. */
    private data class Day(
        val hour: LocalDateTime,
        val habits: List<HabitProgress>,
        val mood: KongiMood,
    )

    /** How many leaves Kongi got since the screen opened, and what it does after the last one. */
    private data class Feeding(val count: Int = 0, val act: KongiAct? = null)

    /** Kongi and its house: everything on the screen that does not change with the hour. */
    private data class Home(
        val house: House,
        val leaves: Int,
        val stage: KongiStage,
        val kongiName: String?,
        val unreadPostcards: Int,
    )

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun HabitProgress.toUi(): TodayHabitUi = TodayHabitUi(
    id = habit.id.value,
    name = habit.name,
    icon = habit.icon,
    count = count,
    target = habit.dailyTarget,
    isFilled = isFilled,
    week = week,
)

/**
 * How far today has come with the habits it asks for, or null with no habit listed. When every
 * habit listed can wait for another day of the week, it says that instead.
 */
private fun progressOf(habits: List<HabitProgress>): TodayProgressUi? {
    if (habits.isEmpty()) return null
    val expected = habits.filter { it.isExpected }
    val total = expected.size
    if (total == 0) {
        return TodayProgressUi(UiText.StringResource(R.string.today_progress_free), fraction = 0f)
    }
    val filled = expected.count { it.isFilled }
    val text = when (filled) {
        0 -> UiText.PluralResource(R.plurals.today_progress_none, total, listOf(total))
        total -> UiText.StringResource(R.string.today_progress_all)
        else -> UiText.PluralResource(R.plurals.today_progress_some, total, listOf(filled, total))
    }
    return TodayProgressUi(text = text, fraction = filled.toFloat() / total)
}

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

package com.debugyu.kongi.feature.homewidget

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsOnUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * The today widget's state, kept on the current day the way the today screen is: the habits move
 * to the next day at midnight, and Kongi's mood is read again on the hour.
 *
 * When the records cannot be read it ends with [TodayWidgetState.Unavailable] rather than an
 * exception, which would leave the widget showing Glance's error layout.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class TodayWidgetStates @Inject constructor(
    private val clock: AppClock,
    private val clockTicks: ClockTicks,
    private val observeHabitsOn: ObserveHabitsOnUseCase,
    private val observeKongiMood: ObserveKongiMoodUseCase,
    private val observeKongiGrowth: ObserveKongiGrowthUseCase,
    private val observePet: ObservePetUseCase,
) {

    fun states(): Flow<TodayWidgetState> {
        val hour: Flow<LocalDateTime> = clockTicks.ticks()
            .map { clock.localNow().truncatedTo(ChronoUnit.HOURS) }
            .distinctUntilChanged()
        return hour
            .flatMapLatest { hour ->
                combine(
                    observeHabitsOn(hour.toLocalDate()),
                    observeKongiMood(hour),
                    observeKongiGrowth(),
                    observePet(),
                ) { habits, mood, growth, pet ->
                    if (pet == null) {
                        TodayWidgetState.NotAdopted
                    } else {
                        TodayWidgetState.Ready(
                            stage = growth.stage,
                            mood = mood,
                            date = hour.toLocalDate(),
                            habits = habits.map { it.toWidgetHabit() },
                            progress = progressOf(habits),
                        )
                    }
                }
            }
            .distinctUntilChanged()
            .catch { e ->
                logFailure(e)
                emit(TodayWidgetState.Unavailable)
            }
    }

    private fun logFailure(e: Throwable) {
        Timber.e(e, "위젯에 보일 오늘 기록을 읽지 못했어요")
    }
}

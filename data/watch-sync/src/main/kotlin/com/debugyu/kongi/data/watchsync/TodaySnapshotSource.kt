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

package com.debugyu.kongi.data.watchsync

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.data.watchsync.mapper.toKongiDto
import com.debugyu.kongi.data.watchsync.mapper.toTodayHabitDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsOnUseCase
import com.debugyu.kongi.domain.house.usecase.ObserveHouseUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveRecentCareUseCase
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Today's habits, Kongi in its room as the watch shows them and whether it may vibrate, without the
 * request ids, which [WatchSync] adds.
 *
 * It follows the phone's clock like the today screen does: the habits move to the next day at
 * midnight and Kongi's mood is read again on the hour.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class TodaySnapshotSource @Inject constructor(
    private val clock: AppClock,
    private val clockTicks: ClockTicks,
    private val observeHabitsOn: ObserveHabitsOnUseCase,
    private val observeKongiMood: ObserveKongiMoodUseCase,
    private val observeRecentCare: ObserveRecentCareUseCase,
    private val observeKongiGrowth: ObserveKongiGrowthUseCase,
    private val observePet: ObservePetUseCase,
    private val observeHouse: ObserveHouseUseCase,
    private val observeSettings: ObserveSettingsUseCase,
) {

    fun snapshots(): Flow<TodaySnapshotDto> {
        val hour: Flow<LocalDateTime> = clockTicks.ticks()
            .map { clock.localNow().truncatedTo(ChronoUnit.HOURS) }
            .distinctUntilChanged()
        return hour
            .flatMapLatest { hour ->
                val date = hour.toLocalDate()
                combine(
                    observeHabitsOn(date),
                    kongiAt(hour),
                    observeSettings().map { it.hapticsEnabled }.distinctUntilChanged(),
                ) { habits, kongi, hapticsEnabled ->
                    TodaySnapshotDto(
                        date = date.toString(),
                        kongi = kongi,
                        habits = habits.map { it.toTodayHabitDto() },
                        hapticsEnabled = hapticsEnabled,
                    )
                }
            }
            .distinctUntilChanged()
    }

    private fun kongiAt(hour: LocalDateTime): Flow<KongiDto?> = combine(
        observeKongiMood(hour),
        observeRecentCare(hour.toLocalDate()),
        observeKongiGrowth(),
        observePet(),
        observeHouse(),
    ) { mood, recentDays, growth, pet, house ->
        pet?.toKongiDto(growth, mood, recentDays, house)
    }
}

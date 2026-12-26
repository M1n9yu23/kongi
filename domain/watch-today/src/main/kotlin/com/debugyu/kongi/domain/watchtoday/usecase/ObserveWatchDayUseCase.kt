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

package com.debugyu.kongi.domain.watchtoday.usecase

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.ClockTicks
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.waitingAt
import com.debugyu.kongi.domain.watchtoday.model.withMoodAt
import com.debugyu.kongi.domain.watchtoday.repository.WatchTodayRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Emits what the watch can show for its own today, following the watch's clock across midnight and
 * Kongi's bedtime and wake-up time. Kongi's mood is worked out here, so it follows a tap at once and
 * does not depend on the phone being awake.
 *
 * The phone's list counts only on the date it was made for. When it is for another day, this
 * asks the phone for a new one, once per collection and again when the watch's date moves on or
 * Kongi falls asleep or wakes up,
 * and the list comes back on its own once the phone answers. Opening the screen again asks again,
 * so a phone that answered with another day still is not left alone.
 */
class ObserveWatchDayUseCase @Inject constructor(
    private val repository: WatchTodayRepository,
    private val clock: AppClock,
    private val clockTicks: ClockTicks,
) {

    operator fun invoke(): Flow<WatchDay> {
        // Everything that changes with the clock alone changes on the hour.
        val hour = clockTicks.ticks()
            .map { clock.localNow().truncatedTo(ChronoUnit.HOURS) }
            .distinctUntilChanged()
        return combine(repository.observeToday(), hour) { today, hour ->
            val date = hour.toLocalDate()
            val time = hour.toLocalTime()
            when {
                today == null -> WatchDay.NotReceived
                today.date == date -> WatchDay.Current(today.withMoodAt(time))
                else -> WatchDay.Outdated(kongi = today.kongi?.waitingAt(time), watchDate = date)
            }
        }
            .distinctUntilChanged()
            .onEach { day ->
                // A failure is logged where it happens; the next start or midnight asks again.
                if (day is WatchDay.Outdated) repository.requestRefresh()
            }
    }
}

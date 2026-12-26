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
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchDayTimeline
import com.debugyu.kongi.domain.watchtoday.model.waitingAt
import kotlinx.coroutines.flow.first
import java.time.LocalTime
import javax.inject.Inject

/**
 * Reads the watch's day once, for surfaces the system draws while the app may not be running,
 * such as the tile and complications.
 *
 * The day comes from [ObserveWatchDayUseCase], so an outdated list asks the phone for today here
 * too. The next day follows the same rules: once the watch's date moves on, a list for today is
 * outdated and only its Kongi is kept.
 */
class GetWatchDayTimelineUseCase @Inject constructor(
    private val observeWatchDay: ObserveWatchDayUseCase,
    private val clock: AppClock,
) {

    suspend operator fun invoke(): WatchDayTimeline {
        val now = observeWatchDay().first()
        val tomorrow = clock.today().plusDays(1)
        return WatchDayTimeline(
            now = now,
            nextDayStart = tomorrow.atStartOfDay(clock.zone()).toInstant(),
            nextDay = when (now) {
                WatchDay.NotReceived -> now

                is WatchDay.Current -> WatchDay.Outdated(
                    kongi = now.today.kongi?.waitingAt(LocalTime.MIDNIGHT),
                    watchDate = tomorrow,
                )

                is WatchDay.Outdated -> now.copy(
                    kongi = now.kongi?.waitingAt(LocalTime.MIDNIGHT),
                    watchDate = tomorrow,
                )
            },
        )
    }
}

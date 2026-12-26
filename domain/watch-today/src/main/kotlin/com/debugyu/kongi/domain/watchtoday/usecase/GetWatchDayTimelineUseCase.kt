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
import com.debugyu.kongi.domain.watchtoday.model.WatchHour
import com.debugyu.kongi.domain.watchtoday.model.dayAt
import com.debugyu.kongi.domain.watchtoday.repository.WatchTodayRepository
import kotlinx.coroutines.flow.first
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Reads the watch's day once, with what the clock alone will change until the next one begins, for
 * surfaces the system draws while the app may not be running, such as the tile and complications.
 *
 * It follows the same rules as [ObserveWatchDayUseCase], so a list that is outdated now asks the
 * phone for today here too.
 */
class GetWatchDayTimelineUseCase @Inject constructor(
    private val repository: WatchTodayRepository,
    private val clock: AppClock,
) {

    suspend operator fun invoke(): WatchDayTimeline {
        val today = repository.observeToday().first()
        val now = clock.now().atZone(clock.zone())
        val timeline = WatchDayTimeline(
            hours = now.untilNextDay().map { time ->
                val dateTime = time.toLocalDateTime()
                WatchHour(time.toInstant(), dateTime, today.dayAt(dateTime))
            },
        )
        // A failure is logged where it happens; the next request asks again.
        if (timeline.hours.first().day is WatchDay.Outdated) repository.requestRefresh()
        return timeline
    }
}

/** Returns this moment, the full hours after it on the same day, and the start of the next day. */
private fun ZonedDateTime.untilNextDay(): List<ZonedDateTime> {
    val nextDay = toLocalDate().plusDays(1).atStartOfDay(zone)
    val hours = generateSequence(truncatedTo(ChronoUnit.HOURS).plusHours(1)) { it.plusHours(1) }
        .takeWhile { it.isBefore(nextDay) }
    return listOf(this) + hours + nextDay
}

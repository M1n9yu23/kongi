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

package com.debugyu.kongi.domain.watchtoday.model

import java.time.Instant
import java.time.LocalDateTime

/**
 * What the watch shows from now until its next day begins, if nothing new comes from the phone
 * before then.
 *
 * A tile or complication hands all of it to the system, which switches from one to the next by
 * itself, so the watch app does not have to be running to put Kongi to bed or to stop showing
 * yesterday's counts at midnight.
 *
 * @property hours the present moment, every full hour left of the day, and the start of the next day.
 */
data class WatchDayTimeline(val hours: List<WatchHour>) {

    init {
        require(hours.isNotEmpty()) { "A timeline starts with the present moment" }
    }

    /**
     * Returns what [transform] makes of each hour, without the hours that change nothing. The first
     * one is what to show now, and each lasts until the next one starts.
     */
    fun <T> changes(transform: (WatchHour) -> T): List<TimedChange<T>> = buildList {
        hours.forEach { hour ->
            val value = transform(hour)
            if (isEmpty() || last().value != value) add(TimedChange(hour.start, value))
        }
    }
}

/** What the watch shows from [start] on, which is [dateTime] on its clock. */
data class WatchHour(val start: Instant, val dateTime: LocalDateTime, val day: WatchDay)

/** A [value] that holds from [start] on. */
data class TimedChange<out T>(val start: Instant, val value: T)

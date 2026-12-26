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

import java.time.LocalDateTime

/**
 * Returns what the watch can show at [dateTime] with this as the phone's last list, or with none.
 *
 * The list counts only on the date it was made for. Kongi's mood is worked out for the hour, so it
 * does not depend on the phone being awake.
 */
internal fun WatchToday?.dayAt(dateTime: LocalDateTime): WatchDay {
    val date = dateTime.toLocalDate()
    val time = dateTime.toLocalTime()
    return when {
        this == null -> WatchDay.NotReceived
        this.date == date -> WatchDay.Current(withMoodAt(time))
        else -> WatchDay.Outdated(kongi = kongi?.waitingAt(time), watchDate = date)
    }
}

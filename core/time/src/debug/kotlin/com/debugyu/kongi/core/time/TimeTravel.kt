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

package com.debugyu.kongi.core.time

import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

/**
 * One move of the debug build's clock, sent from adb to [TimeTravelReceiver].
 *
 * The clock runs at the normal speed from wherever it was moved to; only the distance from the
 * real time changes.
 */
internal sealed interface TimeTravel {

    /** Returns the distance from the real time after this move, from the [current] distance. */
    fun offsetAfter(current: Duration, realNow: Instant, zone: ZoneId): Duration

    /** Sets the wall clock to [dateTime] in the device's time zone. */
    data class To(val dateTime: LocalDateTime) : TimeTravel {
        override fun offsetAfter(current: Duration, realNow: Instant, zone: ZoneId): Duration =
            Duration.between(realNow, dateTime.atZone(zone).toInstant())
    }

    /** Moves the clock by [duration], forwards or, when negative, backwards. */
    data class By(val duration: Duration) : TimeTravel {
        override fun offsetAfter(current: Duration, realNow: Instant, zone: ZoneId): Duration =
            current.plus(duration)
    }

    /** Puts the clock back on the real time. */
    data object Reset : TimeTravel {
        override fun offsetAfter(current: Duration, realNow: Instant, zone: ZoneId): Duration =
            Duration.ZERO
    }

    companion object {
        /**
         * Reads a move from the broadcast's extras: [reset], else [at] as an ISO local date and
         * time (`2026-12-12T23:59:30`), else [by] as an ISO duration (`PT1H`, `-P1D`). Returns
         * null when none is given or the given one does not parse.
         */
        fun parse(at: String?, by: String?, reset: Boolean): TimeTravel? = try {
            when {
                reset -> Reset
                at != null -> To(LocalDateTime.parse(at))
                by != null -> By(Duration.parse(by))
                else -> null
            }
        } catch (_: DateTimeParseException) {
            null
        }
    }
}

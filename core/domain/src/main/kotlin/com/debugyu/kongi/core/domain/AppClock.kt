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

package com.debugyu.kongi.core.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The app's source of the current time and of the device's time zone.
 *
 * Every rule that depends on "now" or "today" reads it from here, never from `Instant.now()` or
 * `LocalDate.now()`, so tests can pin the time and a debug build can move it to check midnight
 * and time zone changes on an emulator, whose system clock cannot be set.
 */
interface AppClock {

    /** Returns the current instant. */
    fun now(): Instant

    /**
     * Returns the device's time zone at the moment of the call.
     *
     * It follows the device setting, so a value read earlier may be stale after the user travels
     * or changes the zone.
     */
    fun zone(): ZoneId

    /**
     * Returns the day the user's calendar starts its weeks on, by the app's language at the moment
     * of the call.
     */
    fun firstDayOfWeek(): DayOfWeek

    /**
     * Returns the calendar date in the device's time zone at this moment.
     *
     * A day starts at midnight in that zone, which is the boundary check-ins are recorded by.
     */
    fun today(): LocalDate = now().atZone(zone()).toLocalDate()

    /** Returns the date and time on the wall in the device's time zone at this moment. */
    fun localNow(): LocalDateTime = now().atZone(zone()).toLocalDateTime()
}

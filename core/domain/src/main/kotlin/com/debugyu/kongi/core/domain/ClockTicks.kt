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

import kotlinx.coroutines.flow.Flow

/**
 * Tells when to read [AppClock] again because the time on the wall has moved on.
 *
 * A screen that shows "today" or "now" collects [ticks] and reads the clock on each emission, so
 * it moves to the next day at midnight and follows the user when they change the time, the date
 * or the time zone.
 */
interface ClockTicks {

    /**
     * Emits once when collected, then each time the minute changes while it is collected, and
     * right after the time, the date or the time zone is changed by the user or, in a debug build,
     * by moving the app's clock.
     *
     * Minute ticks arrive only while the device is awake; after a sleep the next one may be up to
     * a minute late. Emissions are conflated, so a slow collector only sees the latest.
     */
    fun ticks(): Flow<Unit>
}

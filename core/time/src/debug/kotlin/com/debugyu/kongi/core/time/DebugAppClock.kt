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

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.SystemAppClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The debug build's [AppClock]: the system clock moved by [offset], which adb sets through
 * [TimeTravelReceiver], so midnight and the time zone rules can be tried on an emulator whose
 * system time cannot be set. The time zone is always the device's.
 *
 * The offset lives in memory and is back to zero when the process starts again.
 */
@Singleton
internal class DebugAppClock @Inject constructor() : AppClock {

    private val distance = MutableStateFlow(Duration.ZERO)

    /** The distance from the real time; emits each time the clock is moved. */
    val offset: StateFlow<Duration> = distance.asStateFlow()

    override fun now(): Instant = SystemAppClock.now().plus(distance.value)

    override fun zone(): ZoneId = SystemAppClock.zone()

    override fun firstDayOfWeek(): DayOfWeek = SystemAppClock.firstDayOfWeek()

    /** Applies [travel] and logs the new wall clock time. */
    fun travel(travel: TimeTravel) {
        distance.update { travel.offsetAfter(it, SystemAppClock.now(), zone()) }
        Timber.i("디버그 시간 이동: 이제 앱의 시각은 %s예요 (차이 %s)", localNow(), distance.value)
    }
}

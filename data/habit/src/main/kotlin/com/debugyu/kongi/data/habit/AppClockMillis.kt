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

package com.debugyu.kongi.data.habit

import com.debugyu.kongi.core.domain.AppClock
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Now, cut to the milliseconds `habit.db` and the backup keep, so a change time read back from
 * either equals the one written.
 */
internal fun AppClock.nowInMillis(): Instant = now().truncatedTo(ChronoUnit.MILLIS)

/**
 * The change time for an item last changed at [previous]: now, or one millisecond after
 * [previous] when the clock reads no later, as it can after taking a change from a device whose
 * clock runs ahead.
 *
 * The later change wins a sync, and the backup's rules refuse a change that is not later than the
 * one they hold, so a change made after another must carry a later time whatever the clock says.
 */
internal fun AppClock.changeTimeAfter(previous: Instant?): Instant {
    val now = nowInMillis()
    return if (previous == null || now > previous) now else previous.plusMillis(1)
}

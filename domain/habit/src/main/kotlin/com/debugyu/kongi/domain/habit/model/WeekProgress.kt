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

package com.debugyu.kongi.domain.habit.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * How far one week has come for a habit done some [times][Schedule.TimesPerWeek] a week.
 *
 * @property filledDays the days of the week the habit was filled on, which can be more than
 *   [target].
 * @property target the days the week asks for.
 */
data class WeekProgress(val filledDays: Int, val target: Int) {

    /** Whether the week has all the days it asks for, so the rest of it is free. */
    val isDone: Boolean get() = filledDays >= target
}

/** Returns the first day of the week this date is in, for weeks that start on [firstDayOfWeek]. */
fun LocalDate.startOfWeek(firstDayOfWeek: DayOfWeek): LocalDate =
    with(TemporalAdjusters.previousOrSame(firstDayOfWeek))

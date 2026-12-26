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

package com.debugyu.kongi.ui.habit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.domain.habit.model.Schedule
import java.time.DayOfWeek
import java.time.format.TextStyle

/**
 * Returns how often a habit repeats, in a few words: "Every day", or its days in the order the
 * locale starts the week, such as "Mon, Wed, Fri", followed by how many times a day when it is
 * more than once. A weekly schedule that names all seven days reads as every day, and a habit done
 * some times a week as that number: "3 times a week".
 */
@Composable
@ReadOnlyComposable
fun habitScheduleText(schedule: Schedule, dailyTarget: Int): String {
    if (schedule is Schedule.TimesPerWeek && dailyTarget == 1) {
        return pluralStringResource(
            R.plurals.habit_schedule_times_a_week,
            schedule.times,
            schedule.times,
        )
    }
    val days = when (schedule) {
        Schedule.Daily -> null

        is Schedule.Weekly -> weekdaysText(schedule.days)

        // "Times" would be read as the times a day here.
        is Schedule.TimesPerWeek -> pluralStringResource(
            R.plurals.habit_schedule_days_a_week,
            schedule.times,
            schedule.times,
        )
    }
    return when {
        days == null && dailyTarget == 1 -> stringResource(R.string.habit_schedule_every_day)

        days == null ->
            pluralStringResource(R.plurals.habit_schedule_every_day_times, dailyTarget, dailyTarget)

        dailyTarget == 1 -> days

        else -> pluralStringResource(
            R.plurals.habit_schedule_days_times,
            dailyTarget,
            days,
            dailyTarget,
        )
    }
}

/** The short names of [days] in the locale's order, or null when they are all seven. */
@Composable
@ReadOnlyComposable
private fun weekdaysText(days: Set<DayOfWeek>): String? {
    if (days.size == DayOfWeek.entries.size) return null
    val locale = LocalConfiguration.current.locales[0]
    return localeWeek(locale)
        .filter { it in days }
        .joinToString(stringResource(R.string.habit_schedule_day_separator)) {
            it.getDisplayName(TextStyle.SHORT, locale)
        }
}

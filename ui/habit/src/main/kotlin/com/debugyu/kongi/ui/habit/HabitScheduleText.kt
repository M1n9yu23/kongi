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
 * more than once. A weekly schedule that names all seven days reads as every day.
 */
@Composable
@ReadOnlyComposable
fun habitScheduleText(schedule: Schedule, dailyTarget: Int): String {
    val locale = LocalConfiguration.current.locales[0]
    val days = (schedule as? Schedule.Weekly)?.days
        ?.takeIf { it.size < DayOfWeek.entries.size }
        ?.let { chosen ->
            localeWeek(locale)
                .filter { it in chosen }
                .joinToString(stringResource(R.string.habit_schedule_day_separator)) {
                    it.getDisplayName(TextStyle.SHORT, locale)
                }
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

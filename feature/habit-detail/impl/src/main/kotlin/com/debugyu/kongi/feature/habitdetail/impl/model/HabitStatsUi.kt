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

package com.debugyu.kongi.feature.habitdetail.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.habit.model.HabitStats
import com.debugyu.kongi.domain.habit.model.WeekProgress

/**
 * A habit's record as the detail screen shows it, from [HabitStats].
 *
 * @property recentPercent the share of the recent scheduled days that were filled, in whole
 * percent, or null when no day counts yet.
 * @property thisWeek how far this week has come for a habit done some times a week, whose streaks
 * are in weeks; null for one counted by the day.
 */
@Immutable
internal data class HabitStatsUi(
    val currentStreak: Int,
    val longestStreak: Int,
    val recentFilledDays: Int,
    val recentDueDays: Int,
    val recentPercent: Int?,
    val thisWeek: WeekProgress? = null,
)

internal fun HabitStats.toUi(): HabitStatsUi = HabitStatsUi(
    currentStreak = currentStreak,
    longestStreak = longestStreak,
    recentFilledDays = recentFilledDays,
    recentDueDays = recentDueDays,
    recentPercent = recentCompletionPercent,
    thisWeek = thisWeek,
)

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

/**
 * How well the user has kept one habit, as of one day, for the habit's detail screen.
 *
 * A day counts only when the habit was scheduled on it, on or after its creation date, and it is
 * filled when its recorded completions reached the target recorded with them ([CheckIn.isFilled]).
 * Today counts once it is filled but never against the habit while it is still open.
 *
 * @property currentStreak the filled scheduled days in a row up to today, or up to yesterday's
 *   last scheduled day while today is still open.
 * @property longestStreak the longest such run since the habit was created, never shorter than
 *   [currentStreak].
 * @property recentFilledDays the filled scheduled days among the last [RECENT_DAYS] days.
 * @property recentDueDays the scheduled days among the last [RECENT_DAYS] days that count, the
 *   denominator of [recentCompletionPercent].
 */
data class HabitStats(
    val currentStreak: Int,
    val longestStreak: Int,
    val recentFilledDays: Int,
    val recentDueDays: Int,
) {

    /**
     * The share of [recentDueDays] that were filled, in whole percent rounded down so that 100
     * means every one, or null when no day counts yet, as on the day a habit is created.
     */
    val recentCompletionPercent: Int?
        get() = if (recentDueDays == 0) null else recentFilledDays * FULL_PERCENT / recentDueDays

    companion object {
        /** How many days, today included, the recent completion rate looks back. */
        const val RECENT_DAYS: Int = 30

        private const val FULL_PERCENT = 100
    }
}

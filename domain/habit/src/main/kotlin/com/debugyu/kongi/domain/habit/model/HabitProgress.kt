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
 * A habit together with how far the user got with it on one day.
 *
 * Progress is measured against the habit's current [Habit.dailyTarget], so a target changed today
 * shows its effect on today's list straight away.
 *
 * @property isNeeded whether the habit asks for the day whatever is done on it
 *   ([Habit.isNeededOn]).
 * @property week how far the day's week has come for a habit done some times a week, otherwise
 *   null.
 */
data class HabitProgress(
    val habit: Habit,
    val count: Int,
    val isNeeded: Boolean = true,
    val week: WeekProgress? = null,
) {

    /** Whether today's completions reached the target. */
    val isFilled: Boolean get() = count >= habit.dailyTarget

    /**
     * Whether the day counts for the habit ([Habit.isExpectedOn]). A habit that is listed but not
     * expected can be left for another day, and how far the day has come leaves it out.
     */
    val isExpected: Boolean get() = isNeeded || isFilled
}

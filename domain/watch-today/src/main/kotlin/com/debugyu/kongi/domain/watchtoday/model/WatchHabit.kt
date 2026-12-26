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

package com.debugyu.kongi.domain.watchtoday.model

import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.WeekProgress

/**
 * One habit on the watch's list.
 *
 * @property count the completions on the list's date, the watch's unconfirmed taps included.
 * @property target the daily target; the habit is filled once [count] reaches it.
 * @property week the rest of the week for a habit done some times a week, otherwise null.
 */
data class WatchHabit(
    val id: HabitId,
    val name: String,
    val icon: HabitIcon,
    val count: Int,
    val target: Int,
    val week: WatchWeek? = null,
) {
    val isFilled: Boolean get() = count >= target

    /**
     * Whether the day counts for the habit, as on the phone: a habit done some times a week that
     * is neither done nor needed today can be left for another day.
     */
    val isExpected: Boolean get() = week == null || week.isNeeded || isFilled

    /** How far the week has come with the list's date in it, or null without a [week]. */
    val weekProgress: WeekProgress?
        get() = week?.let {
            WeekProgress(
                filledDays = if (isFilled) it.filledBefore + 1 else it.filledBefore,
                target = it.target,
            )
        }
}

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

/** When a habit is due: on days of the week, or on some number of days a week. */
sealed interface Schedule {

    /**
     * Returns whether a habit with this schedule is due on [date]. One without days of its own can
     * be done on any day.
     */
    fun isScheduledOn(date: LocalDate): Boolean

    /** Due every day. */
    data object Daily : Schedule {
        override fun isScheduledOn(date: LocalDate): Boolean = true
    }

    /**
     * Due on [days] only. A habit is never saved with an empty set; [HabitDraft.validate] rejects
     * it, and an empty set here is only the in-progress state of the edit form.
     */
    data class Weekly(val days: Set<DayOfWeek>) : Schedule {
        override fun isScheduledOn(date: LocalDate): Boolean = date.dayOfWeek in days
    }

    /**
     * Due on any [times] days of each week, whichever the user likes. A day counts once, when it
     * reaches the habit's daily target.
     */
    data class TimesPerWeek(val times: Int) : Schedule {
        init {
            require(times in TIMES) { "A week has $TIMES days to do a habit on, not $times" }
        }

        override fun isScheduledOn(date: LocalDate): Boolean = true

        companion object {
            /** The days a week a habit can ask for. */
            val TIMES: IntRange = 1..7
        }
    }
}

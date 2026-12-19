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

/** The days of the week on which a habit is due. */
sealed interface Schedule {

    /** Returns whether a habit with this schedule is due on [date]. */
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
}

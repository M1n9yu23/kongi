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

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * A habit the user keeps, as stored.
 *
 * Every stored habit has passed [HabitDraft.validate]: its name is trimmed and not blank, its
 * weekly schedule names at least one day, and [dailyTarget] lies in [DAILY_TARGETS].
 *
 * @property dailyTarget how many completions fill the habit on one day; filling it feeds Kongi
 *   once.
 * @property reminderTimes the local times of the reminders on each day the habit is due, in time
 *   order without repeats; empty for none.
 * @property archived whether the user put the habit away. An archived habit keeps its history
 *   but is due on no day and sends no reminder.
 * @property createdOn the local date the habit was created. Days before it are never due, so
 *   they count neither for nor against it.
 */
data class Habit(
    val id: HabitId,
    val name: String,
    val icon: HabitIcon,
    val schedule: Schedule,
    val dailyTarget: Int,
    val reminderTimes: List<LocalTime>,
    val archived: Boolean,
    val createdOn: LocalDate,
) {

    /** Returns whether the habit expects completions on [date]. */
    fun isDueOn(date: LocalDate): Boolean =
        !archived && !date.isBefore(createdOn) && schedule.isScheduledOn(date)

    /**
     * Returns when the habit's next reminder is due after [now], both in local time: the
     * first of its [reminderTimes] still ahead on a day the habit [isDueOn]. Returns null when
     * there is nothing to remind of: no reminder time, or an archived habit.
     */
    fun nextReminderAfter(now: LocalDateTime): LocalDateTime? {
        if (archived || reminderTimes.isEmpty()) return null
        val firstDay = maxOf(now.toLocalDate(), createdOn)
        // Every schedule has a due day in any seven days in a row, and the first day's times may
        // all have passed.
        return (0L..DAYS_PER_WEEK).asSequence()
            .map { firstDay.plusDays(it) }
            .filter { isDueOn(it) }
            .flatMap { day -> reminderTimes.asSequence().map { day.atTime(it) } }
            .firstOrNull { it.isAfter(now) }
    }

    /**
     * Returns the count a day moves to when the user checks the habit once more, starting from
     * [current]. It stops at [dailyTarget], so tapping a filled habit changes nothing.
     */
    fun countAfterCheckIn(current: Int): Int = (current + 1).coerceAtMost(dailyTarget)

    /**
     * Returns the count a day moves to when the user takes one completion back from [current].
     *
     * A count above [dailyTarget], left over from a target the user has since lowered, first
     * falls to the target, so one undo always leaves the day unfilled.
     */
    fun countAfterUndo(current: Int): Int = (current.coerceAtMost(dailyTarget) - 1).coerceAtLeast(0)

    companion object {
        /** The longest name a habit can have, counted in Unicode code points. */
        const val MAX_NAME_LENGTH: Int = 30

        /** The completions per day a habit can ask for. */
        val DAILY_TARGETS: IntRange = 1..10

        private const val DAYS_PER_WEEK = 7L
    }
}

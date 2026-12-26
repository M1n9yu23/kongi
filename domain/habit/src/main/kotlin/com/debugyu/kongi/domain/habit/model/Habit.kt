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
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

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

    /**
     * Returns whether the habit is on the list of [date]. A habit done some
     * [times a week][Schedule.TimesPerWeek] is on every day's; [isExpectedOn] tells the days it
     * really asks for.
     */
    fun isDueOn(date: LocalDate): Boolean =
        !archived && !date.isBefore(createdOn) && schedule.isScheduledOn(date)

    /**
     * Returns whether [date] counts as a day to keep the habit on, so that leaving it unfilled is
     * leaving something undone.
     *
     * For a habit with days of its own these are the days it [isDueOn]. One done some
     * [times a week][Schedule.TimesPerWeek] leaves the choice of days to the user, so only two
     * kinds count: a day it was filled on, and a day the week [needs][isNeededOn].
     *
     * @param filledDays the days the habit was filled on, at least those of the week of [date] up
     *   to it.
     */
    fun isExpectedOn(
        date: LocalDate,
        filledDays: Set<LocalDate>,
        firstDayOfWeek: DayOfWeek,
    ): Boolean = isDueOn(date) &&
        (date in filledDays || isNeededOn(date, filledDays, firstDayOfWeek))

    /**
     * Returns whether the habit asks for [date] whatever is done on it: the answer is the same
     * before and after the day is filled.
     *
     * A habit with days of its own needs every day it [isDueOn]. One done some
     * [times a week][Schedule.TimesPerWeek] needs a day only when the week cannot do without it,
     * because every day left in the week is needed. Once the week is out of reach nothing more is
     * asked, nor is anything in the week the habit was created in, unless it was created on the
     * first day.
     *
     * @param filledDays the days the habit was filled on, at least those of the week of [date]
     *   before it.
     */
    fun isNeededOn(
        date: LocalDate,
        filledDays: Set<LocalDate>,
        firstDayOfWeek: DayOfWeek,
    ): Boolean {
        if (!isDueOn(date)) return false
        val times = (schedule as? Schedule.TimesPerWeek)?.times ?: return true
        val weekStart = date.startOfWeek(firstDayOfWeek)
        if (createdOn.isAfter(weekStart)) return false
        val filledBefore = filledDays.count { !it.isBefore(weekStart) && it.isBefore(date) }
        val daysLeft = ChronoUnit.DAYS.between(date, weekStart.plusWeeks(1))
        return (times - filledBefore).toLong() == daysLeft
    }

    /**
     * Returns how far the week of [date] has come, or null for a habit with days of its own.
     *
     * @param filledDays the days the habit was filled on, at least those of that week.
     */
    fun weekProgressOn(
        date: LocalDate,
        filledDays: Set<LocalDate>,
        firstDayOfWeek: DayOfWeek,
    ): WeekProgress? {
        val times = (schedule as? Schedule.TimesPerWeek)?.times ?: return null
        val week = date.startOfWeek(firstDayOfWeek)
        return WeekProgress(
            filledDays = filledDays.count { it.startOfWeek(firstDayOfWeek) == week },
            target = times,
        )
    }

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
     * Returns whether the user can say how they did on [date]: any day from the creation date to
     * [today], whether or not the schedule asks for it and even while the habit is archived. What
     * was done was done.
     */
    fun isRecordableOn(date: LocalDate, today: LocalDate): Boolean = date in createdOn..today

    /**
     * Returns the day [date] as a change to it starts from, given what is [recorded] for it.
     *
     * [today], and a day with no completions, ask for the habit's current [dailyTarget]. An
     * earlier day with completions keeps the target it was recorded with, so correcting it after
     * the target was raised does not turn a filled day into an unfilled one.
     */
    fun dayOn(date: LocalDate, recorded: CheckIn?, today: LocalDate): CheckIn {
        val count = recorded?.count ?: 0
        val target = recorded?.target?.takeIf { count > 0 && date.isBefore(today) } ?: dailyTarget
        return CheckIn(id, date, count, target)
    }

    companion object {
        /** The longest name a habit can have, counted in Unicode code points. */
        const val MAX_NAME_LENGTH: Int = 30

        /** The completions per day a habit can ask for. */
        val DAILY_TARGETS: IntRange = 1..99

        private const val DAYS_PER_WEEK = 7L
    }
}

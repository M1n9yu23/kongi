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

package com.debugyu.kongi.domain.pet.model

import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.filledDaysByHabit
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Picks Kongi's mood at a moment from the user's habits and their recent check-ins.
 *
 * The first rule that applies wins:
 * 1. Between [SLEEP_START] and [WAKE_UP] on the device, Kongi is [KongiMood.Asleep].
 * 2. When at least one habit is due today and every one of them is filled, [KongiMood.Sparkling].
 * 3. Otherwise the completion rate of the last [RECENT_DAYS] days, today included, decides:
 *    [CHEERFUL_PERCENT] or more is [KongiMood.Cheerful], [CALM_PERCENT] or more is
 *    [KongiMood.Calm], less is [KongiMood.Gloomy]. With nothing due in those days it is
 *    [KongiMood.Calm].
 * 4. A filled habit today lifts [KongiMood.Gloomy] to [KongiMood.Calm], so one check-in is always
 *    enough to cheer Kongi up.
 *
 * Today counts only the habits already filled, like a streak: a habit not done yet is not missed
 * until the day is over, so a morning with nothing checked does not lower the mood. Earlier days
 * count every due habit, filled by the target recorded that day ([CheckIn.isFilled]); today uses
 * the current target, as the today list does.
 *
 * A habit done some [times a week][com.debugyu.kongi.domain.habit.model.Schedule.TimesPerWeek] is
 * due only on the days that count for it ([Habit.isExpectedOn]), so a day the user keeps free
 * lowers nothing.
 *
 * Archived habits are left out entirely: they are resting, not missed.
 */
internal object KongiMoodCalculator {

    /** The days the completion rate looks back over, today included. */
    const val RECENT_DAYS: Long = 3

    /** The completion rate, in percent, from which Kongi is cheerful. */
    const val CHEERFUL_PERCENT: Int = 60

    /** The completion rate, in percent, from which Kongi is calm rather than gloomy. */
    const val CALM_PERCENT: Int = 30

    /** When Kongi falls asleep, inclusive. */
    val SLEEP_START: LocalTime = LocalTime.of(23, 0)

    /** When Kongi wakes up, exclusive. */
    val WAKE_UP: LocalTime = LocalTime.of(6, 0)

    private const val PERCENT = 100
    private const val DAYS_BEFORE_IN_WEEK = 6L

    /**
     * Returns the mood at [now], from [habits] and [checkIns] that cover at least the days from
     * [firstDayNeeded] to the date of [now].
     */
    fun calculate(
        habits: List<Habit>,
        checkIns: List<CheckIn>,
        now: LocalDateTime,
        firstDayOfWeek: DayOfWeek,
    ): KongiMood {
        if (isNight(now.toLocalTime())) return KongiMood.Asleep

        val today = now.toLocalDate()
        val active = habits.filterNot { it.archived }
        val byDay = checkIns.associateBy { it.habitId to it.date }
        val filledDays = checkIns.filledDaysByHabit()
        fun dueOn(date: LocalDate) = active.filter {
            it.isExpectedOn(date, filledDays[it.id].orEmpty(), firstDayOfWeek)
        }

        val dueToday = dueOn(today)
        val filledToday = dueToday.count { habit ->
            (byDay[habit.id to today]?.count ?: 0) >= habit.dailyTarget
        }
        if (dueToday.isNotEmpty() && filledToday == dueToday.size) return KongiMood.Sparkling

        var filled = filledToday
        var due = filledToday
        for (daysAgo in 1L until RECENT_DAYS) {
            val date = today.minusDays(daysAgo)
            dueOn(date).forEach { habit ->
                due++
                if (byDay[habit.id to date]?.isFilled == true) filled++
            }
        }

        val byRate = when {
            due == 0 -> KongiMood.Calm
            filled * PERCENT >= CHEERFUL_PERCENT * due -> KongiMood.Cheerful
            filled * PERCENT >= CALM_PERCENT * due -> KongiMood.Calm
            else -> KongiMood.Gloomy
        }
        return if (byRate == KongiMood.Gloomy && filledToday > 0) KongiMood.Calm else byRate
    }

    /**
     * The first day whose check-ins the mood on [today] depends on: the earliest of the
     * [RECENT_DAYS] days, with the days of its week before it, whichever day the week starts on.
     */
    fun firstDayNeeded(today: LocalDate): LocalDate =
        today.minusDays(RECENT_DAYS - 1).minusDays(DAYS_BEFORE_IN_WEEK)

    private fun isNight(time: LocalTime): Boolean =
        !time.isBefore(SLEEP_START) || time.isBefore(WAKE_UP)
}

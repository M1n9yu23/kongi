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
import com.debugyu.kongi.domain.habit.model.HabitId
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
        val today = now.toLocalDate()
        val counts = checkIns.filter { it.date == today }.associate { it.habitId to it.count }
        val due = habits.expectedOn(today, checkIns.filledDaysByHabit(), firstDayOfWeek)
        return moodAt(
            time = now.toLocalTime(),
            today = KongiCare(
                due = due.size,
                filled = due.count { (counts[it.id] ?: 0) >= it.dailyTarget },
            ),
            recentDays = careBefore(today, habits, checkIns, firstDayOfWeek),
        )
    }

    /**
     * Returns the mood at [time] of a day that has come as far as [today], after [recentDays]: the
     * rules above, once the habits are counted.
     */
    fun moodAt(time: LocalTime, today: KongiCare, recentDays: KongiCare): KongiMood {
        if (isNight(time)) return KongiMood.Asleep
        if (today.due > 0 && today.filled == today.due) return KongiMood.Sparkling

        val due = recentDays.due + today.filled
        val filled = recentDays.filled + today.filled
        val byRate = when {
            due == 0 -> KongiMood.Calm
            filled * PERCENT >= CHEERFUL_PERCENT * due -> KongiMood.Cheerful
            filled * PERCENT >= CALM_PERCENT * due -> KongiMood.Calm
            else -> KongiMood.Gloomy
        }
        return if (byRate == KongiMood.Gloomy && today.filled > 0) KongiMood.Calm else byRate
    }

    /**
     * Returns how the last [RECENT_DAYS] days went without [today] itself, from [habits] and
     * [checkIns] that cover at least the days from [firstDayNeeded] to the one before [today].
     */
    fun careBefore(
        today: LocalDate,
        habits: List<Habit>,
        checkIns: List<CheckIn>,
        firstDayOfWeek: DayOfWeek,
    ): KongiCare {
        val filledDays = checkIns.filledDaysByHabit()
        val days = (1L until RECENT_DAYS).map { today.minusDays(it) }
        return KongiCare(
            due = days.sumOf { habits.expectedOn(it, filledDays, firstDayOfWeek).size },
            filled = days.sumOf { date ->
                habits.expectedOn(date, filledDays, firstDayOfWeek)
                    .count { date in filledDays[it.id].orEmpty() }
            },
        )
    }

    /**
     * The first day whose check-ins the mood on [today] depends on: the earliest of the
     * [RECENT_DAYS] days, with the days of its week before it, whichever day the week starts on.
     */
    fun firstDayNeeded(today: LocalDate): LocalDate =
        today.minusDays(RECENT_DAYS - 1).minusDays(DAYS_BEFORE_IN_WEEK)

    /** Whether Kongi is in bed at [time]. */
    fun isNight(time: LocalTime): Boolean = !time.isBefore(SLEEP_START) || time.isBefore(WAKE_UP)
}

private fun List<Habit>.expectedOn(
    date: LocalDate,
    filledDays: Map<HabitId, Set<LocalDate>>,
    firstDayOfWeek: DayOfWeek,
): List<Habit> = filter {
    !it.archived && it.isExpectedOn(date, filledDays[it.id].orEmpty(), firstDayOfWeek)
}

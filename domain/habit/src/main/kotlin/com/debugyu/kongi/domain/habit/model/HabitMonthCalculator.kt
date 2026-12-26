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
import java.time.YearMonth

/**
 * Works out a [HabitMonth] from a habit's check-ins.
 *
 * A recorded completion is shown on any day from the creation date to today, scheduled or not,
 * because the calendar is the habit's record rather than its streak. The rest follows the
 * schedule and, like [HabitStatsCalculator], leaves the archive state out of the past: archived
 * periods are not stored. Only from today on does an archived habit stop expecting anything.
 *
 * A habit done some [times a week][Schedule.TimesPerWeek] names no days, so none is missed or due.
 */
internal object HabitMonthCalculator {

    /**
     * Returns [month] of [habit] as of [today] from [checkIns], which may arrive in any order.
     * Check-ins of other habits are ignored.
     */
    fun calculate(
        habit: Habit,
        checkIns: List<CheckIn>,
        month: YearMonth,
        today: LocalDate,
    ): HabitMonth {
        val byDate = checkIns
            .filter { it.habitId == habit.id && YearMonth.from(it.date) == month }
            .associateBy { it.date }
        val days = (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            statusOf(habit, byDate[date], date, today)
        }
        return HabitMonth(month, days)
    }

    private fun statusOf(
        habit: Habit,
        checkIn: CheckIn?,
        date: LocalDate,
        today: LocalDate,
    ): HabitDayStatus {
        val upcoming = !date.isBefore(today)
        val scheduled = habit.schedule !is Schedule.TimesPerWeek &&
            habit.schedule.isScheduledOn(date)
        return when {
            date.isBefore(habit.createdOn) -> HabitDayStatus.BEFORE_START

            checkIn != null && checkIn.count > 0 && !date.isAfter(today) ->
                if (checkIn.isFilled) HabitDayStatus.FILLED else HabitDayStatus.PARTIAL

            upcoming && scheduled && !habit.archived -> HabitDayStatus.DUE

            !upcoming && scheduled -> HabitDayStatus.MISSED

            else -> HabitDayStatus.NOT_DUE
        }
    }
}

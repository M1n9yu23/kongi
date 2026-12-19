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

/**
 * Works out a habit's [HabitStats] from its check-ins.
 *
 * Only the habit's schedule and creation date decide which days are due. Its archive state is
 * left out on purpose: archived periods are not stored, so an archived habit keeps showing the
 * history it built, and a habit brought back counts the archived days like any other. A
 * check-in on a day that is not due, for example one kept from before the schedule changed,
 * neither extends nor breaks a streak.
 */
internal object HabitStatsCalculator {

    /**
     * Returns the stats of [habit] as of [today] from [checkIns], which may arrive in any order.
     * Check-ins of other habits, before the creation date or after [today] are ignored.
     */
    fun calculate(habit: Habit, checkIns: List<CheckIn>, today: LocalDate): HabitStats {
        val filledDays = checkIns
            .filter { it.habitId == habit.id && it.isFilled }
            .mapTo(HashSet()) { it.date }
        val recentFrom = today.minusDays(HabitStats.RECENT_DAYS - 1L)

        var run = 0
        var longest = 0
        var recentFilled = 0
        var recentDue = 0
        var date = habit.createdOn
        while (!date.isAfter(today)) {
            if (habit.schedule.isScheduledOn(date)) {
                val filled = date in filledDays
                val counts = filled || date != today
                if (filled) {
                    run++
                    longest = maxOf(longest, run)
                } else if (counts) {
                    run = 0
                }
                if (counts && !date.isBefore(recentFrom)) {
                    recentDue++
                    if (filled) recentFilled++
                }
            }
            date = date.plusDays(1)
        }

        return HabitStats(
            currentStreak = run,
            longestStreak = longest,
            recentFilledDays = recentFilled,
            recentDueDays = recentDue,
        )
    }
}

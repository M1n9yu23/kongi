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

package com.debugyu.kongi.domain.habit.usecase

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.domain.habit.model.HabitProgress
import com.debugyu.kongi.domain.habit.model.filledDaysByHabit
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDate
import javax.inject.Inject

/**
 * Emits the habits due on a date, in the user's order, each with that day's count.
 *
 * It re-emits when a habit or its progress on that day or in that week changes. The caller passes
 * the date and asks again with the next one after midnight; the flow itself never moves to a new
 * day.
 */
class ObserveHabitsOnUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val clock: AppClock,
) {

    operator fun invoke(date: LocalDate): Flow<List<HabitProgress>> = combine(
        repository.observeHabits(),
        // The whole week up to the date, whichever day it starts on.
        repository.observeCheckIns(from = date.minusDays(DAYS_BEFORE_IN_WEEK), to = date),
    ) { habits, checkIns ->
        val firstDayOfWeek = clock.firstDayOfWeek()
        val counts = checkIns.filter { it.date == date }.associate { it.habitId to it.count }
        val filledDays = checkIns.filledDaysByHabit()
        habits
            .filter { it.isDueOn(date) }
            .map { habit ->
                val filled = filledDays[habit.id].orEmpty()
                HabitProgress(
                    habit = habit,
                    count = counts[habit.id] ?: 0,
                    isExpected = habit.isExpectedOn(date, filled, firstDayOfWeek),
                    week = habit.weekProgressOn(date, filled, firstDayOfWeek),
                )
            }
    }.distinctUntilChanged()

    private companion object {
        const val DAYS_BEFORE_IN_WEEK = 6L
    }
}

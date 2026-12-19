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

import com.debugyu.kongi.domain.habit.model.HabitProgress
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject

/**
 * Emits the habits due on a date, in the order they were created, each with that day's count.
 *
 * It re-emits whenever a habit or one of that day's check-ins changes. The caller passes the date
 * and asks again with the next one after midnight; the flow itself never moves to a new day.
 */
class ObserveHabitsOnUseCase @Inject constructor(private val repository: HabitRepository) {

    operator fun invoke(date: LocalDate): Flow<List<HabitProgress>> = combine(
        repository.observeHabits(),
        repository.observeCheckIns(from = date, to = date),
    ) { habits, checkIns ->
        val counts = checkIns.associate { it.habitId to it.count }
        habits
            .filter { it.isDueOn(date) }
            .map { HabitProgress(habit = it, count = counts[it.id] ?: 0) }
    }
}

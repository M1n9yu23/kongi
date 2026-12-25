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

import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDate
import javax.inject.Inject

/**
 * Emits how far a habit got on one day, with the target a change to that day is measured against
 * ([Habit.dayOn]), as of [today][invoke]. A day with no completions has a count of zero.
 *
 * Emits null for a day the user cannot record anything on ([Habit.isRecordableOn]) and once the
 * habit is deleted. It re-emits when the habit or that day changes.
 */
class ObserveHabitDayUseCase @Inject constructor(private val repository: HabitRepository) {

    operator fun invoke(id: HabitId, date: LocalDate, today: LocalDate): Flow<CheckIn?> = combine(
        repository.observeHabit(id),
        repository.observeCheckIns(date, date),
    ) { habit, checkIns ->
        habit?.takeIf { it.isRecordableOn(date, today) }
            ?.dayOn(date, recorded = checkIns.find { it.habitId == id }, today = today)
    }.distinctUntilChanged()
}

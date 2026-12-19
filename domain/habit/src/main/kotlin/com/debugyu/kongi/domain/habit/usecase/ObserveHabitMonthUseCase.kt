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

import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.HabitMonth
import com.debugyu.kongi.domain.habit.model.HabitMonthCalculator
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/**
 * Emits one month of a habit's calendar as of [today][invoke], or null once the habit is deleted.
 *
 * It re-emits when a change to the habit or its check-ins, such as a check-in from the watch,
 * changes a day of that month. Like [ObserveHabitStatsUseCase], the caller passes the date and
 * asks again with the next one after midnight.
 */
class ObserveHabitMonthUseCase @Inject constructor(private val repository: HabitRepository) {

    operator fun invoke(id: HabitId, month: YearMonth, today: LocalDate): Flow<HabitMonth?> =
        combine(
            repository.observeHabit(id),
            repository.observeCheckIns(id),
        ) { habit, checkIns ->
            habit?.let { HabitMonthCalculator.calculate(it, checkIns, month, today) }
        }.distinctUntilChanged()
}

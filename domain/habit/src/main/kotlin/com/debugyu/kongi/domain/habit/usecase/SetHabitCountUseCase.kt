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
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.error.toHabitError
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Records how many times a habit was done on a day, for a number the user types instead of adding
 * completions one by one, and returns the day as stored. The count is kept from zero to the day's
 * target.
 *
 * The day follows the same rule as [CheckInHabitUseCase]: a date after today counts as today.
 *
 * Fails with [HabitError.NOT_FOUND] when the habit was deleted meanwhile, or the storage failure.
 */
class SetHabitCountUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val clock: AppClock,
) {

    suspend operator fun invoke(
        id: HabitId,
        date: LocalDate,
        count: Int,
    ): Outcome<CheckIn, HabitError> {
        val today = clock.today()
        return repository.setCount(id, minOf(date, today), count, today)
            .mapError { it.toHabitError() }
    }
}

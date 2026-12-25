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

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.error.toHabitError
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import javax.inject.Inject

/**
 * Moves a habit right after another in the user's order, or before every other habit when there
 * is none to follow. Every list of habits, on the watch and the home screen too, takes the new
 * order.
 *
 * Fails with [HabitError.NOT_FOUND] when either habit was deleted meanwhile, or the storage
 * failure.
 */
class MoveHabitUseCase @Inject constructor(private val repository: HabitRepository) {

    suspend operator fun invoke(id: HabitId, after: HabitId?): EmptyOutcome<HabitError> =
        repository.moveHabit(id, after).mapError { it.toHabitError() }
}

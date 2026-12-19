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
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.error.toHabitError
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import javax.inject.Inject

/**
 * Deletes a habit with its whole history and cancels its reminder. The screen asks the user to
 * confirm first, because this cannot be undone.
 *
 * The reminder is cancelled only after the delete succeeds, so a failed delete leaves a habit
 * that still reminds. Deleting a habit that is already gone succeeds.
 */
class DeleteHabitUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val reminders: HabitReminderScheduler,
) {

    suspend operator fun invoke(id: HabitId): EmptyOutcome<HabitError> = repository.deleteHabit(id)
        .mapError { it.toHabitError() }
        .onSuccess { reminders.cancel(id) }
}

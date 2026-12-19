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
import com.debugyu.kongi.core.domain.flatMap
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.error.toHabitError
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import javax.inject.Inject

/**
 * Validates a draft, saves it over an existing habit and schedules the reminder again, since the
 * time or the days may have changed.
 *
 * Fails with the first rule the draft breaks, [HabitError.NOT_FOUND] when the habit was deleted
 * meanwhile, or the storage failure. Past check-ins keep the target they were recorded with;
 * today's check-in takes the new one (see [HabitRepository.updateHabit]).
 */
class UpdateHabitUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val reminders: HabitReminderScheduler,
    private val clock: AppClock,
) {

    suspend operator fun invoke(id: HabitId, draft: HabitDraft): Outcome<Habit, HabitError> =
        draft.validate()
            .flatMap { valid ->
                repository.updateHabit(id, valid, today = clock.today())
                    .mapError { it.toHabitError() }
            }
            .onSuccess { reminders.schedule(it) }
}

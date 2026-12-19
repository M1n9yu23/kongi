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

import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Emits every habit, archived ones included, in the order they were created, and re-emits
 * whenever one is added, changed, archived or deleted.
 */
class ObserveHabitsUseCase @Inject constructor(private val repository: HabitRepository) {

    operator fun invoke(): Flow<List<Habit>> = repository.observeHabits()
}

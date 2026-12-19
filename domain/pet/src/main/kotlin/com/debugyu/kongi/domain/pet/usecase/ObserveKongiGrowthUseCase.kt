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

package com.debugyu.kongi.domain.pet.usecase

import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.pet.model.KongiGrowth
import com.debugyu.kongi.domain.pet.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/**
 * Emits Kongi's growth: its bamboo leaves, its stage and its journal.
 *
 * It re-emits when a habit day becomes filled or unfilled, from the phone or the watch, and when
 * a milestone is recorded. The stage never goes down; see [KongiGrowth].
 */
class ObserveKongiGrowthUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val petRepository: PetRepository,
) {

    operator fun invoke(): Flow<KongiGrowth> = combine(
        habitRepository.observeFilledCheckInCount(),
        petRepository.observeMilestones(),
    ) { bambooLeaves, milestones ->
        KongiGrowth.of(bambooLeaves, milestones)
    }.distinctUntilChanged()
}

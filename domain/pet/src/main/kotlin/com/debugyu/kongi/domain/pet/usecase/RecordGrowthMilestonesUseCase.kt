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

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.repository.PetRepository
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Writes Kongi's growth journal: whenever the bamboo leaves reach a new stage, records that stage,
 * and any it skipped, as reached today.
 *
 * It never returns while the caller's scope is active, so the app runs it once per process in
 * its application scope. That way a stage reached by a check-in from the watch, or by data
 * restored from a backup, is recorded even when no screen is open.
 *
 * A failed write is not retried on the spot: the stage still shows, since [ObserveKongiGrowthUseCase]
 * reads it from the bamboo leaves, and the next process start records it again.
 */
class RecordGrowthMilestonesUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val petRepository: PetRepository,
    private val clock: AppClock,
) {

    suspend operator fun invoke() {
        habitRepository.observeFilledCheckInCount()
            .map { KongiStage.forBambooLeaves(it) }
            .distinctUntilChanged()
            .collect { stage ->
                if (stage != KongiStage.Newborn) {
                    petRepository.recordMilestones(stage, clock.today())
                }
            }
    }
}

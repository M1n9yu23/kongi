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

package com.debugyu.kongi.domain.house.usecase

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.error.HouseError
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.repository.HouseRepository
import javax.inject.Inject

/**
 * Pays for a snack with bamboo leaves, for Kongi to eat at once. Fails as [BringHomeItemUseCase] does,
 * without spending anything.
 */
class GiveSnackUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val houseRepository: HouseRepository,
) {

    suspend operator fun invoke(snack: Snack): EmptyOutcome<HouseError> =
        habitRepository.payingWithEarnedLeaves { earned ->
            houseRepository.giveSnack(snack, earned)
        }
}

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

import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.repository.HouseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/**
 * Emits the bamboo leaves the user can still spend: those earned less those spent.
 *
 * Never below zero. Two devices can each spend the same leaves before they sync; both purchases
 * stand, and the next leaves earned make up for it.
 */
class ObserveLeafBalanceUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val houseRepository: HouseRepository,
) {

    operator fun invoke(): Flow<Int> = combine(
        habitRepository.observeEarnedLeafCount(),
        houseRepository.observeSpentLeafCount(),
    ) { earned, spent ->
        (earned - spent).coerceAtLeast(0)
    }.distinctUntilChanged()
}

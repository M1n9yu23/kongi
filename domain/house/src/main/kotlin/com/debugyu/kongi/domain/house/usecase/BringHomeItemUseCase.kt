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
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.flatMap
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.error.HouseError
import com.debugyu.kongi.domain.house.error.toHouseError
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.repository.HouseRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Pays for an item with bamboo leaves and adds it to what the user has. Kongi does not shrink:
 * its growth follows the leaves earned, spent or not. An item the user already has costs nothing.
 *
 * Fails with [HouseError.NOT_ENOUGH_LEAVES], or the storage failure, without spending anything. That
 * the leaves cannot be counted is a storage failure too.
 */
class BringHomeItemUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val houseRepository: HouseRepository,
) {

    suspend operator fun invoke(item: HouseItem): EmptyOutcome<HouseError> {
        val earned = earnedLeaves() ?: return Outcome.Failure(HouseError.STORAGE)
        return houseRepository.bringHome(item, earned)
            .mapError { it.toHouseError() }
            .flatMap { isHome ->
                if (isHome) {
                    Outcome.Success(Unit)
                } else {
                    Outcome.Failure(HouseError.NOT_ENOUGH_LEAVES)
                }
            }
    }

    private suspend fun earnedLeaves(): Int? = habitRepository.observeEarnedLeafCount()
        .map<Int, Int?> { it }
        .catch { emit(null) }
        .first()
}

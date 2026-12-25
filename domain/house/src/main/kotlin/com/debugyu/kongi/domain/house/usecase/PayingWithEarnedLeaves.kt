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

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.flatMap
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.error.HouseError
import com.debugyu.kongi.domain.house.error.toHouseError
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Calls [pay] with the leaves the user has earned in total. When it returns false, there were too few
 * left. Whoever pays may outlive the screen, so leaves that cannot be counted are a failure too and
 * not an exception.
 */
internal suspend fun HabitRepository.payingWithEarnedLeaves(
    pay: suspend (earnedLeaves: Int) -> Outcome<Boolean, DataError.Local>,
): EmptyOutcome<HouseError> {
    val earned = observeEarnedLeafCount()
        .map<Int, Int?> { it }
        .catch { emit(null) }
        .first()
        ?: return Outcome.Failure(HouseError.STORAGE)
    return pay(earned)
        .mapError { it.toHouseError() }
        .flatMap { isPaid ->
            if (isPaid) Outcome.Success(Unit) else Outcome.Failure(HouseError.NOT_ENOUGH_LEAVES)
        }
}

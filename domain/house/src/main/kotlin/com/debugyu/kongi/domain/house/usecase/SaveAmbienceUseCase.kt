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
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.domain.house.error.HouseError
import com.debugyu.kongi.domain.house.error.toHouseError
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.repository.HouseRepository
import javax.inject.Inject

/** Saves which effects the house has, how strong they are and what time of day it is there. */
class SaveAmbienceUseCase @Inject constructor(private val repository: HouseRepository) {

    suspend operator fun invoke(ambience: Ambience): EmptyOutcome<HouseError> =
        repository.saveAmbience(ambience).mapError { it.toHouseError() }
}

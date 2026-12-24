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

import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.repository.HouseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Emits Kongi's house as last saved, or the one everyone starts with, and re-emits on a save. */
class ObserveHouseUseCase @Inject constructor(private val repository: HouseRepository) {

    operator fun invoke(): Flow<House> = repository.observeHouse()
}

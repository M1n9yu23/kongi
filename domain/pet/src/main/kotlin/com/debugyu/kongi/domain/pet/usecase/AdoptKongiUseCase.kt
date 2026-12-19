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
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.flatMap
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.domain.pet.error.PetError
import com.debugyu.kongi.domain.pet.error.toPetError
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.PetRepository
import javax.inject.Inject

/**
 * Adopts Kongi under the given name today, in the device's current time zone, replacing any Kongi
 * adopted before. Its growth journal is kept.
 *
 * Fails with [PetError.BLANK_NAME] or [PetError.NAME_TOO_LONG] without storing anything, or with
 * the storage failure.
 */
class AdoptKongiUseCase @Inject constructor(
    private val repository: PetRepository,
    private val clock: AppClock,
) {

    suspend operator fun invoke(name: String): EmptyOutcome<PetError> =
        Pet.validateName(name).flatMap { trimmed ->
            repository.adopt(Pet(name = trimmed, adoptedOn = clock.today()))
                .mapError { it.toPetError() }
        }
}

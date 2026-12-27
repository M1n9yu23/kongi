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

package com.debugyu.kongi.domain.pet.model

import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.pet.error.PetError
import java.time.LocalDate

/**
 * The user's Kongi, as adopted during onboarding and perhaps renamed since.
 *
 * @property name the name the user gave Kongi, trimmed and checked by [validateName]. It is user
 *   input: never log it.
 * @property adoptedOn the local date Kongi was adopted, the first line of its growth journal.
 */
data class Pet(val name: String, val adoptedOn: LocalDate) {

    companion object {
        /** The longest name Kongi can have, counted in Unicode code points. */
        const val MAX_NAME_LENGTH: Int = 10

        /**
         * Returns [name] trimmed, or fails with [PetError.BLANK_NAME] when nothing is left, or
         * [PetError.NAME_TOO_LONG] when more than [MAX_NAME_LENGTH] code points are.
         */
        fun validateName(name: String): Outcome<String, PetError> {
            val trimmed = name.trim()
            return when {
                trimmed.isEmpty() -> Outcome.Failure(PetError.BLANK_NAME)

                trimmed.codePointCount(0, trimmed.length) > MAX_NAME_LENGTH ->
                    Outcome.Failure(PetError.NAME_TOO_LONG)

                else -> Outcome.Success(trimmed)
            }
        }
    }
}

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

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.pet.error.PetError
import org.junit.jupiter.api.Test

internal class PetTest {

    @Test
    fun validateName_surroundingSpaces_returnsTrimmedName() {
        assertThat(Pet.validateName("  콩이 ")).isEqualTo(Outcome.Success("콩이"))
    }

    @Test
    fun validateName_onlyWhitespace_failsBlankName() {
        assertThat(Pet.validateName(" \t ")).isEqualTo(Outcome.Failure(PetError.BLANK_NAME))
    }

    @Test
    fun validateName_maxLengthInCodePoints_succeeds() {
        // Ten emoji are twenty UTF-16 units but ten code points.
        val name = "🐼".repeat(Pet.MAX_NAME_LENGTH)

        assertThat(Pet.validateName(name)).isEqualTo(Outcome.Success(name))
    }

    @Test
    fun validateName_oneOverMaxLength_failsNameTooLong() {
        val name = "판".repeat(Pet.MAX_NAME_LENGTH + 1)

        assertThat(Pet.validateName(name)).isEqualTo(Outcome.Failure(PetError.NAME_TOO_LONG))
    }
}

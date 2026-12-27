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

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.pet.error.PetError
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.model.TODAY
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class RenameKongiUseCaseTest {

    private val adopted = Pet(name = "콩이", adoptedOn = TODAY.minusDays(9))
    private val repository = FakePetRepository(initialPet = adopted)
    private val rename = RenameKongiUseCase(repository)

    @Test
    fun invoke_validName_storesTrimmedNameAndKeepsAdoptionDay() = runTest {
        assertThat(rename(" 판순이 ")).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.pet.value).isEqualTo(adopted.copy(name = "판순이"))
    }

    @Test
    fun invoke_blankName_failsAndKeepsName() = runTest {
        assertThat(rename("   ")).isEqualTo(Outcome.Failure(PetError.BLANK_NAME))
        assertThat(repository.pet.value).isEqualTo(adopted)
    }

    @Test
    fun invoke_nameOverTheLimit_failsAndKeepsName() = runTest {
        val name = "콩".repeat(Pet.MAX_NAME_LENGTH + 1)

        assertThat(rename(name)).isEqualTo(Outcome.Failure(PetError.NAME_TOO_LONG))
        assertThat(repository.pet.value).isEqualTo(adopted)
    }

    @Test
    fun invoke_diskFull_failsDiskFullAndKeepsName() = runTest {
        repository.writeFailure = DataError.Local.DISK_FULL

        assertThat(rename("판순이")).isEqualTo(Outcome.Failure(PetError.DISK_FULL))
        assertThat(repository.pet.value).isEqualTo(adopted)
    }

    @Test
    fun invoke_nothingAdopted_failsStorage() = runTest {
        repository.pet.value = null

        assertThat(rename("판순이")).isEqualTo(Outcome.Failure(PetError.STORAGE))
        assertThat(repository.pet.value).isNull()
    }
}

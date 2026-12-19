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
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.pet.error.PetError
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.model.TODAY
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.ZoneId

internal class AdoptKongiUseCaseTest {

    private val repository = FakePetRepository()

    // 2026-12-10 23:30 in Seoul, still 2026-12-10 14:30 in UTC.
    private val clock = FakeAppClock(Instant.parse("2026-12-10T14:30:00Z"), ZoneId.of("Asia/Seoul"))
    private val adopt = AdoptKongiUseCase(repository, clock)

    @Test
    fun invoke_validName_storesTrimmedNameAdoptedToday() = runTest {
        val result = adopt(" 판순이 ")

        assertThat(result).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.pet.value).isEqualTo(Pet(name = "판순이", adoptedOn = TODAY))
    }

    @Test
    fun invoke_adoptAgain_replacesPetAndKeepsJournal() = runTest {
        val journal = listOf(GrowthMilestone(KongiStage.Baby, TODAY.minusDays(3)))
        repository.pet.value = Pet(name = "콩이", adoptedOn = TODAY.minusDays(9))
        repository.milestones.value = journal

        adopt("판돌이")

        assertThat(repository.pet.value).isEqualTo(Pet(name = "판돌이", adoptedOn = TODAY))
        assertThat(repository.milestones.value).isEqualTo(journal)
    }

    @Test
    fun invoke_blankName_failsAndStoresNothing() = runTest {
        assertThat(adopt("   ")).isEqualTo(Outcome.Failure(PetError.BLANK_NAME))
        assertThat(repository.pet.value).isNull()
    }

    @Test
    fun invoke_diskFull_failsDiskFull() = runTest {
        repository.writeFailure = DataError.Local.DISK_FULL

        assertThat(adopt("콩이")).isEqualTo(Outcome.Failure(PetError.DISK_FULL))
        assertThat(repository.pet.value).isNull()
    }

    @Test
    fun invoke_unknownStorageFailure_failsStorage() = runTest {
        repository.writeFailure = DataError.Local.UNKNOWN

        assertThat(adopt("콩이")).isEqualTo(Outcome.Failure(PetError.STORAGE))
    }
}

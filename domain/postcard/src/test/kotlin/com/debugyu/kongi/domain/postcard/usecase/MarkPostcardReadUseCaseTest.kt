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

package com.debugyu.kongi.domain.postcard.usecase

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.repository.FakePostcardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class MarkPostcardReadUseCaseTest {
    private val latest = postcard(LocalDate.of(2026, 12, 14))
    private val older = postcard(LocalDate.of(2026, 12, 7))
    private val repository = FakePostcardRepository(listOf(older, latest))
    private val observePostcards = ObservePostcardsUseCase(repository)
    private val markRead = MarkPostcardReadUseCase(repository)

    @Test
    fun markRead_onePostcard_leavesTheOthersUnread() = runTest {
        assertThat(markRead(latest.firstDay)).isEqualTo(Outcome.Success(Unit))

        assertThat(observePostcards().first())
            .isEqualTo(listOf(latest.copy(isRead = true), older))
    }

    @Test
    fun markRead_storageFails_returnsTheFailure() = runTest {
        repository.writeFailure = DataError.Local.DISK_FULL

        assertThat(markRead(latest.firstDay))
            .isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
        assertThat(observePostcards().first()).isEqualTo(listOf(latest, older))
    }

    private fun postcard(firstDay: LocalDate) = Postcard(
        firstDay = firstDay,
        place = PostcardPlace.Lakeside,
        stage = KongiStage.Little,
        keptHabits = emptyList(),
    )
}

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

package com.debugyu.kongi.feature.postcardalbum.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.repository.FakePostcardRepository
import com.debugyu.kongi.domain.postcard.repository.PostcardRepository
import com.debugyu.kongi.domain.postcard.usecase.ObservePostcardsUseCase
import com.debugyu.kongi.feature.postcardalbum.impl.AlbumFixtures.POSTCARDS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class PostcardAlbumViewModelTest {

    private val clock = FakeAppClock(
        instant = Instant.parse("2026-01-19T03:00:00Z"),
        zone = ZoneId.of("Asia/Seoul"),
    )
    private val postcards = FakePostcardRepository(POSTCARDS.shuffled())

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(
        repository: PostcardRepository = postcards,
    ): PostcardAlbumViewModel {
        val viewModel = PostcardAlbumViewModel(clock, ObservePostcardsUseCase(repository))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }
        return viewModel
    }

    /** The week from December 29 on ends in January; it is with the day it is labelled with. */
    @Test
    fun state_postcards_areUnderTheMonthTheirWeekStartedIn() = runTest {
        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(PostcardAlbumContent.READY)
        assertThat(state.today).isEqualTo(LocalDate.of(2026, 1, 19))
        assertThat(state.count).isEqualTo(8)
        assertThat(state.months.map { it.month to it.postcards.size }).containsExactly(
            YearMonth.of(2026, 1) to 2,
            YearMonth.of(2025, 12) to 4,
            YearMonth.of(2025, 11) to 2,
        )
        assertThat(state.months.flatMap { it.postcards }.map { it.firstDay })
            .isEqualTo(POSTCARDS.map { it.firstDay })
    }

    @Test
    fun postcardRead_noLongerNew() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.unread()).containsExactly(POSTCARDS.first().firstDay)

        postcards.markRead(setOf(POSTCARDS.first().firstDay))

        assertThat(viewModel.unread()).containsExactly()
    }

    @Test
    fun noPostcards_saysSo() = runTest {
        assertThat(viewModel(FakePostcardRepository()).state.value.content)
            .isEqualTo(PostcardAlbumContent.EMPTY)
    }

    @Test
    fun postcardsCannotBeRead_saysSo() = runTest {
        val broken = object : PostcardRepository by postcards {
            override fun observePostcards(): Flow<List<Postcard>> = flow { throw IOException() }
        }

        assertThat(viewModel(broken).state.value.content)
            .isEqualTo(PostcardAlbumContent.LOAD_FAILED)
    }

    private fun PostcardAlbumViewModel.unread(): List<LocalDate> =
        state.value.months.flatMap { it.postcards }.filter { it.isUnread }.map { it.firstDay }
}

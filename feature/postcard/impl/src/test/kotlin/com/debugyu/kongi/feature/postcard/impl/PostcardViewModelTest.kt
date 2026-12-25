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

package com.debugyu.kongi.feature.postcard.impl

import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import com.debugyu.kongi.domain.postcard.model.KeptHabit
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.domain.postcard.repository.FakePostcardRepository
import com.debugyu.kongi.domain.postcard.repository.PostcardRepository
import com.debugyu.kongi.domain.postcard.usecase.MarkPostcardReadUseCase
import com.debugyu.kongi.domain.postcard.usecase.ObservePostcardsUseCase
import com.debugyu.kongi.feature.postcard.impl.model.KeptHabitUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardGiftUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import kotlinx.coroutines.CompletableDeferred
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
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class PostcardViewModelTest {

    private val clock = FakeAppClock(
        instant = Instant.parse("2026-12-21T03:00:00Z"),
        zone = ZoneId.of("Asia/Seoul"),
    )
    private val pets =
        FakePetRepository(initialPet = Pet(name = "바오", adoptedOn = OLDER.firstDay))
    private val postcards = FakePostcardRepository(listOf(READ, OLDER, LATEST))
    private val savedState = SavedStateHandle()
    private val pictures = FakePostcardPictures()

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
        handle: SavedStateHandle = savedState,
        picked: LocalDate? = null,
    ): PostcardViewModel {
        val viewModel = PostcardViewModel(
            firstEpochDay = picked?.toEpochDay(),
            savedStateHandle = handle,
            clock = clock,
            observePostcards = ObservePostcardsUseCase(repository),
            observePet = ObservePetUseCase(pets),
            markRead = MarkPostcardReadUseCase(repository),
            pictures = pictures,
            appScope = backgroundScope,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }
        return viewModel
    }

    private val PostcardViewModel.days get() = state.value.postcards.map { it.firstDay }

    @Test
    fun state_unreadPostcards_showsThemLatestFirst() = runTest {
        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(PostcardContent.READY)
        assertThat(state.kongiName).isEqualTo("바오")
        assertThat(state.today).isEqualTo(LocalDate.of(2026, 12, 21))
        assertThat(state.turnedOver).isNull()
        assertThat(state.postcards).containsExactly(
            PostcardUi(
                firstDay = LocalDate.of(2026, 12, 14),
                lastDay = LocalDate.of(2026, 12, 20),
                place = PostcardPlace.SnowyVillage,
                season = Season.Winter,
                stage = KongiStage.Little,
                habits = listOf(KeptHabitUi("책 읽기", HabitIcon.BOOK, 5)),
                gift = PostcardGiftUi.Backdrop,
            ),
            PostcardUi(
                firstDay = LocalDate.of(2026, 11, 23),
                lastDay = LocalDate.of(2026, 11, 29),
                place = PostcardPlace.MapleMountain,
                season = Season.Autumn,
                stage = KongiStage.Baby,
                habits = emptyList(),
                gift = PostcardGiftUi.ReturnedLeaves(40),
            ),
        )
    }

    @Test
    fun postcardShown_marksOnlyThatOneAndKeepsShowingBoth() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(PostcardAction.OnPostcardShown(LATEST.firstDay))
        testScheduler.runCurrent()

        assertThat(postcards.unread()).containsExactly(OLDER.firstDay)
        assertThat(viewModel.days).containsExactly(LATEST.firstDay, OLDER.firstDay)
    }

    @Test
    fun postcardShown_cannotBeMarked_staysUnread() = runTest {
        val viewModel = viewModel()
        postcards.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(PostcardAction.OnPostcardShown(LATEST.firstDay))
        testScheduler.runCurrent()

        assertThat(postcards.unread()).containsExactly(OLDER.firstDay, LATEST.firstDay)
        assertThat(viewModel.state.value.content).isEqualTo(PostcardContent.READY)
    }

    @Test
    fun turn_onceAndAgain_showsBackThenFront() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(PostcardAction.OnTurnClick(LATEST.firstDay))
        assertThat(viewModel.state.value.turnedOver).isEqualTo(LATEST.firstDay)

        viewModel.onAction(PostcardAction.OnTurnClick(LATEST.firstDay))
        assertThat(viewModel.state.value.turnedOver).isNull()
    }

    @Test
    fun turn_anotherPostcard_turnsTheFirstBack() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(PostcardAction.OnTurnClick(LATEST.firstDay))
        viewModel.onAction(PostcardAction.OnTurnClick(OLDER.firstDay))

        assertThat(viewModel.state.value.turnedOver).isEqualTo(OLDER.firstDay)
    }

    @Test
    fun processDeath_everythingRead_showsTheSamePostcardsTheSameWay() = runTest {
        val before = viewModel()
        before.onAction(PostcardAction.OnPostcardShown(LATEST.firstDay))
        before.onAction(PostcardAction.OnPostcardShown(OLDER.firstDay))
        before.onAction(PostcardAction.OnTurnClick(OLDER.firstDay))
        testScheduler.runCurrent()
        assertThat(postcards.unread()).isEmpty()

        val restored = SavedStateHandle(
            savedState.keys().associateWith { savedState.get<Any?>(it) },
        )
        val after = viewModel(handle = restored)

        assertThat(after.state.value).isEqualTo(before.state.value)
        assertThat(after.days).containsExactly(LATEST.firstDay, OLDER.firstDay)
    }

    @Test
    fun postcardArrivesMeanwhile_waitsForTheNextVisit() = runTest {
        val viewModel = viewModel()

        postcards.addPostcard(LATEST.copy(firstDay = LATEST.firstDay.plusDays(Postcard.DAYS)))

        assertThat(viewModel.days).containsExactly(LATEST.firstDay, OLDER.firstDay)
    }

    @Test
    fun nothingUnread_saysSo() = runTest {
        val viewModel = viewModel(repository = FakePostcardRepository(listOf(READ)))

        assertThat(viewModel.state.value.content).isEqualTo(PostcardContent.EMPTY)
    }

    @Test
    fun dataDeletedMeanwhile_saysThereIsNothing() = runTest {
        val viewModel = viewModel()

        postcards.postcards.value = emptyList()

        assertThat(viewModel.state.value.content).isEqualTo(PostcardContent.EMPTY)
    }

    @Test
    fun postcardsCannotBeRead_saysSo() = runTest {
        val broken = object : PostcardRepository by postcards {
            override fun observePostcards(): Flow<List<Postcard>> = flow { throw IOException() }
        }

        assertThat(viewModel(repository = broken).state.value.content)
            .isEqualTo(PostcardContent.LOAD_FAILED)
    }

    @Test
    fun openedFromTheAlbum_showsEveryPostcardAndWhichOneWasPicked() = runTest {
        val viewModel = viewModel(picked = READ.firstDay)

        assertThat(viewModel.days).containsExactly(LATEST.firstDay, OLDER.firstDay, READ.firstDay)
        assertThat(viewModel.state.value.openedAt).isEqualTo(READ.firstDay)
        assertThat(viewModel.state.value.isArrival).isFalse()
    }

    @Test
    fun wallpaper_saved_saysWhereItIs() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(PostcardAction.OnWallpaperClick(OLDER.firstDay))
        testScheduler.runCurrent()

        assertThat(pictures.saved).containsExactly(OLDER.firstDay)
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.postcard_wallpaper_in_gallery))

        viewModel.onAction(PostcardAction.OnMessageShown)
        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun wallpaper_noRoomLeft_saysSo() = runTest {
        val viewModel = viewModel()
        pictures.failure = DataError.Local.DISK_FULL

        viewModel.onAction(PostcardAction.OnWallpaperClick(LATEST.firstDay))
        testScheduler.runCurrent()

        assertThat(
            viewModel.state.value.userMessage,
        ).isEqualTo(DataError.Local.DISK_FULL.toUiText())
    }

    @Test
    fun wallpaper_fileWasPicked_writesToIt() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(PostcardAction.OnWallpaperFilePicked(LATEST.firstDay, "content://a/1"))
        testScheduler.runCurrent()

        assertThat(pictures.written).containsExactly(LATEST.firstDay to "content://a/1")
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.postcard_wallpaper_in_file))
    }

    @Test
    fun wallpaper_tappedAgainWhileSaving_isSavedOnce() = runTest {
        val viewModel = viewModel()
        val gate = CompletableDeferred<Unit>()
        pictures.gate = gate

        repeat(3) { viewModel.onAction(PostcardAction.OnWallpaperClick(LATEST.firstDay)) }
        gate.complete(Unit)
        testScheduler.runCurrent()

        assertThat(pictures.saved).containsExactly(LATEST.firstDay)
    }

    @Test
    fun send_ready_waitsForTheSheetOnce() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(PostcardAction.OnSendClick(LATEST.firstDay))
        testScheduler.runCurrent()
        assertThat(viewModel.state.value.outgoing)
            .isEqualTo(OutgoingPicture(FakePostcardPictures.SENT_URI, PostcardPlace.SnowyVillage))

        viewModel.onAction(PostcardAction.OnSendSheetShown)
        assertThat(viewModel.state.value.outgoing).isNull()
    }

    @Test
    fun send_cannotBeMadeReady_saysSoAndOpensNothing() = runTest {
        val viewModel = viewModel()
        pictures.failure = DataError.Local.UNKNOWN

        viewModel.onAction(PostcardAction.OnSendClick(LATEST.firstDay))
        testScheduler.runCurrent()

        assertThat(viewModel.state.value.outgoing).isNull()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.postcard_send_failed))
    }

    private fun FakePostcardRepository.unread(): List<LocalDate> =
        postcards.value.filterNot { it.isRead }.map { it.firstDay }

    private companion object {
        val LATEST = Postcard(
            firstDay = LocalDate.of(2026, 12, 14),
            place = PostcardPlace.SnowyVillage,
            stage = KongiStage.Little,
            keptHabits = listOf(KeptHabit("책 읽기", HabitIcon.BOOK, 5)),
            opensBackdrop = true,
        )
        val OLDER = Postcard(
            firstDay = LocalDate.of(2026, 11, 23),
            place = PostcardPlace.MapleMountain,
            stage = KongiStage.Baby,
            keptHabits = emptyList(),
            returnedLeaves = 40,
        )
        val READ = Postcard(
            firstDay = LocalDate.of(2026, 11, 16),
            place = PostcardPlace.Lakeside,
            stage = KongiStage.Baby,
            keptHabits = emptyList(),
            isRead = true,
        )
    }
}

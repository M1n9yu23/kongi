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

package com.debugyu.kongi.feature.wearpet.impl

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.repository.FakeWatchTodayRepository
import com.debugyu.kongi.domain.watchtoday.usecase.ObserveWatchDayUseCase
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

@OptIn(ExperimentalCoroutinesApi::class)
internal class WearPetViewModelTest {

    // Noon in Seoul on TODAY.
    private val clock = FakeAppClock(Instant.parse("2026-12-13T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val ticks = FakeClockTicks()
    private val repository = FakeWatchTodayRepository(
        WatchToday(date = TODAY, kongi = KONGI, habits = listOf(WATER, BOOK)),
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(): WearPetViewModel {
        val viewModel =
            WearPetViewModel(ObserveWatchDayUseCase(repository, clock, ticks), clock, ticks)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    @Test
    fun state_todaysList_showsKongiMoodAndProgress() = runTest {
        assertThat(viewModel().state.value).isEqualTo(
            WearPetState(
                content = WearPetContent.READY,
                name = "콩이",
                stage = KongiStage.Baby,
                mood = KongiMood.Cheerful,
                progress = WatchProgressUi(
                    text = UiText.PluralResource(
                        WatchTodayR.plurals.watch_today_progress_some,
                        2,
                        listOf(1, 2),
                    ),
                    fraction = 0.5f,
                ),
            ),
        )
    }

    @Test
    fun state_roomFromThePhone_isShownInItsAir() = runTest {
        val air = Ambience(setOf(HouseEffect.Rain), EffectStrength.Strong)
        repository.today.value = repository.today.value!!.copy(
            kongi = KONGI.copy(leavesToNextStage = 12, cabin = BARE_ROOM, ambience = air),
        )

        val state = viewModel().state.value

        assertThat(state.leavesToNextStage).isEqualTo(12)
        assertThat(state.cabin).isEqualTo(BARE_ROOM)
        assertThat(state.conditions).isEqualTo(
            SceneConditions(
                SceneLight.Cloudy,
                setOf(HouseEffect.Rain),
                EffectStrength.Strong,
            ),
        )
    }

    @Test
    fun state_eveningComes_lightFollowsTheWatch() = runTest {
        val viewModel = viewModel()
        assertThat(viewModel.state.value.conditions.light).isEqualTo(SceneLight.Day)

        // Five in the afternoon, then eight.
        clock.instant = Instant.parse("2026-12-13T08:00:00Z")
        ticks.tick()
        assertThat(viewModel.state.value.conditions.light).isEqualTo(SceneLight.Dusk)

        clock.instant = Instant.parse("2026-12-13T11:00:00Z")
        ticks.tick()
        assertThat(viewModel.state.value.conditions.light).isEqualTo(SceneLight.Night)
    }

    @Test
    fun state_tapOnTheTodayList_movesTheProgress() = runTest {
        val viewModel = viewModel()

        repository.checkIn(BOOK.id, TODAY)
        repository.checkIn(BOOK.id, TODAY)

        assertThat(viewModel.state.value.progress?.fraction).isEqualTo(1f)
    }

    @Test
    fun state_nothingDue_hasNoProgress() = runTest {
        repository.today.value = repository.today.value!!.copy(habits = emptyList())

        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(WearPetContent.READY)
        assertThat(state.progress).isNull()
    }

    @Test
    fun state_nothingFromPhone_saysSo() = runTest {
        repository.today.value = null

        assertThat(viewModel().state.value.content).isEqualTo(WearPetContent.NOT_RECEIVED)
    }

    @Test
    fun state_kongiNotAdoptedOnPhone_saysSo() = runTest {
        repository.today.value = WatchToday(date = TODAY, kongi = null, habits = emptyList())

        assertThat(viewModel().state.value.content).isEqualTo(WearPetContent.NOT_ADOPTED)
    }

    @Test
    fun state_listFromYesterday_keepsKongiAndItsRoomButNotItsMoodOrProgress() = runTest {
        repository.today.value = WatchToday(
            date = TODAY.minusDays(1),
            kongi = KONGI.copy(mood = KongiMood.Sparkling, cabin = BARE_ROOM),
            habits = listOf(WATER),
        )

        assertThat(viewModel().state.value).isEqualTo(
            WearPetState(
                content = WearPetContent.OUTDATED,
                name = "콩이",
                stage = KongiStage.Baby,
                cabin = BARE_ROOM,
            ),
        )
    }

    @Test
    fun state_listFromYesterdayWithoutKongi_knowsNoName() = runTest {
        repository.today.value = WatchToday(TODAY.minusDays(1), kongi = null, habits = emptyList())

        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(WearPetContent.OUTDATED)
        assertThat(state.name).isNull()
    }

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 13)
        val BARE_ROOM = Cabin.Default.copy(furniture = emptyList())
        val KONGI = WatchKongi(name = "콩이", stage = KongiStage.Baby, mood = KongiMood.Cheerful)
        val WATER = WatchHabit(HabitId(1), "물 마시기", HabitIcon.WATER, count = 1, target = 1)
        val BOOK = WatchHabit(HabitId(2), "책 읽기", HabitIcon.BOOK, count = 1, target = 3)
    }
}

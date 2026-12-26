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

package com.debugyu.kongi.feature.weartoday.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.model.WatchWeek
import com.debugyu.kongi.domain.watchtoday.repository.FakeWatchTodayRepository
import com.debugyu.kongi.domain.watchtoday.repository.FakeWatchTodayRepository.Tap
import com.debugyu.kongi.domain.watchtoday.usecase.CheckInFromWatchUseCase
import com.debugyu.kongi.domain.watchtoday.usecase.ObserveWatchDayUseCase
import com.debugyu.kongi.domain.watchtoday.usecase.UndoCheckInFromWatchUseCase
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import com.debugyu.kongi.ui.pet.KongiAct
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
internal class WearTodayViewModelTest {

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

    private fun TestScope.viewModel(): WearTodayViewModel {
        val viewModel = WearTodayViewModel(
            observeWatchDay = ObserveWatchDayUseCase(repository, clock, ticks),
            checkInFromWatch = CheckInFromWatchUseCase(repository),
            undoCheckInFromWatch = UndoCheckInFromWatchUseCase(repository),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    @Test
    fun state_todaysList_showsKongiAndHabits() = runTest {
        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(WearTodayContent.READY)
        assertThat(state.listDate).isEqualTo(TODAY)
        assertThat(state.stage).isEqualTo(KongiStage.Baby)
        assertThat(state.mood).isEqualTo(KongiMood.Cheerful)
        assertThat(state.habits).containsExactly(
            WearHabitUi(1, "물 마시기", HabitIcon.WATER, count = 0, target = 1, isFilled = false),
            WearHabitUi(2, "책 읽기", HabitIcon.BOOK, count = 1, target = 3, isFilled = false),
        )
        assertThat(state.progress).isEqualTo(
            UiText.PluralResource(WatchTodayR.plurals.watch_today_progress_none, 2, listOf(2)),
        )
    }

    @Test
    fun state_nothingFromPhone_saysSo() = runTest {
        repository.today.value = null

        assertThat(viewModel().state.value.content).isEqualTo(WearTodayContent.NOT_RECEIVED)
    }

    @Test
    fun state_kongiNotAdoptedOnPhone_saysSo() = runTest {
        repository.today.value = WatchToday(date = TODAY, kongi = null, habits = emptyList())

        assertThat(viewModel().state.value.content).isEqualTo(WearTodayContent.NOT_ADOPTED)
    }

    @Test
    fun state_listFromYesterday_hidesItsHabitsAndKeepsKongi() = runTest {
        repository.today.value = repository.today.value!!.copy(date = TODAY.minusDays(1))

        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(WearTodayContent.OUTDATED)
        assertThat(state.habits).isEmpty()
        assertThat(state.listDate).isNull()
        assertThat(state.stage).isEqualTo(KongiStage.Baby)
    }

    @Test
    fun state_listFromYesterday_dropsYesterdaysMood() = runTest {
        repository.today.value = repository.today.value!!.copy(date = TODAY.minusDays(1))

        assertThat(viewModel().state.value.mood).isEqualTo(KongiMood.Calm)
    }

    @Test
    fun state_nothingDue_hasNoProgress() = runTest {
        repository.today.value = repository.today.value!!.copy(habits = emptyList())

        assertThat(viewModel().state.value.progress).isNull()
    }

    @Test
    fun onHabitClick_notFilled_checksInForTheListsDateAndFeeds() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))

        assertThat(repository.taps).containsExactly(Tap(HabitId(1), TODAY, isUndo = false))
        assertThat(viewModel.state.value.habits.first().isFilled).isEqualTo(true)
        assertThat(viewModel.state.value.feedings).isEqualTo(1)
        assertThat(viewModel.state.value.progress).isEqualTo(
            UiText.PluralResource(WatchTodayR.plurals.watch_today_progress_some, 2, listOf(1, 2)),
        )
    }

    @Test
    fun onHabitClick_eachHabit_namesWhatKongiDoesNext() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))
        assertThat(viewModel.state.value.act).isEqualTo(KongiAct.Drink)
        assertThat(viewModel.state.value.fedHabitId).isEqualTo(1L)

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 2))
        assertThat(viewModel.state.value.feedings).isEqualTo(2)
        assertThat(viewModel.state.value.act).isEqualTo(KongiAct.Read)
        assertThat(viewModel.state.value.fedHabitId).isEqualTo(2L)
    }

    @Test
    fun onHabitClick_lastHabitDone_sparklesBeforeThePhoneAnswers() = runTest {
        repository.today.value = repository.today.value!!.copy(habits = listOf(WATER))
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Sparkling)

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))
        assertThat(viewModel.state.value.mood).isEqualTo(KongiMood.Cheerful)
    }

    @Test
    fun state_vibrationOffOnThePhone_isOffHereToo() = runTest {
        repository.today.value = repository.today.value!!.copy(hapticsEnabled = false)

        assertThat(viewModel().state.value.hapticsEnabled).isEqualTo(false)
    }

    @Test
    fun onHabitClick_habitThatCanWait_countsForTheDayAndItsWeekAtOnce() = runTest {
        val week = WatchWeek(filledBefore = 1, target = 2, isNeeded = false)
        repository.today.value =
            repository.today.value!!.copy(habits = listOf(WATER.copy(week = week)))
        val viewModel = viewModel()

        assertThat(viewModel.state.value.progress)
            .isEqualTo(UiText.StringResource(WatchTodayR.string.watch_today_progress_free))
        assertThat(viewModel.state.value.habits.single().week)
            .isEqualTo(WeekProgress(filledDays = 1, target = 2))

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))

        assertThat(viewModel.state.value.progress)
            .isEqualTo(UiText.StringResource(WatchTodayR.string.watch_today_progress_all))
        assertThat(viewModel.state.value.habits.single().week)
            .isEqualTo(WeekProgress(filledDays = 2, target = 2))
    }

    @Test
    fun onHabitClick_filled_takesOneBack() = runTest {
        repository.today.value =
            repository.today.value!!.copy(habits = listOf(WATER.copy(count = 1), BOOK))
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))

        assertThat(repository.taps).containsExactly(Tap(HabitId(1), TODAY, isUndo = true))
        assertThat(viewModel.state.value.feedings).isEqualTo(0)
    }

    @Test
    fun onHabitLongClick_someDone_takesOneBack() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitLongClick(habitId = 2))

        assertThat(repository.taps).containsExactly(Tap(HabitId(2), TODAY, isUndo = true))
        assertThat(viewModel.state.value.habits.last().count).isEqualTo(0)
    }

    @Test
    fun onHabitLongClick_nothingDone_doesNothing() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitLongClick(habitId = 1))

        assertThat(repository.taps).isEmpty()
    }

    @Test
    fun onHabitClick_listOutdated_sendsNothing() = runTest {
        repository.today.value = repository.today.value!!.copy(date = TODAY.minusDays(1))
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))

        assertThat(repository.taps).isEmpty()
    }

    @Test
    fun onHabitClick_queueFails_showsMessageUntilShown() = runTest {
        repository.writeFailure = DataError.Local.UNKNOWN
        val viewModel = viewModel()

        viewModel.onAction(WearTodayAction.OnHabitClick(habitId = 1))

        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.wear_today_send_failed))
        assertThat(viewModel.state.value.feedings).isEqualTo(0)

        viewModel.onAction(WearTodayAction.OnMessageShown)

        assertThat(viewModel.state.value.userMessage).isNull()
    }

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 13)
        val KONGI = WatchKongi(name = "콩이", stage = KongiStage.Baby, mood = KongiMood.Cheerful)
        val WATER = WatchHabit(HabitId(1), "물 마시기", HabitIcon.WATER, count = 0, target = 1)
        val BOOK = WatchHabit(HabitId(2), "책 읽기", HabitIcon.BOOK, count = 1, target = 3)
    }
}

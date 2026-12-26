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

package com.debugyu.kongi.feature.habitdetail.impl

import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.designsystem.component.PixelCalendarMark
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.habit.usecase.CheckInHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitDayUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitMonthUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitStatsUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.SetHabitCountUseCase
import com.debugyu.kongi.domain.habit.usecase.UndoCheckInUseCase
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDayUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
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
internal class HabitDetailViewModelTest {

    /** 2026-12-13, 10:00 in Seoul. */
    private val clock = FakeAppClock(
        instant = Instant.parse("2026-12-13T01:00:00Z"),
        zone = ZoneId.of("Asia/Seoul"),
    )
    private val ticks = FakeClockTicks()
    private val today = LocalDate.of(2026, 12, 13)
    private val yesterday = today.minusDays(1)
    private val stored = Habit(
        id = HabitId(STORED_ID),
        name = "책 읽기",
        icon = HabitIcon.BOOK,
        schedule = Schedule.Daily,
        dailyTarget = 1,
        reminderTimes = emptyList(),
        archived = false,
        createdOn = today.minusDays(2),
    )

    /** The two days before today are filled; today is still open. */
    private val habits = FakeHabitRepository(
        initialHabits = listOf(stored),
        initialCheckIns = listOf(
            CheckIn(stored.id, today.minusDays(2), count = 1, target = 1),
            CheckIn(stored.id, today.minusDays(1), count = 1, target = 1),
        ),
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val december = YearMonth.of(2026, 12)

    private fun TestScope.viewModel(
        habitId: Long = STORED_ID,
        repository: HabitRepository = habits,
        handle: SavedStateHandle = SavedStateHandle(),
    ): HabitDetailViewModel {
        val viewModel = newViewModel(habitId, repository, handle)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    @Test
    fun state_storedHabit_showsHabitAndRecordUpToToday() = runTest {
        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(HabitDetailContent.FOUND)
        assertThat(state.habit?.name).isEqualTo("책 읽기")
        val stats = state.stats
        assertThat(stats).isNotNull()
        assertThat(stats?.currentStreak).isEqualTo(2)
        assertThat(stats?.longestStreak).isEqualTo(2)
        assertThat(stats?.recentPercent).isEqualTo(100)
    }

    @Test
    fun state_checkedInToday_reEmitsLongerStreak() = runTest {
        val viewModel = viewModel()

        habits.checkIn(stored.id, today)

        assertThat(viewModel.state.value.stats?.currentStreak).isEqualTo(3)
    }

    @Test
    fun state_dayPassesUnfilled_resetsStreakAfterMidnight() = runTest {
        val viewModel = viewModel()

        clock.instant = clock.instant.plusSeconds(SECONDS_PER_DAY)
        ticks.tick()

        assertThat(viewModel.state.value.stats?.currentStreak).isEqualTo(0)
        assertThat(viewModel.state.value.stats?.longestStreak).isEqualTo(2)
    }

    @Test
    fun state_archivedElsewhere_showsArchived() = runTest {
        val viewModel = viewModel()

        habits.setArchived(stored.id, archived = true)

        assertThat(viewModel.state.value.habit?.isArchived).isEqualTo(true)
    }

    @Test
    fun state_unknownHabit_showsMissing() = runTest {
        val state = viewModel(habitId = 42).state.value

        assertThat(state.content).isEqualTo(HabitDetailContent.MISSING)
        assertThat(state.habit).isNull()
    }

    @Test
    fun state_deletedWhileOpen_showsMissing() = runTest {
        val viewModel = viewModel()

        habits.deleteHabit(stored.id)

        assertThat(viewModel.state.value.content).isEqualTo(HabitDetailContent.MISSING)
    }

    @Test
    fun state_habitReadFails_showsLoadFailed() = runTest {
        val failing = object : HabitRepository by habits {
            override fun observeHabit(id: HabitId): Flow<Habit?> = flow { throw IOException() }
        }

        val state = viewModel(repository = failing).state.value

        assertThat(state.content).isEqualTo(HabitDetailContent.LOAD_FAILED)
    }

    @Test
    fun state_recordReadFails_keepsHabitAndSaysRecordFailed() = runTest {
        val failing = object : HabitRepository by habits {
            override fun observeCheckIns(habitId: HabitId): Flow<List<CheckIn>> =
                flow { throw IOException() }
        }

        val state = viewModel(repository = failing).state.value

        assertThat(state.content).isEqualTo(HabitDetailContent.FOUND)
        assertThat(state.stats).isNull()
        assertThat(state.calendar).isNull()
        assertThat(state.isRecordFailed).isTrue()
    }

    @Test
    fun state_beforeCollecting_isLoading() {
        val viewModel = newViewModel()

        assertThat(viewModel.state.value.content).isEqualTo(HabitDetailContent.LOADING)
        assertThat(viewModel.state.value.isRecordFailed).isFalse()
    }

    @Test
    fun calendar_showsCurrentMonthFromCreationToToday() = runTest {
        val calendar = viewModel().state.value.calendar

        assertThat(calendar).isNotNull()
        assertThat(calendar?.month).isEqualTo(december)
        assertThat(calendar?.today).isEqualTo(today)
        assertThat(calendar?.marks?.subList(9, 14)).isEqualTo(
            listOf(
                PixelCalendarMark.NONE,
                PixelCalendarMark.DONE,
                PixelCalendarMark.DONE,
                PixelCalendarMark.PLANNED,
                PixelCalendarMark.PLANNED,
            ),
        )
        assertThat(calendar?.canShowPrevious).isEqualTo(false)
        assertThat(calendar?.canShowNext).isEqualTo(false)
    }

    @Test
    fun calendar_checkedInToday_marksTodayDone() = runTest {
        val viewModel = viewModel()

        habits.checkIn(stored.id, today)

        assertThat(viewModel.state.value.calendar?.marks?.get(12)).isEqualTo(PixelCalendarMark.DONE)
    }

    @Test
    fun previousMonth_stepsBackAndKeepsTheMonthInTheHandle() = runTest {
        startedInOctober()
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle = handle)

        viewModel.onAction(HabitDetailAction.OnPreviousMonthClick)

        val calendar = viewModel.state.value.calendar
        assertThat(calendar?.month).isEqualTo(december.minusMonths(1))
        assertThat(calendar?.canShowPrevious).isEqualTo(true)
        assertThat(calendar?.canShowNext).isEqualTo(true)
        assertThat(handle.get<String>(MONTH_KEY)).isEqualTo("2026-11")
    }

    @Test
    fun previousMonth_atCreationMonth_staysPut() = runTest {
        startedInOctober()
        val viewModel = viewModel(handle = SavedStateHandle(mapOf(MONTH_KEY to "2026-10")))

        viewModel.onAction(HabitDetailAction.OnPreviousMonthClick)

        assertThat(viewModel.state.value.calendar?.month).isEqualTo(YearMonth.of(2026, 10))
        assertThat(viewModel.state.value.calendar?.canShowPrevious).isEqualTo(false)
    }

    @Test
    fun nextMonth_backToCurrentMonth_clearsTheHandle() = runTest {
        startedInOctober()
        val handle = SavedStateHandle(mapOf(MONTH_KEY to "2026-11"))
        val viewModel = viewModel(handle = handle)

        viewModel.onAction(HabitDetailAction.OnNextMonthClick)

        assertThat(viewModel.state.value.calendar?.month).isEqualTo(december)
        assertThat(handle.get<String>(MONTH_KEY)).isNull()
    }

    @Test
    fun nextMonth_atCurrentMonth_staysPut() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(HabitDetailAction.OnNextMonthClick)

        assertThat(viewModel.state.value.calendar?.month).isEqualTo(december)
    }

    @Test
    fun calendar_restoredHandle_showsTheSteppedMonth() = runTest {
        startedInOctober()

        val state = viewModel(handle = SavedStateHandle(mapOf(MONTH_KEY to "2026-10"))).state.value

        assertThat(state.calendar?.month).isEqualTo(YearMonth.of(2026, 10))
    }

    @Test
    fun calendar_steppedMonthInTheFuture_showsCurrentMonth() = runTest {
        val state = viewModel(handle = SavedStateHandle(mapOf(MONTH_KEY to "2027-01"))).state.value

        assertThat(state.calendar?.month).isEqualTo(december)
    }

    @Test
    fun calendar_newMonthBegins_followsToday() = runTest {
        val viewModel = viewModel()

        clock.instant = clock.instant.plusSeconds(SECONDS_PER_DAY * DAYS_TO_NEW_YEAR)
        ticks.tick()

        assertThat(viewModel.state.value.calendar?.month).isEqualTo(YearMonth.of(2027, 1))
        assertThat(viewModel.state.value.calendar?.canShowPrevious).isEqualTo(true)
    }

    @Test
    fun day_untilOneIsPicked_isNull() = runTest {
        assertThat(viewModel().state.value.day).isNull()
    }

    @Test
    fun dayClick_showsWhatIsRecordedAndKeepsTheDayInTheHandle() = runTest {
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle = handle)

        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        assertThat(
            viewModel.state.value.day,
        ).isEqualTo(HabitDayUi(yesterday, count = 1, target = 1))
        assertThat(handle.get<String>(DAY_KEY)).isEqualTo("2026-12-12")
    }

    @Test
    fun dayRemoveThenAdd_changesTheDayTheMarkAndTheStreak() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        viewModel.onAction(HabitDetailAction.OnDayRemoveClick)

        assertThat(viewModel.state.value.day?.count).isEqualTo(0)
        assertThat(viewModel.state.value.calendar?.marks?.get(11))
            .isEqualTo(PixelCalendarMark.MISSED)
        assertThat(viewModel.state.value.stats?.currentStreak).isEqualTo(0)

        viewModel.onAction(HabitDetailAction.OnDayAddClick)

        assertThat(viewModel.state.value.day?.isFilled).isEqualTo(true)
        assertThat(viewModel.state.value.stats?.currentStreak).isEqualTo(2)
    }

    @Test
    fun dayCountTyped_isRecordedOnThatDayOnly() = runTest {
        habits.habits.value = listOf(stored.copy(dailyTarget = 12))
        habits.checkIns.value = emptyList()
        val viewModel = viewModel()
        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        // Typing 12 reports 1 on the way.
        viewModel.onAction(HabitDetailAction.OnDayCountChange(1))
        viewModel.onAction(HabitDetailAction.OnDayCountChange(12))

        assertThat(habits.checkIns.value)
            .isEqualTo(listOf(CheckIn(stored.id, yesterday, count = 12, target = 12)))
    }

    @Test
    fun day_recordedBeforeTheTargetWasRaised_keepsItsTarget() = runTest {
        habits.habits.value = listOf(stored.copy(dailyTarget = 5))
        val viewModel = viewModel()

        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        assertThat(
            viewModel.state.value.day,
        ).isEqualTo(HabitDayUi(yesterday, count = 1, target = 1))
    }

    @Test
    fun dayClick_futureOrBeforeCreation_picksNothing() = runTest {
        val viewModel = viewModel()

        listOf(today.plusDays(1), today.minusDays(3)).forEach { date ->
            viewModel.onAction(HabitDetailAction.OnDayClick(date))
            viewModel.onAction(HabitDetailAction.OnDayAddClick)

            assertThat(viewModel.state.value.day).isNull()
        }
        assertThat(habits.checkIns.value.size).isEqualTo(2)
    }

    @Test
    fun dayClick_archivedHabit_canStillBeCorrected() = runTest {
        habits.habits.value = listOf(stored.copy(archived = true))
        val viewModel = viewModel()
        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        viewModel.onAction(HabitDetailAction.OnDayRemoveClick)

        assertThat(viewModel.state.value.day?.count).isEqualTo(0)
    }

    @Test
    fun monthStep_letsGoOfTheDay() = runTest {
        startedInOctober()
        val handle = SavedStateHandle()
        val viewModel = viewModel(handle = handle)
        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        viewModel.onAction(HabitDetailAction.OnPreviousMonthClick)
        viewModel.onAction(HabitDetailAction.OnNextMonthClick)

        assertThat(viewModel.state.value.day).isNull()
        assertThat(handle.get<String>(DAY_KEY)).isNull()
    }

    @Test
    fun day_restoredHandle_showsIt() = runTest {
        val handle = SavedStateHandle(mapOf(DAY_KEY to "2026-12-11"))

        assertThat(viewModel(handle = handle).state.value.day?.date).isEqualTo(today.minusDays(2))
    }

    @Test
    fun day_newMonthBegins_isNoLongerShown() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        clock.instant = clock.instant.plusSeconds(SECONDS_PER_DAY * DAYS_TO_NEW_YEAR)
        ticks.tick()

        assertThat(viewModel.state.value.day).isNull()
    }

    @Test
    fun dayWriteFails_keepsTheDayAndSaysSoUntilShown() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))
        habits.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(HabitDetailAction.OnDayRemoveClick)

        assertThat(viewModel.state.value.day?.count).isEqualTo(1)
        assertThat(viewModel.state.value.userMessage).isNotNull()

        viewModel.onAction(HabitDetailAction.OnMessageShown)

        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun dayReadFails_keepsTheCalendarAndSaysRecordFailed() = runTest {
        val failing = object : HabitRepository by habits {
            override fun observeCheckIns(from: LocalDate, to: LocalDate): Flow<List<CheckIn>> =
                flow { throw IOException() }
        }
        val viewModel = viewModel(repository = failing)

        viewModel.onAction(HabitDetailAction.OnDayClick(yesterday))

        assertThat(viewModel.state.value.calendar).isNotNull()
        assertThat(viewModel.state.value.day).isNull()
        assertThat(viewModel.state.value.isRecordFailed).isTrue()
    }

    private fun startedInOctober() {
        habits.habits.value = listOf(stored.copy(createdOn = LocalDate.of(2026, 10, 20)))
    }

    private fun newViewModel(
        habitId: Long = STORED_ID,
        repository: HabitRepository = habits,
        handle: SavedStateHandle = SavedStateHandle(),
    ): HabitDetailViewModel = HabitDetailViewModel(
        habitId = habitId,
        savedStateHandle = handle,
        clock = clock,
        clockTicks = ticks,
        observeHabit = ObserveHabitUseCase(repository),
        observeHabitStats = ObserveHabitStatsUseCase(repository, clock),
        observeHabitMonth = ObserveHabitMonthUseCase(repository),
        observeHabitDay = ObserveHabitDayUseCase(repository),
        checkInHabit = CheckInHabitUseCase(repository, clock),
        undoCheckIn = UndoCheckInUseCase(repository, clock),
        setHabitCount = SetHabitCountUseCase(repository, clock),
    )

    private companion object {
        const val STORED_ID = 7L
        const val SECONDS_PER_DAY = 86_400L

        /** From 2026-12-13 to 2027-01-01. */
        const val DAYS_TO_NEW_YEAR = 19L
        const val MONTH_KEY = "month"
        const val DAY_KEY = "day"
    }
}

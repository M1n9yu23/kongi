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

package com.debugyu.kongi.feature.habitlist.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.habit.usecase.MoveHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsUseCase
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
import java.time.DayOfWeek
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
internal class HabitListViewModelTest {

    private val water = habit(id = 1, name = "물 마시기")
    private val book = habit(id = 2, name = "책 읽기", archived = true)
    private val run = habit(
        id = 3,
        name = "달리기",
        schedule = Schedule.Weekly(setOf(DayOfWeek.SATURDAY)),
    )
    private val habits = FakeHabitRepository(initialHabits = listOf(water, book, run))

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(repository: HabitRepository = habits): HabitListViewModel {
        val viewModel =
            HabitListViewModel(ObserveHabitsUseCase(repository), MoveHabitUseCase(repository))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    @Test
    fun state_beforeCollecting_isLoading() {
        val viewModel = HabitListViewModel(ObserveHabitsUseCase(habits), MoveHabitUseCase(habits))

        assertThat(viewModel.state.value.content).isEqualTo(HabitListContent.LOADING)
    }

    @Test
    fun state_mixedHabits_splitsKeptFromArchivedInTheUsersOrder() = runTest {
        val state = viewModel().state.value

        assertThat(state.content).isEqualTo(HabitListContent.READY)
        assertThat(state.habits.map { it.id }).containsExactly(1L, 3L)
        assertThat(state.archived.map { it.id }).containsExactly(2L)
        assertThat(state.habits.last().schedule)
            .isEqualTo(Schedule.Weekly(setOf(DayOfWeek.SATURDAY)))
    }

    @Test
    fun state_habitArchivedElsewhere_movesToArchived() = runTest {
        val viewModel = viewModel()

        habits.setArchived(water.id, archived = true)

        assertThat(viewModel.state.value.habits.map { it.id }).containsExactly(3L)
        assertThat(viewModel.state.value.archived.map { it.id }).containsExactly(1L, 2L)
    }

    @Test
    fun state_noHabits_isReadyAndEmpty() = runTest {
        val state = viewModel(FakeHabitRepository()).state.value

        assertThat(state.content).isEqualTo(HabitListContent.READY)
        assertThat(state.habits).isEmpty()
        assertThat(state.archived).isEmpty()
    }

    @Test
    fun state_readFails_showsLoadFailed() = runTest {
        val failing = object : HabitRepository by habits {
            override fun observeHabits(): Flow<List<Habit>> = flow { throw IOException() }
        }

        val state = viewModel(failing).state.value

        assertThat(state.content).isEqualTo(HabitListContent.LOAD_FAILED)
    }

    @Test
    fun drag_beforeTheDrop_showsTheHabitThereWithoutStoringIt() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(HabitListAction.OnHabitDragPast(water.id.value, run.id.value, true))

        assertThat(viewModel.state.value.habits.map { it.id }).containsExactly(3L, 1L)
        assertThat(habits.habits.value).containsExactly(water, book, run)
    }

    @Test
    fun drop_storesWhereTheHabitWasDraggedTo() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(HabitListAction.OnHabitDragPast(water.id.value, run.id.value, true))
        viewModel.onAction(HabitListAction.OnHabitDrop(water.id.value))

        assertThat(habits.habits.value).containsExactly(book, run, water)
        assertThat(viewModel.state.value.habits.map { it.id }).containsExactly(3L, 1L)
    }

    @Test
    fun drop_draggedBackToItsPlace_storesNothing() = runTest {
        val viewModel = viewModel()
        habits.writeFailure = DataError.Local.UNKNOWN

        viewModel.onAction(HabitListAction.OnHabitDragPast(water.id.value, run.id.value, true))
        viewModel.onAction(HabitListAction.OnHabitDragPast(water.id.value, run.id.value, false))
        viewModel.onAction(HabitListAction.OnHabitDrop(water.id.value))

        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun drop_storageFails_showsTheHabitWhereItWasAndSaysSo() = runTest {
        val viewModel = viewModel()
        habits.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(HabitListAction.OnHabitDragPast(water.id.value, run.id.value, true))
        viewModel.onAction(HabitListAction.OnHabitDrop(water.id.value))

        assertThat(viewModel.state.value.habits.map { it.id }).containsExactly(1L, 3L)
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(DataError.Local.DISK_FULL.toUiText())

        viewModel.onAction(HabitListAction.OnMessageShown)
        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun state_orderChangedElsewhereAfterAMove_followsTheStore() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(HabitListAction.OnMoveDownClick(water.id.value))
        assertThat(viewModel.state.value.habits.map { it.id }).containsExactly(3L, 1L)

        habits.habits.value = listOf(water, book, run)

        assertThat(viewModel.state.value.habits.map { it.id }).containsExactly(1L, 3L)
    }

    @Test
    fun moveUpAndDown_stepOnePlaceAndStopAtTheEnds() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(HabitListAction.OnMoveUpClick(water.id.value))
        assertThat(habits.habits.value).containsExactly(water, book, run)

        viewModel.onAction(HabitListAction.OnMoveUpClick(run.id.value))
        assertThat(habits.habits.value).containsExactly(run, water, book)

        viewModel.onAction(HabitListAction.OnMoveDownClick(run.id.value))
        assertThat(habits.habits.value).containsExactly(water, run, book)
    }

    @Test
    fun drop_archivedHabit_reordersTheArchivedOnesOnly() = runTest {
        val tea = habit(id = 4, name = "차 마시기", archived = true)
        habits.habits.value = listOf(book, water, run, tea)
        val viewModel = viewModel()

        viewModel.onAction(HabitListAction.OnHabitDragPast(tea.id.value, book.id.value, false))
        viewModel.onAction(HabitListAction.OnHabitDrop(tea.id.value))

        assertThat(viewModel.state.value.archived.map { it.id }).containsExactly(4L, 2L)
        assertThat(viewModel.state.value.habits.map { it.id }).containsExactly(1L, 3L)
    }

    private fun habit(
        id: Long,
        name: String,
        archived: Boolean = false,
        schedule: Schedule = Schedule.Daily,
    ) = Habit(
        id = HabitId(id),
        name = name,
        icon = HabitIcon.BAMBOO,
        schedule = schedule,
        dailyTarget = 1,
        reminderTimes = emptyList(),
        archived = archived,
        createdOn = LocalDate.of(2026, 12, 1),
    )
}

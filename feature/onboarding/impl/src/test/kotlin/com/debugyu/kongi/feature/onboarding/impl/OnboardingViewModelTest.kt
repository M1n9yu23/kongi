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

package com.debugyu.kongi.feature.onboarding.impl

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.usecase.CreateHabitUseCase
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.AdoptKongiUseCase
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

@OptIn(ExperimentalCoroutinesApi::class)
internal class OnboardingViewModelTest {

    private val clock = FakeAppClock(
        instant = Instant.parse("2026-12-12T01:00:00Z"),
        zone = ZoneId.of("Asia/Seoul"),
    )
    private val pets = FakePetRepository()
    private val habits = FakeHabitRepository()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): OnboardingViewModel {
        val viewModel = OnboardingViewModel(
            savedStateHandle = savedStateHandle,
            adoptKongi = AdoptKongiUseCase(pets, clock),
            createHabit = CreateHabitUseCase(habits, FakeHabitReminderScheduler(), clock),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    /** Types into a field the way the keyboard does, and lets snapshotFlow see it. */
    private fun type(field: TextFieldState, text: String) {
        field.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
    }

    @Test
    fun state_firstOpen_isAdoptPageWithNoErrors() = runTest {
        assertThat(viewModel().state.value).isEqualTo(OnboardingState())
    }

    @Test
    fun initialize_firstTime_fillsDefaultName() = runTest {
        val viewModel = viewModel()

        viewModel.initialize(defaultKongiName = "콩이")

        assertThat(viewModel.kongiName.text.toString()).isEqualTo("콩이")
    }

    @Test
    fun initialize_again_keepsWhatUserTyped() = runTest {
        val handle = SavedStateHandle()
        val first = viewModel(handle)
        first.initialize(defaultKongiName = "콩이")
        type(first.kongiName, "바오")

        first.initialize(defaultKongiName = "콩이")

        assertThat(first.kongiName.text.toString()).isEqualTo("바오")
    }

    @Test
    fun initialize_afterProcessDeath_doesNotRefill() = runTest {
        val handle = SavedStateHandle(mapOf("kongi_name_seeded" to true))
        val viewModel = viewModel(handle)

        viewModel.initialize(defaultKongiName = "콩이")

        assertThat(viewModel.kongiName.text.toString()).isEqualTo("")
    }

    @Test
    fun adopt_validName_adoptsTrimmedNameTodayAndShowsFirstHabitPage() = runTest {
        val viewModel = viewModel()
        type(viewModel.kongiName, "  바오 ")

        viewModel.onAction(OnboardingAction.OnAdoptClick)

        assertThat(pets.pet.value).isEqualTo(Pet(name = "바오", adoptedOn = TODAY))
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.FIRST_HABIT)
        assertThat(viewModel.state.value.isSaving).isFalse()
    }

    @Test
    fun adopt_blankName_showsErrorAndStaysOnPage() = runTest {
        val viewModel = viewModel()
        type(viewModel.kongiName, "   ")

        viewModel.onAction(OnboardingAction.OnAdoptClick)

        assertThat(pets.pet.value).isNull()
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.ADOPT_KONGI)
        assertThat(viewModel.state.value.kongiNameError)
            .isEqualTo(UiText.StringResource(R.string.onboarding_kongi_name_blank))
    }

    @Test
    fun adopt_errorThenNameEdited_hidesError() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(OnboardingAction.OnAdoptClick)

        type(viewModel.kongiName, "판")

        assertThat(viewModel.state.value.kongiNameError).isNull()
    }

    @Test
    fun adopt_diskFull_showsStorageMessageAndStaysOnPage() = runTest {
        pets.writeFailure = DataError.Local.DISK_FULL
        val viewModel = viewModel()
        type(viewModel.kongiName, "콩이")

        viewModel.onAction(OnboardingAction.OnAdoptClick)

        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.ADOPT_KONGI)
        assertThat(viewModel.state.value.kongiNameError).isEqualTo(
            UiText.StringResource(com.debugyu.kongi.core.presentation.R.string.error_disk_full),
        )
    }

    @Test
    fun adopt_failedThenRetried_succeedsAndClearsError() = runTest {
        pets.writeFailure = DataError.Local.UNKNOWN
        val viewModel = viewModel()
        type(viewModel.kongiName, "콩이")
        viewModel.onAction(OnboardingAction.OnAdoptClick)
        pets.writeFailure = null

        viewModel.onAction(OnboardingAction.OnAdoptClick)

        assertThat(viewModel.state.value.kongiNameError).isNull()
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.FIRST_HABIT)
    }

    @Test
    fun createHabit_validName_createsDailyHabitAndShowsRemindersPage() = runTest {
        val viewModel = viewModel(SavedStateHandle(mapOf("step" to OnboardingStep.FIRST_HABIT)))
        type(viewModel.habitName, "물 한 잔 마시기")

        viewModel.onAction(OnboardingAction.OnCreateHabitClick)

        val habit = habits.habits.value.single()
        assertThat(habit.name).isEqualTo("물 한 잔 마시기")
        assertThat(habit.icon).isEqualTo(HabitIcon.BAMBOO)
        assertThat(habit.schedule).isEqualTo(Schedule.Daily)
        assertThat(habit.dailyTarget).isEqualTo(1)
        assertThat(habit.reminderTimes).isEmpty()
        assertThat(habit.createdOn).isEqualTo(TODAY)
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.REMINDERS)
    }

    @Test
    fun createHabit_blankName_showsErrorAndCreatesNothing() = runTest {
        val viewModel = viewModel(SavedStateHandle(mapOf("step" to OnboardingStep.FIRST_HABIT)))

        viewModel.onAction(OnboardingAction.OnCreateHabitClick)

        assertThat(habits.habits.value).isEmpty()
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.FIRST_HABIT)
        assertThat(viewModel.state.value.habitNameError)
            .isEqualTo(UiText.StringResource(R.string.onboarding_habit_name_blank))
    }

    @Test
    fun createHabit_onAdoptPage_doesNothing() = runTest {
        val viewModel = viewModel()
        type(viewModel.habitName, "물 한 잔 마시기")

        viewModel.onAction(OnboardingAction.OnCreateHabitClick)

        assertThat(habits.habits.value).isEmpty()
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.ADOPT_KONGI)
    }

    @Test
    fun skipHabit_showsRemindersPageWithoutCreatingHabit() = runTest {
        val viewModel = viewModel(SavedStateHandle(mapOf("step" to OnboardingStep.FIRST_HABIT)))

        viewModel.onAction(OnboardingAction.OnSkipHabitClick)

        assertThat(habits.habits.value).isEmpty()
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.REMINDERS)
    }

    @Test
    fun adopt_afterProcessDeathOnLaterPage_doesNotAdoptAgain() = runTest {
        pets.pet.value = Pet(name = "콩이", adoptedOn = TODAY)
        val viewModel = viewModel(SavedStateHandle(mapOf("step" to OnboardingStep.FIRST_HABIT)))
        type(viewModel.kongiName, "다른 이름")

        viewModel.onAction(OnboardingAction.OnAdoptClick)

        assertThat(pets.pet.value?.name).isEqualTo("콩이")
        assertThat(viewModel.state.value.step).isEqualTo(OnboardingStep.FIRST_HABIT)
    }

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 12)
    }
}

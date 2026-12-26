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

package com.debugyu.kongi.feature.habitedit.impl

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.usecase.CreateHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.DeleteHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.SetHabitArchivedUseCase
import com.debugyu.kongi.domain.habit.usecase.UpdateHabitUseCase
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import com.debugyu.kongi.domain.settings.usecase.SetExactRemindersUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class HabitEditViewModelTest {

    private val clock = FakeAppClock(
        instant = Instant.parse("2026-12-13T01:00:00Z"),
        zone = ZoneId.of("Asia/Seoul"),
    )
    private val stored = Habit(
        id = HabitId(STORED_ID),
        name = "책 읽기",
        icon = HabitIcon.BOOK,
        schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
        dailyTarget = 2,
        reminderTimes = listOf(LocalTime.of(21, 0)),
        archived = false,
        createdOn = LocalDate.of(2026, 12, 1),
    )
    private val habits = FakeHabitRepository(initialHabits = listOf(stored))
    private val reminders = FakeHabitReminderScheduler()
    private val settings = FakeSettingsRepository()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(
        habitId: Long?,
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): HabitEditViewModel {
        val viewModel = HabitEditViewModel(
            habitId = habitId,
            savedStateHandle = savedStateHandle,
            observeHabit = ObserveHabitUseCase(habits),
            observeSettings = ObserveSettingsUseCase(settings),
            createHabit = CreateHabitUseCase(habits, reminders, clock),
            updateHabit = UpdateHabitUseCase(habits, reminders, clock),
            setHabitArchived = SetHabitArchivedUseCase(habits, reminders),
            deleteHabit = DeleteHabitUseCase(habits, reminders),
            setExactReminders = SetExactRemindersUseCase(settings),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        // Lets snapshotFlow see the name a stored habit filled in, as the next frame would.
        Snapshot.sendApplyNotifications()
        return viewModel
    }

    /** Types into the name field the way the keyboard does, and lets snapshotFlow see it. */
    private fun HabitEditViewModel.typeName(text: String) {
        name.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
    }

    private fun HabitEditViewModel.changeReminder(index: Int, time: LocalTime) {
        val id = state.value.reminderTimes[index].id
        onAction(HabitEditAction.OnReminderTimeChange(id, time))
    }

    private fun HabitEditViewModel.times(): List<LocalTime> =
        state.value.reminderTimes.map { it.time }

    private fun HabitEditViewModel.clearDays() {
        DayOfWeek.entries.forEach { onAction(HabitEditAction.OnDayClick(it)) }
    }

    @Test
    fun state_newHabit_showsDefaultForm() = runTest {
        val state = viewModel(habitId = null).state.value

        assertThat(state).isEqualTo(HabitEditState(isNew = true))
        assertThat(state.content).isEqualTo(HabitEditContent.FORM)
        assertThat(state.days).isEqualTo(DayOfWeek.entries.toSet())
        assertThat(state.dailyTarget).isEqualTo(1)
    }

    @Test
    fun save_newHabitEveryDay_createsDailyHabitAndFinishes() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("  물 마시기 ")
        viewModel.onAction(HabitEditAction.OnIconClick(HabitIcon.WATER))
        viewModel.onAction(HabitEditAction.OnTargetIncreaseClick)

        viewModel.onAction(HabitEditAction.OnSaveClick)

        val created = habits.habits.value.last()
        assertThat(created.name).isEqualTo("물 마시기")
        assertThat(created.icon).isEqualTo(HabitIcon.WATER)
        assertThat(created.schedule).isEqualTo(Schedule.Daily)
        assertThat(created.dailyTarget).isEqualTo(2)
        assertThat(created.reminderTimes).isEmpty()
        assertThat(created.createdOn).isEqualTo(clock.today())
        assertThat(viewModel.state.value.isFinished).isTrue()
    }

    @Test
    fun save_someDaysPicked_createsWeeklyHabit() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("달리기")
        viewModel.clearDays()
        viewModel.onAction(HabitEditAction.OnDayClick(DayOfWeek.TUESDAY))
        viewModel.onAction(HabitEditAction.OnDayClick(DayOfWeek.SATURDAY))

        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(habits.habits.value.last().schedule)
            .isEqualTo(Schedule.Weekly(setOf(DayOfWeek.TUESDAY, DayOfWeek.SATURDAY)))
    }

    @Test
    fun save_timesPerWeek_createsItWithoutTheDays() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("헬스장 가기")
        viewModel.clearDays()
        viewModel.onAction(HabitEditAction.OnRepeatClick(HabitRepeat.TIMES_PER_WEEK))
        viewModel.onAction(HabitEditAction.OnTimesPerWeekChange(4))

        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(habits.habits.value.last().schedule).isEqualTo(Schedule.TimesPerWeek(4))
    }

    @Test
    fun timesPerWeek_outOfRange_staysWithinTheWeek() = runTest {
        val viewModel = viewModel(habitId = null)

        viewModel.onAction(HabitEditAction.OnTimesPerWeekChange(0))
        assertThat(viewModel.state.value.timesPerWeek).isEqualTo(1)

        viewModel.onAction(HabitEditAction.OnTimesPerWeekChange(8))
        assertThat(viewModel.state.value.timesPerWeek).isEqualTo(7)
    }

    @Test
    fun repeat_switchedAndBack_keepsBothValuesAndIsNoChange() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnRepeatClick(HabitRepeat.TIMES_PER_WEEK))
        viewModel.onAction(HabitEditAction.OnTimesPerWeekChange(5))
        assertThat(viewModel.state.value.hasUnsavedChanges).isTrue()

        viewModel.onAction(HabitEditAction.OnRepeatClick(HabitRepeat.ON_DAYS))
        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()
        assertThat(viewModel.state.value.days)
            .isEqualTo(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
        assertThat(viewModel.state.value.timesPerWeek).isEqualTo(5)
    }

    @Test
    fun edit_storedTimesPerWeek_fillsTheFormAndSurvivesProcessDeath() = runTest {
        habits.habits.value = listOf(stored.copy(schedule = Schedule.TimesPerWeek(2)))
        val handle = SavedStateHandle()
        val viewModel = viewModel(STORED_ID, handle)

        assertThat(viewModel.state.value.repeat).isEqualTo(HabitRepeat.TIMES_PER_WEEK)
        assertThat(viewModel.state.value.timesPerWeek).isEqualTo(2)
        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()

        viewModel.onAction(HabitEditAction.OnTimesPerWeekChange(6))

        assertThat(viewModel(STORED_ID, handle).state.value.timesPerWeek).isEqualTo(6)
    }

    @Test
    fun save_blankName_showsErrorUnderNameUntilEdited() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("   ")

        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(viewModel.state.value.nameError)
            .isEqualTo(UiText.StringResource(R.string.habit_edit_name_blank))
        assertThat(viewModel.state.value.isFinished).isFalse()
        assertThat(habits.habits.value).containsExactly(stored)

        viewModel.typeName("물")

        assertThat(viewModel.state.value.nameError).isNull()
    }

    @Test
    fun save_noDayPicked_showsErrorUnderDaysUntilOneIsPicked() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("물")
        viewModel.clearDays()

        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(viewModel.state.value.daysError)
            .isEqualTo(UiText.StringResource(R.string.habit_edit_days_none))
        assertThat(viewModel.state.value.nameError).isNull()

        viewModel.onAction(HabitEditAction.OnDayClick(DayOfWeek.MONDAY))

        assertThat(viewModel.state.value.daysError).isNull()
    }

    @Test
    fun save_diskFull_showsMessageAndStaysOpen() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("물")
        habits.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(DataError.Local.DISK_FULL.toUiText())
        assertThat(viewModel.state.value.isFinished).isFalse()
        assertThat(viewModel.state.value.isSaving).isFalse()

        viewModel.onAction(HabitEditAction.OnMessageShown)

        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun dailyTarget_atEitherEnd_staysInRange() = runTest {
        val viewModel = viewModel(habitId = null)

        viewModel.onAction(HabitEditAction.OnTargetDecreaseClick)

        assertThat(viewModel.state.value.dailyTarget).isEqualTo(Habit.DAILY_TARGETS.first)
        assertThat(viewModel.state.value.canDecreaseTarget).isFalse()

        repeat(Habit.DAILY_TARGETS.last + 2) {
            viewModel.onAction(HabitEditAction.OnTargetIncreaseClick)
        }

        assertThat(viewModel.state.value.dailyTarget).isEqualTo(Habit.DAILY_TARGETS.last)
        assertThat(viewModel.state.value.canIncreaseTarget).isFalse()
    }

    @Test
    fun dailyTarget_typed_isSavedWithTheHabit() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnTargetChange(Habit.DAILY_TARGETS.last))
        assertThat(viewModel.state.value.hasUnsavedChanges).isTrue()
        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(habits.habits.value.single { it.id == HabitId(STORED_ID) }.dailyTarget)
            .isEqualTo(Habit.DAILY_TARGETS.last)
    }

    @Test
    fun dailyTarget_typedOutsideTheRange_staysInRange() = runTest {
        val viewModel = viewModel(habitId = null)

        viewModel.onAction(HabitEditAction.OnTargetChange(Habit.DAILY_TARGETS.last + 1))

        assertThat(viewModel.state.value.dailyTarget).isEqualTo(Habit.DAILY_TARGETS.last)
    }

    @Test
    fun state_storedHabit_fillsFormFromIt() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        val state = viewModel.state.value
        assertThat(state.isNew).isFalse()
        assertThat(state.content).isEqualTo(HabitEditContent.FORM)
        assertThat(viewModel.name.text.toString()).isEqualTo("책 읽기")
        assertThat(state.icon).isEqualTo(HabitIcon.BOOK)
        assertThat(state.days).isEqualTo(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
        assertThat(state.dailyTarget).isEqualTo(2)
        assertThat(state.isArchived).isFalse()
    }

    @Test
    fun state_storedHabitChangesAfterFilling_keepsWhatUserTyped() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        viewModel.typeName("책 열 쪽 읽기")

        habits.habits.update { list -> list.map { it.copy(name = "워치에서 바꾼 이름") } }

        assertThat(viewModel.name.text.toString()).isEqualTo("책 열 쪽 읽기")
    }

    @Test
    fun state_restoredAfterProcessDeath_keepsRestoredForm() = runTest {
        val handle = SavedStateHandle(
            mapOf(
                "seeded" to true,
                "icon" to HabitIcon.MOON.name,
                "days" to intArrayOf(DayOfWeek.SUNDAY.value),
                "daily_target" to 5,
            ),
        )

        val state = viewModel(habitId = STORED_ID, savedStateHandle = handle).state.value

        assertThat(state.icon).isEqualTo(HabitIcon.MOON)
        assertThat(state.days).isEqualTo(setOf(DayOfWeek.SUNDAY))
        assertThat(state.dailyTarget).isEqualTo(5)
    }

    @Test
    fun save_storedHabit_updatesItAndKeepsReminderTime() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        viewModel.typeName("책 열 쪽 읽기")
        viewModel.onAction(HabitEditAction.OnDayClick(DayOfWeek.WEDNESDAY))

        viewModel.onAction(HabitEditAction.OnSaveClick)

        val updated = habits.habits.value.single()
        assertThat(updated.name).isEqualTo("책 열 쪽 읽기")
        assertThat(updated.schedule).isEqualTo(
            Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)),
        )
        assertThat(updated.reminderTimes).containsExactly(LocalTime.of(21, 0))
        assertThat(updated.createdOn).isEqualTo(stored.createdOn)
        assertThat(viewModel.state.value.isFinished).isTrue()
    }

    @Test
    fun state_habitNotStored_showsMissing() = runTest {
        val state = viewModel(habitId = MISSING_ID).state.value

        assertThat(state.content).isEqualTo(HabitEditContent.MISSING)
    }

    @Test
    fun state_habitDeletedElsewhereWhileOpen_showsMissing() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        habits.habits.value = emptyList()

        assertThat(viewModel.state.value.content).isEqualTo(HabitEditContent.MISSING)
    }

    @Test
    fun delete_confirmed_deletesHabitAndFinishesWithoutShowingMissing() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnDeleteClick)

        assertThat(viewModel.state.value.isConfirmingDelete).isTrue()
        assertThat(habits.habits.value).containsExactly(stored)

        viewModel.onAction(HabitEditAction.OnDeleteConfirm)

        assertThat(habits.habits.value).isEmpty()
        assertThat(viewModel.state.value.isConfirmingDelete).isFalse()
        assertThat(viewModel.state.value.isFinished).isTrue()
        assertThat(viewModel.state.value.isDeleted).isTrue()
        assertThat(viewModel.state.value.content).isEqualTo(HabitEditContent.FORM)
    }

    @Test
    fun delete_dismissed_keepsHabit() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        viewModel.onAction(HabitEditAction.OnDeleteClick)

        viewModel.onAction(HabitEditAction.OnDeleteDismiss)

        assertThat(viewModel.state.value.isConfirmingDelete).isFalse()
        assertThat(habits.habits.value).containsExactly(stored)
        assertThat(viewModel.state.value.isFinished).isFalse()
    }

    @Test
    fun delete_storageFails_showsMessageAndKeepsHabit() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        habits.writeFailure = DataError.Local.UNKNOWN
        viewModel.onAction(HabitEditAction.OnDeleteClick)

        viewModel.onAction(HabitEditAction.OnDeleteConfirm)

        assertThat(viewModel.state.value.userMessage).isNotNull()
        assertThat(viewModel.state.value.isFinished).isFalse()
        assertThat(habits.habits.value).containsExactly(stored)
    }

    @Test
    fun archive_activeHabit_archivesAndFinishes() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnArchiveClick)

        assertThat(habits.habits.value.single().archived).isTrue()
        assertThat(viewModel.state.value.isFinished).isTrue()
        assertThat(viewModel.state.value.isDeleted).isFalse()
    }

    @Test
    fun archive_archivedHabit_bringsItBackAndStaysOpen() = runTest {
        habits.habits.value = listOf(stored.copy(archived = true))
        val viewModel = viewModel(habitId = STORED_ID)
        assertThat(viewModel.state.value.isArchived).isTrue()

        viewModel.onAction(HabitEditAction.OnArchiveClick)

        assertThat(habits.habits.value.single().archived).isFalse()
        assertThat(viewModel.state.value.isArchived).isFalse()
        assertThat(viewModel.state.value.isFinished).isFalse()
    }

    @Test
    fun state_storedHabitWithReminders_showsTheirTimes() = runTest {
        val times = listOf(LocalTime.of(7, 3), LocalTime.of(21, 0))
        habits.habits.update { list -> list.map { it.copy(reminderTimes = times) } }

        val state = viewModel(habitId = STORED_ID).state.value

        assertThat(state.hasReminder).isTrue()
        assertThat(state.reminderTimes.map { it.time }).isEqualTo(times)
        assertThat(state.hasUnsavedChanges).isFalse()
    }

    @Test
    fun save_remindersTypedAndAdded_storesThemInOrder() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("물 마시기")
        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))
        viewModel.changeReminder(index = 0, LocalTime.of(21, 7))
        viewModel.onAction(HabitEditAction.OnReminderAddClick)
        viewModel.changeReminder(index = 1, LocalTime.of(8, 5))

        viewModel.onAction(HabitEditAction.OnSaveClick)

        val created = habits.habits.value.last()
        val expected = listOf(LocalTime.of(8, 5), LocalTime.of(21, 7))
        assertThat(created.reminderTimes).isEqualTo(expected)
        assertThat(reminders.scheduled[created.id]).isEqualTo(expected)
    }

    @Test
    fun save_reminderTurnedOff_removesIt() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = false))
        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(habits.habits.value.single().reminderTimes).isEmpty()
    }

    @Test
    fun reminderChange_offThenOn_bringsTheTimeBack() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = false))
        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))

        assertThat(viewModel.times()).containsExactly(LocalTime.of(21, 0))
    }

    @Test
    fun reminderAdd_lateEvening_isAnHourLaterAcrossMidnight() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        viewModel.changeReminder(index = 0, LocalTime.of(23, 40))

        viewModel.onAction(HabitEditAction.OnReminderAddClick)

        assertThat(viewModel.times()).containsExactly(LocalTime.of(23, 40), LocalTime.of(0, 40))
    }

    @Test
    fun reminderRemove_oneOfThree_keepsTheOthersAndTheirIds() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        repeat(2) { viewModel.onAction(HabitEditAction.OnReminderAddClick) }
        val before = viewModel.state.value.reminderTimes

        viewModel.onAction(HabitEditAction.OnReminderRemoveClick(before[1].id))

        assertThat(viewModel.state.value.reminderTimes).containsExactly(before[0], before[2])
        viewModel.onAction(HabitEditAction.OnReminderAddClick)
        assertThat(viewModel.state.value.reminderTimes.map { it.id }.toSet()).hasSize(3)
    }

    @Test
    fun reminderRemove_theLastOne_turnsRemindersOffAndRemembersIt() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnReminderRemoveClick(id = 0))
        assertThat(viewModel.state.value.hasReminder).isFalse()
        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))

        assertThat(viewModel.times()).containsExactly(LocalTime.of(21, 0))
    }

    @Test
    fun reminder_survivesProcessDeath() = runTest {
        val handle = SavedStateHandle()
        val before = viewModel(habitId = null, savedStateHandle = handle)
        before.onAction(HabitEditAction.OnReminderChange(enabled = true))
        before.changeReminder(index = 0, LocalTime.of(23, 59))
        before.onAction(HabitEditAction.OnReminderAddClick)

        val restored = viewModel(habitId = null, savedStateHandle = handle)

        assertThat(restored.state.value.hasReminder).isTrue()
        assertThat(restored.state.value.reminderTimes)
            .isEqualTo(before.state.value.reminderTimes)
    }

    @Test
    fun reminderChange_onWithoutPermission_asks() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.onAction(HabitEditAction.OnPermissionRechecked(PermissionState.NOT_DETERMINED))

        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))

        assertThat(viewModel.state.value.isPermissionRequestPending).isTrue()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isTrue()
    }

    @Test
    fun reminderChange_onWithPermission_doesNotAsk() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.onAction(HabitEditAction.OnPermissionRechecked(PermissionState.GRANTED))

        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))

        assertThat(viewModel.state.value.isPermissionRequestPending).isFalse()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isFalse()
    }

    @Test
    fun reminderChange_onPermanentlyDenied_showsTheNoticeWithoutAsking() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.onAction(HabitEditAction.OnPermissionResult(PermissionState.PERMANENTLY_DENIED))

        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))

        assertThat(viewModel.state.value.isPermissionRequestPending).isFalse()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isTrue()
    }

    @Test
    fun permissionRequest_launchedAndAnswered_clearsTheFlags() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.onAction(HabitEditAction.OnPermissionRechecked(PermissionState.DENIED))
        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))

        viewModel.onAction(HabitEditAction.OnPermissionRequestLaunched)
        assertThat(viewModel.state.value.isRequestingPermission).isTrue()
        viewModel.onAction(HabitEditAction.OnPermissionResult(PermissionState.GRANTED))

        assertThat(viewModel.state.value.isPermissionRequestPending).isFalse()
        assertThat(viewModel.state.value.isRequestingPermission).isFalse()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isFalse()
    }

    @Test
    fun state_remindersOffInSettings_saysSo() = runTest {
        settings.settings.value = AppSettings(remindersEnabled = false)

        assertThat(viewModel(habitId = STORED_ID).state.value.areRemindersSwitchedOff).isTrue()
    }

    @Test
    fun punctuality_followsTheSettingsAndTheDevice() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        assertThat(viewModel.state.value.reminderPunctuality)
            .isEqualTo(ReminderPunctuality.APPROXIMATE)

        viewModel.onAction(HabitEditAction.OnAskExactRemindersClick)
        assertThat(settings.settings.value.exactReminders).isTrue()
        assertThat(viewModel.state.value.reminderPunctuality).isNull()

        viewModel.onAction(HabitEditAction.OnExactAlarmsRechecked(allowed = false))
        assertThat(viewModel.state.value.reminderPunctuality)
            .isEqualTo(ReminderPunctuality.EXACT_NOT_ALLOWED)

        viewModel.onAction(HabitEditAction.OnExactAlarmsRechecked(allowed = true))
        assertThat(viewModel.state.value.reminderPunctuality).isEqualTo(ReminderPunctuality.EXACT)
    }

    @Test
    fun punctuality_remindersCannotArrive_saysNothing() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnPermissionRechecked(PermissionState.DENIED))
        assertThat(viewModel.state.value.reminderPunctuality).isNull()

        viewModel.onAction(HabitEditAction.OnPermissionRechecked(PermissionState.GRANTED))
        settings.settings.value = AppSettings(remindersEnabled = false)
        assertThat(viewModel.state.value.reminderPunctuality).isNull()
    }

    @Test
    fun askExactReminders_storageFailure_saysSoAndStaysApproximate() = runTest {
        settings.writeFailure = DataError.Local.DISK_FULL
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnAskExactRemindersClick)

        assertThat(viewModel.state.value.userMessage).isNotNull()
        assertThat(viewModel.state.value.reminderPunctuality)
            .isEqualTo(ReminderPunctuality.APPROXIMATE)
    }

    @Test
    fun unsavedChanges_newHabitUntouched_none() = runTest {
        assertThat(viewModel(habitId = null).state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_newHabitNameTyped_some() = runTest {
        val viewModel = viewModel(habitId = null)

        viewModel.typeName("물 마시기")

        assertThat(viewModel.state.value.hasUnsavedChanges).isTrue()
    }

    @Test
    fun unsavedChanges_newHabitOnlySpacesTyped_none() = runTest {
        val viewModel = viewModel(habitId = null)

        viewModel.typeName("   ")

        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_reminderTimeMovedWhileOff_none() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = true))
        viewModel.changeReminder(index = 0, LocalTime.of(10, 0))
        assertThat(viewModel.state.value.hasUnsavedChanges).isTrue()

        viewModel.onAction(HabitEditAction.OnReminderChange(enabled = false))

        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_storedHabitJustFilled_none() = runTest {
        assertThat(viewModel(habitId = STORED_ID).state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_storedHabitDayChangedThenChangedBack_followsTheForm() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnDayClick(DayOfWeek.WEDNESDAY))
        assertThat(viewModel.state.value.hasUnsavedChanges).isTrue()
        viewModel.onAction(HabitEditAction.OnDayClick(DayOfWeek.WEDNESDAY))

        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_storedReminderTimeMoved_some() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.changeReminder(index = 0, LocalTime.of(21, 1))

        assertThat(viewModel.state.value.hasUnsavedChanges).isTrue()
    }

    @Test
    fun unsavedChanges_reminderAddedTwiceAtTheSameTime_none() = runTest {
        // Saving keeps a time once, so the form would store what is stored already.
        val viewModel = viewModel(habitId = STORED_ID)

        viewModel.onAction(HabitEditAction.OnReminderAddClick)
        viewModel.changeReminder(index = 1, LocalTime.of(21, 0))

        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_storedEveryDayHabit_none() = runTest {
        habits.habits.update { list -> list.map { it.copy(schedule = Schedule.Daily) } }

        assertThat(viewModel(habitId = STORED_ID).state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_habitNotStored_none() = runTest {
        assertThat(viewModel(habitId = MISSING_ID).state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun unsavedChanges_afterSaving_none() = runTest {
        val viewModel = viewModel(habitId = null)
        viewModel.typeName("물 마시기")

        viewModel.onAction(HabitEditAction.OnSaveClick)

        assertThat(viewModel.state.value.isFinished).isTrue()
        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun back_withChanges_asksThenDismissKeepsTheForm() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        viewModel.typeName("책 열 쪽 읽기")

        viewModel.onAction(HabitEditAction.OnBackClick)
        assertThat(viewModel.state.value.isConfirmingDiscard).isTrue()
        viewModel.onAction(HabitEditAction.OnDiscardDismiss)

        assertThat(viewModel.state.value.isConfirmingDiscard).isFalse()
        assertThat(viewModel.name.text.toString()).isEqualTo("책 열 쪽 읽기")
        assertThat(habits.habits.value.single().name).isEqualTo("책 읽기")
    }

    @Test
    fun back_confirmed_closesTheQuestionWithoutSaving() = runTest {
        val viewModel = viewModel(habitId = STORED_ID)
        viewModel.typeName("책 열 쪽 읽기")
        viewModel.onAction(HabitEditAction.OnBackClick)

        viewModel.onAction(HabitEditAction.OnDiscardConfirm)

        assertThat(viewModel.state.value.isConfirmingDiscard).isFalse()
        assertThat(habits.habits.value.single().name).isEqualTo("책 읽기")
    }

    @Test
    fun back_questionOpen_survivesProcessDeath() = runTest {
        val handle = SavedStateHandle()
        viewModel(habitId = null, savedStateHandle = handle).onAction(HabitEditAction.OnBackClick)

        val restored = viewModel(habitId = null, savedStateHandle = handle)

        assertThat(restored.state.value.isConfirmingDiscard).isTrue()
    }

    private companion object {
        const val STORED_ID = 7L
        const val MISSING_ID = 99L
    }
}

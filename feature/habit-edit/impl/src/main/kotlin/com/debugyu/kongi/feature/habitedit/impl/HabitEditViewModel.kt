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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.permissions.mergeRechecked
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.usecase.CreateHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.DeleteHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.SetHabitArchivedUseCase
import com.debugyu.kongi.domain.habit.usecase.UpdateHabitUseCase
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import com.debugyu.kongi.domain.settings.usecase.SetExactRemindersUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * Runs the habit form: makes a new habit when [habitId] is null, and otherwise edits, archives or
 * deletes the habit with that id.
 *
 * An edited habit fills the form once, when it first loads; later changes to the stored habit, say
 * from the watch, do not overwrite what the user is typing. The whole form survives process death
 * through the [SavedStateHandle]. Every change is checked by the use cases: a failure on the name
 * or the days shows under that field until the field changes, and any other failure in a
 * snackbar.
 *
 * Reminders need the notification permission. Turning them on asks for it unless only the system
 * settings can give it, and while it is missing the form says so. The reminders are saved either
 * way, and start arriving once notifications are allowed. The form also says when the settings
 * have turned every reminder off, and how close to their times they come. Asking for the exact
 * minute changes the settings at once, for every habit, whether or not the form is saved.
 *
 * Archiving applies at once and closes the form without saving other edits. Deleting asks first,
 * and so does leaving while the form differs from what is saved: the defaults for a new habit, or
 * the stored habit once it has filled the form.
 */
@OptIn(SavedStateHandleSaveableApi::class)
@HiltViewModel(assistedFactory = HabitEditViewModel.Factory::class)
internal class HabitEditViewModel @AssistedInject constructor(
    @Assisted private val habitId: Long?,
    private val savedStateHandle: SavedStateHandle,
    observeHabit: ObserveHabitUseCase,
    observeSettings: ObserveSettingsUseCase,
    private val createHabit: CreateHabitUseCase,
    private val updateHabit: UpdateHabitUseCase,
    private val setHabitArchived: SetHabitArchivedUseCase,
    private val deleteHabit: DeleteHabitUseCase,
    private val setExactReminders: SetExactRemindersUseCase,
) : ViewModel() {

    val name: TextFieldState =
        savedStateHandle.saveable(KEY_NAME, saver = TextFieldState.Saver) { TextFieldState() }

    private val icon = savedStateHandle.getStateFlow(KEY_ICON, HabitIcon.BAMBOO.name)
    private val repeat = savedStateHandle.getStateFlow(KEY_REPEAT, HabitRepeat.ON_DAYS.name)
    private val days = savedStateHandle.getStateFlow(KEY_DAYS, EVERY_DAY)
    private val timesPerWeek =
        savedStateHandle.getStateFlow(KEY_TIMES_PER_WEEK, HabitEditState.DEFAULT_TIMES_PER_WEEK)
    private val dailyTarget = savedStateHandle.getStateFlow(KEY_TARGET, Habit.DAILY_TARGETS.first)
    private val isSeeded = savedStateHandle.getStateFlow(KEY_SEEDED, false)
    private val isConfirmingDelete = savedStateHandle.getStateFlow(KEY_CONFIRMING_DELETE, false)
    private val isConfirmingDiscard = savedStateHandle.getStateFlow(KEY_CONFIRMING_DISCARD, false)
    private val hasReminder = savedStateHandle.getStateFlow(KEY_HAS_REMINDER, false)
    private val reminderTimes = savedStateHandle.getStateFlow(
        KEY_REMINDER_TIMES,
        listOf(HabitEditState.DEFAULT_REMINDER).toArray(),
    )
    private val permission = MutableStateFlow(ReminderPermissions())
    private val form = MutableStateFlow(Form())

    /** The stored habit, which archiving needs to know whether to archive or bring back. */
    private val storedHabit = MutableStateFlow<Habit?>(null)

    private val stored: Flow<Stored> = if (habitId == null) {
        flowOf(Stored.New)
    } else {
        observeHabit(HabitId(habitId))
            .map { habit -> if (habit == null) Stored.Missing else Stored.Found(habit) }
            .onEach { stored ->
                storedHabit.value = (stored as? Stored.Found)?.habit
                if (stored is Stored.Found) seedOnce(stored.habit)
            }
            .onStart { emit(Stored.Loading) }
            .catch { e ->
                Timber.e(e, "편집할 습관을 불러오지 못했어요 (habitId=%d)", habitId)
                emit(Stored.Failed)
            }
    }

    private val dialogs: Flow<Dialogs> =
        combine(isConfirmingDelete, isConfirmingDiscard) { delete, discard ->
            Dialogs(isConfirmingDelete = delete, isConfirmingDiscard = discard)
        }

    private val repetition: Flow<Repetition> =
        combine(repeat, days, timesPerWeek) { repeat, days, times ->
            Repetition(HabitRepeat.valueOf(repeat), days.toDays(), times)
        }

    private val fields: Flow<Fields> = combine(
        icon,
        repetition,
        dailyTarget,
        isSeeded,
        dialogs,
    ) { icon, repetition, target, seeded, dialogs ->
        Fields(HabitIcon.valueOf(icon), repetition, target, seeded, dialogs)
    }

    private val reminder: Flow<Reminder> = combine(
        hasReminder,
        reminderTimes,
        observeSettings().catch { e ->
            Timber.e(e, "리마인더 설정을 읽지 못해서 켜진 것으로 봐요")
            emit(AppSettings())
        },
        permission,
    ) { hasReminder, times, settings, permission ->
        Reminder(hasReminder, times.toReminders(), settings, permission)
    }

    val state: StateFlow<HabitEditState> = combine(
        stored,
        fields,
        reminder,
        form,
        snapshotFlow { name.text.toString() },
    ) { stored, fields, reminder, form, nameText ->
        HabitEditState(
            isNew = habitId == null,
            content = contentFor(stored, fields.isSeeded, form),
            icon = fields.icon,
            repeat = fields.repetition.repeat,
            days = fields.repetition.days,
            timesPerWeek = fields.repetition.timesPerWeek,
            dailyTarget = fields.dailyTarget,
            hasReminder = reminder.isOn,
            reminderTimes = reminder.times,
            areRemindersSwitchedOff = !reminder.settings.remindersEnabled,
            wantsExactReminders = reminder.settings.exactReminders,
            areExactAlarmsAllowed = reminder.permission.areExactAlarmsAllowed,
            notificationPermission = reminder.permission.state,
            isPermissionRequestPending = reminder.permission.isRequestPending,
            isRequestingPermission = reminder.permission.isRequesting,
            isArchived = (stored as? Stored.Found)?.habit?.archived == true,
            isSaving = form.isSaving,
            nameError = form.nameError?.messageFor(nameText),
            daysError = form.daysError?.messageFor(fields.repetition.days),
            isConfirmingDelete = fields.dialogs.isConfirmingDelete,
            hasUnsavedChanges = !form.isFinished &&
                savedValues(fields.isSeeded)?.let { saved ->
                    saved != FormValues(nameText, fields, reminder)
                } == true,
            isConfirmingDiscard = fields.dialogs.isConfirmingDiscard,
            isFinished = form.isFinished,
            isDeleted = form.isDeleted,
            userMessage = form.userMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HabitEditState(isNew = habitId == null),
    )

    fun onAction(action: HabitEditAction) {
        when (action) {
            is HabitEditAction.OnIconClick -> savedStateHandle[KEY_ICON] = action.icon.name

            is HabitEditAction.OnDayClick -> toggleDay(action.day)

            is HabitEditAction.OnRepeatClick -> savedStateHandle[KEY_REPEAT] = action.repeat.name

            is HabitEditAction.OnTimesPerWeekChange ->
                savedStateHandle[KEY_TIMES_PER_WEEK] =
                    action.times.coerceIn(Schedule.TimesPerWeek.TIMES)

            HabitEditAction.OnTargetDecreaseClick -> changeTarget(dailyTarget.value - 1)

            HabitEditAction.OnTargetIncreaseClick -> changeTarget(dailyTarget.value + 1)

            is HabitEditAction.OnTargetChange -> changeTarget(action.target)

            is HabitEditAction.OnReminderChange -> {
                savedStateHandle[KEY_HAS_REMINDER] = action.enabled
                if (action.enabled) askForPermission()
            }

            is HabitEditAction.OnReminderTimeChange -> changeReminders { reminders ->
                reminders.map { if (it.id == action.id) it.copy(time = action.time) else it }
            }

            HabitEditAction.OnReminderAddClick -> changeReminders { reminders ->
                reminders + ReminderTime(
                    id = reminders.maxOf { it.id } + 1,
                    time = reminders.last().time.plusHours(1),
                )
            }

            is HabitEditAction.OnReminderRemoveClick -> removeReminder(action.id)

            HabitEditAction.OnAskExactRemindersClick -> askForExactReminders()

            is HabitEditAction.OnExactAlarmsRechecked -> permission.update {
                it.copy(areExactAlarmsAllowed = action.allowed)
            }

            HabitEditAction.OnAllowNotificationsClick -> askForPermission()

            HabitEditAction.OnPermissionRequestLaunched -> permission.update {
                it.copy(isRequestPending = false, isRequesting = true)
            }

            is HabitEditAction.OnPermissionResult -> {
                Timber.i("알림 권한 요청 결과: %s", action.state)
                permission.update { it.copy(state = action.state, isRequesting = false) }
            }

            is HabitEditAction.OnPermissionRechecked -> permission.update {
                it.copy(
                    state = it.state?.mergeRechecked(action.state) ?: action.state,
                    isRequesting = false,
                )
            }

            HabitEditAction.OnSaveClick -> save()

            HabitEditAction.OnArchiveClick -> toggleArchived()

            HabitEditAction.OnDeleteClick -> savedStateHandle[KEY_CONFIRMING_DELETE] = true

            HabitEditAction.OnDeleteConfirm -> delete()

            HabitEditAction.OnDeleteDismiss -> savedStateHandle[KEY_CONFIRMING_DELETE] = false

            HabitEditAction.OnBackClick -> savedStateHandle[KEY_CONFIRMING_DISCARD] = true

            HabitEditAction.OnDiscardConfirm,
            HabitEditAction.OnDiscardDismiss,
            -> savedStateHandle[KEY_CONFIRMING_DISCARD] = false

            HabitEditAction.OnMessageShown -> form.update { it.copy(userMessage = null) }

            HabitEditAction.OnOpenNotificationSettingsClick,
            HabitEditAction.OnOpenExactAlarmSettingsClick,
            -> Unit
        }
    }

    /**
     * Fills the form from the stored habit the first time it loads. The flag lives in the handle
     * beside the form, so a form restored after process death keeps what the user typed.
     */
    private fun seedOnce(habit: Habit) {
        if (isSeeded.value) return
        name.setTextAndPlaceCursorAtEnd(habit.name)
        savedStateHandle[KEY_ICON] = habit.icon.name
        when (val schedule = habit.schedule) {
            Schedule.Daily -> Unit

            is Schedule.Weekly -> savedStateHandle[KEY_DAYS] = schedule.days.toArray()

            is Schedule.TimesPerWeek -> {
                savedStateHandle[KEY_REPEAT] = HabitRepeat.TIMES_PER_WEEK.name
                savedStateHandle[KEY_TIMES_PER_WEEK] = schedule.times
            }
        }
        savedStateHandle[KEY_TARGET] = habit.dailyTarget
        if (habit.reminderTimes.isNotEmpty()) {
            savedStateHandle[KEY_REMINDER_TIMES] = habit.reminderTimes
                .mapIndexed { index, time -> ReminderTime(id = index, time) }
                .toArray()
        }
        savedStateHandle[KEY_HAS_REMINDER] = habit.reminderTimes.isNotEmpty()
        savedStateHandle[KEY_SEEDED] = true
    }

    private fun toggleDay(day: DayOfWeek) {
        val current = days.value.toDays()
        savedStateHandle[KEY_DAYS] =
            (if (day in current) current - day else current + day).toArray()
    }

    private fun changeTarget(target: Int) {
        savedStateHandle[KEY_TARGET] = target.coerceIn(Habit.DAILY_TARGETS)
    }

    private fun changeReminders(change: (List<ReminderTime>) -> List<ReminderTime>) {
        savedStateHandle[KEY_REMINDER_TIMES] = change(reminderTimes.value.toReminders()).toArray()
    }

    /** Removing the last reminder turns them off instead, so turning them on brings it back. */
    private fun removeReminder(id: Int) {
        if (reminderTimes.value.size == 1) {
            savedStateHandle[KEY_HAS_REMINDER] = false
        } else {
            changeReminders { reminders -> reminders.filterNot { it.id == id } }
        }
    }

    private fun askForExactReminders() {
        viewModelScope.launch {
            setExactReminders(true).onFailure { error ->
                Timber.w("제시간에 받기 설정을 저장하지 못했어요 (오류=%s)", error)
                form.update { it.copy(userMessage = DataError.Local.UNKNOWN.toUiText()) }
            }
        }
    }

    /**
     * Has the Root ask for the permission, unless it is granted, only the system settings can
     * give it, or a request is already on its way.
     */
    private fun askForPermission() {
        val current = permission.value
        val askable = when (current.state) {
            PermissionState.GRANTED, PermissionState.PERMANENTLY_DENIED -> false
            PermissionState.DENIED, PermissionState.NOT_DETERMINED, null -> true
        }
        if (!askable || current.isRequestPending || current.isRequesting) return
        permission.update { it.copy(isRequestPending = true) }
    }

    private fun save() {
        if (form.value.isBusy) return
        val nameText = name.text.toString()
        val chosenDays = days.value.toDays()
        val repetition =
            Repetition(HabitRepeat.valueOf(repeat.value), chosenDays, timesPerWeek.value)
        val draft = HabitDraft(
            name = nameText,
            icon = HabitIcon.valueOf(icon.value),
            schedule = repetition.toSchedule(),
            dailyTarget = dailyTarget.value,
            reminderTimes = if (hasReminder.value) {
                reminderTimes.value.toReminders().map { it.time }
            } else {
                emptyList()
            },
        )
        form.update { it.copy(isSaving = true, nameError = null, daysError = null) }
        viewModelScope.launch {
            val result = if (habitId == null) {
                createHabit(draft)
            } else {
                updateHabit(HabitId(habitId), draft)
            }
            result
                .onSuccess { habit ->
                    Timber.i("습관을 저장했어요 (habitId=%d)", habit.id.value)
                    form.update { it.copy(isFinished = true) }
                }
                .onFailure { error ->
                    Timber.w("습관을 저장하지 못했어요 (%s)", error)
                    form.update { it.withFailure(error, nameText, chosenDays) }
                }
            form.update { it.copy(isSaving = false) }
        }
    }

    private fun toggleArchived() {
        val id = habitId ?: return
        val habit = storedHabit.value ?: return
        if (form.value.isBusy) return
        val archive = !habit.archived
        form.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            setHabitArchived(HabitId(id), archive)
                .onSuccess {
                    if (archive) {
                        Timber.i("습관을 보관했어요 (habitId=%d)", id)
                        form.update { it.copy(isFinished = true) }
                    } else {
                        Timber.i("보관한 습관을 다시 꺼냈어요 (habitId=%d)", id)
                    }
                }
                .onFailure { error -> form.update { it.copy(userMessage = error.toUiText()) } }
            form.update { it.copy(isSaving = false) }
        }
    }

    private fun delete() {
        savedStateHandle[KEY_CONFIRMING_DELETE] = false
        val id = habitId ?: return
        if (form.value.isBusy) return
        form.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            deleteHabit(HabitId(id))
                .onSuccess {
                    Timber.i("습관을 지웠어요 (habitId=%d)", id)
                    form.update { it.copy(isFinished = true, isDeleted = true) }
                }
                .onFailure { error -> form.update { it.copy(userMessage = error.toUiText()) } }
            form.update { it.copy(isSaving = false) }
        }
    }

    /**
     * What the form holds when nothing has been changed: the defaults for a new habit, and for a
     * stored one the latest stored habit once it has filled the form. Null while there is nothing
     * to compare with, so that leaving does not ask.
     */
    private fun savedValues(isSeeded: Boolean): FormValues? = when {
        habitId == null -> FormValues.NEW
        isSeeded -> storedHabit.value?.let(FormValues::of)
        else -> null
    }

    /**
     * The form stays up once it has been filled, while a change is being saved and after it is,
     * so that the habit disappearing under a delete does not flash the missing message.
     */
    private fun contentFor(stored: Stored, isSeeded: Boolean, form: Form): HabitEditContent =
        when (stored) {
            Stored.New, is Stored.Found -> HabitEditContent.FORM
            Stored.Loading -> if (isSeeded) HabitEditContent.FORM else HabitEditContent.LOADING
            Stored.Missing -> if (form.isBusy) HabitEditContent.FORM else HabitEditContent.MISSING
            Stored.Failed -> if (isSeeded) HabitEditContent.FORM else HabitEditContent.LOAD_FAILED
        }

    @AssistedFactory
    interface Factory {
        fun create(habitId: Long?): HabitEditViewModel
    }

    /** Where the stored habit stands, as the form needs to know. */
    private sealed interface Stored {
        /** The form makes a new habit; nothing is stored yet. */
        data object New : Stored

        data object Loading : Stored

        data class Found(val habit: Habit) : Stored

        data object Missing : Stored

        data object Failed : Stored
    }

    /** The form's values that live in the handle. */
    private data class Fields(
        val icon: HabitIcon,
        val repetition: Repetition,
        val dailyTarget: Int,
        val isSeeded: Boolean,
        val dialogs: Dialogs,
    )

    /** How the habit repeats, with the values of both ways. */
    private data class Repetition(
        val repeat: HabitRepeat,
        val days: Set<DayOfWeek>,
        val timesPerWeek: Int,
    ) {
        fun toSchedule(): Schedule = when (repeat) {
            HabitRepeat.ON_DAYS -> Schedule.Weekly(days).orDaily()
            HabitRepeat.TIMES_PER_WEEK -> Schedule.TimesPerWeek(timesPerWeek)
        }
    }

    /** Which question the form is asking, if any. */
    private data class Dialogs(val isConfirmingDelete: Boolean, val isConfirmingDiscard: Boolean)

    /**
     * What saving the form would store, to tell whether the user changed anything. The name is
     * trimmed as saving trims it. The reminders count only while they are on, in the order saving
     * puts them.
     */
    private data class FormValues(
        val name: String,
        val icon: HabitIcon,
        val schedule: Schedule,
        val dailyTarget: Int,
        val reminderTimes: List<LocalTime>,
    ) {
        constructor(name: String, fields: Fields, reminder: Reminder) : this(
            name = name.trim(),
            icon = fields.icon,
            schedule = fields.repetition.toSchedule(),
            dailyTarget = fields.dailyTarget,
            reminderTimes = if (reminder.isOn) {
                reminder.times.map { it.time }.distinct().sorted()
            } else {
                emptyList()
            },
        )

        companion object {
            val NEW = FormValues(
                name = "",
                icon = HabitIcon.BAMBOO,
                schedule = Schedule.Daily,
                dailyTarget = Habit.DAILY_TARGETS.first,
                reminderTimes = emptyList(),
            )

            fun of(habit: Habit) = FormValues(
                name = habit.name,
                icon = habit.icon,
                schedule = habit.schedule.orDaily(),
                dailyTarget = habit.dailyTarget,
                reminderTimes = habit.reminderTimes,
            )
        }
    }

    /** The reminders' values and what stands in their way. */
    private data class Reminder(
        val isOn: Boolean,
        val times: List<ReminderTime>,
        val settings: AppSettings,
        val permission: ReminderPermissions,
    )

    /**
     * The notification permission and the request for it, and whether exact alarms are allowed, as
     * [HabitEditState] shows them.
     */
    private data class ReminderPermissions(
        val state: PermissionState? = null,
        val areExactAlarmsAllowed: Boolean? = null,
        val isRequestPending: Boolean = false,
        val isRequesting: Boolean = false,
    )

    /** What the ViewModel itself sets, apart from the form's values. */
    private data class Form(
        val isSaving: Boolean = false,
        val nameError: FieldError<String>? = null,
        val daysError: FieldError<Set<DayOfWeek>>? = null,
        val isFinished: Boolean = false,
        val isDeleted: Boolean = false,
        val userMessage: UiText? = null,
    ) {
        val isBusy: Boolean get() = isSaving || isFinished

        fun withFailure(error: HabitError, name: String, days: Set<DayOfWeek>): Form =
            when (error) {
                HabitError.BLANK_NAME,
                HabitError.NAME_TOO_LONG,
                -> copy(nameError = FieldError(name, error.toUiText()))

                HabitError.NO_SCHEDULED_DAY -> copy(daysError = FieldError(days, error.toUiText()))

                HabitError.DAILY_TARGET_OUT_OF_RANGE,
                HabitError.NOT_FOUND,
                HabitError.DISK_FULL,
                HabitError.STORAGE,
                -> copy(userMessage = error.toUiText())
            }
    }

    /** A failure for the [value] a field held when it was saved. */
    private data class FieldError<T>(val value: T, val message: UiText) {
        fun messageFor(current: T): UiText? = message.takeIf { current == value }
    }

    private companion object {
        const val KEY_NAME = "name"
        const val KEY_ICON = "icon"
        const val KEY_REPEAT = "repeat"
        const val KEY_DAYS = "days"
        const val KEY_TIMES_PER_WEEK = "times_per_week"
        const val KEY_TARGET = "daily_target"
        const val KEY_SEEDED = "seeded"
        const val KEY_CONFIRMING_DELETE = "confirming_delete"
        const val KEY_CONFIRMING_DISCARD = "confirming_discard"
        const val KEY_HAS_REMINDER = "has_reminder"
        const val KEY_REMINDER_TIMES = "reminder_times"

        const val MINUTES_PER_HOUR = 60
        const val MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR

        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L

        /** Days in the handle are their ISO numbers, Monday 1 to Sunday 7. */
        val EVERY_DAY: IntArray = DayOfWeek.entries.map { it.value }.toIntArray()

        /** All seven days picked one by one are every day. */
        fun Schedule.orDaily(): Schedule =
            if (this is Schedule.Weekly && days.size == DayOfWeek.entries.size) {
                Schedule.Daily
            } else {
                this
            }

        fun IntArray.toDays(): Set<DayOfWeek> = mapTo(mutableSetOf()) { DayOfWeek.of(it) }

        fun Set<DayOfWeek>.toArray(): IntArray = map { it.value }.sorted().toIntArray()

        /** A reminder in the handle is its id times the minutes in a day, plus its minute. */
        fun List<ReminderTime>.toArray(): IntArray =
            map { it.id * MINUTES_PER_DAY + it.time.hour * MINUTES_PER_HOUR + it.time.minute }
                .toIntArray()

        fun IntArray.toReminders(): List<ReminderTime> = map { stored ->
            val minute = stored % MINUTES_PER_DAY
            ReminderTime(
                id = stored / MINUTES_PER_DAY,
                time = LocalTime.of(minute / MINUTES_PER_HOUR, minute % MINUTES_PER_HOUR),
            )
        }
    }
}

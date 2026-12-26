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

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.DestructiveActionButton
import com.debugyu.kongi.core.designsystem.component.DestructiveConfirmDialog
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PixelSwitchRow
import com.debugyu.kongi.core.designsystem.component.PixelTextField
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.permissions.Permission
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.permissions.rememberExactAlarmAccess
import com.debugyu.kongi.core.permissions.rememberPermissionRequester
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.feature.habitedit.impl.component.DailyTargetStepper
import com.debugyu.kongi.feature.habitedit.impl.component.HabitIconPicker
import com.debugyu.kongi.feature.habitedit.impl.component.NotificationNotice
import com.debugyu.kongi.feature.habitedit.impl.component.PunctualityNotice
import com.debugyu.kongi.feature.habitedit.impl.component.ReminderTimeRow
import com.debugyu.kongi.feature.habitedit.impl.component.RepeatPicker
import com.debugyu.kongi.feature.habitedit.impl.component.TimesPerWeekStepper
import com.debugyu.kongi.feature.habitedit.impl.component.WeekdayPicker
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * The habit form for [habitId], or for a new habit when it is null. After the confirm haptic it
 * calls [onDone] once the change is saved or archived and [onDelete] once the habit is deleted,
 * and it calls [onBack] when the user leaves without saving. Shows failures in a snackbar and asks
 * before deleting.
 *
 * Leaving with unsaved changes, by the back button or the system back gesture, asks first. While
 * it would ask, the system back gesture comes here instead of the back stack, so it has no
 * predictive animation.
 *
 * Asks for the notification permission when the ViewModel says to, and checks it and whether
 * exact alarms are allowed again each time the screen comes to the front, so that a permission
 * given in the system settings shows at once.
 */
@Composable
internal fun HabitEditRoot(
    habitId: Long?,
    onDone: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    viewModel: HabitEditViewModel =
        hiltViewModel<HabitEditViewModel, HabitEditViewModel.Factory>(
            creationCallback = { factory -> factory.create(habitId) },
        ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val currentOnDone by rememberUpdatedState(onDone)
    val currentOnDelete by rememberUpdatedState(onDelete)
    val leave: () -> Unit = {
        if (state.hasUnsavedChanges) viewModel.onAction(HabitEditAction.OnBackClick) else onBack()
    }
    val requester = rememberPermissionRequester(Permission.NOTIFICATIONS) { result ->
        viewModel.onAction(HabitEditAction.OnPermissionResult(result))
    }

    val exactAlarms = rememberExactAlarmAccess()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(HabitEditAction.OnPermissionRechecked(requester.currentState()))
        viewModel.onAction(HabitEditAction.OnExactAlarmsRechecked(exactAlarms.isAllowed()))
    }
    LaunchedEffect(state.isPermissionRequestPending) {
        if (state.isPermissionRequestPending) {
            // First, so that an answer that comes at once lands after the request is marked.
            viewModel.onAction(HabitEditAction.OnPermissionRequestLaunched)
            requester.launch()
        }
    }

    state.userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message.resolve(context))
            viewModel.onAction(HabitEditAction.OnMessageShown)
        }
    }
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            if (state.isDeleted) currentOnDelete() else currentOnDone()
        }
    }
    BackHandler(enabled = state.hasUnsavedChanges) {
        viewModel.onAction(HabitEditAction.OnBackClick)
    }
    if (state.isConfirmingDiscard) {
        DestructiveConfirmDialog(
            title = stringResource(R.string.habit_edit_discard_title),
            message = stringResource(R.string.habit_edit_discard_message),
            confirmText = stringResource(R.string.habit_edit_discard_confirm),
            dismissText = stringResource(R.string.habit_edit_discard_dismiss),
            onConfirm = {
                viewModel.onAction(HabitEditAction.OnDiscardConfirm)
                onBack()
            },
            onDismiss = { viewModel.onAction(HabitEditAction.OnDiscardDismiss) },
        )
    }
    if (state.isConfirmingDelete) {
        DestructiveConfirmDialog(
            title = stringResource(R.string.habit_edit_delete_title),
            message = stringResource(R.string.habit_edit_delete_message),
            confirmText = stringResource(R.string.habit_edit_delete_confirm),
            dismissText = stringResource(R.string.habit_edit_delete_dismiss),
            onConfirm = { viewModel.onAction(HabitEditAction.OnDeleteConfirm) },
            onDismiss = { viewModel.onAction(HabitEditAction.OnDeleteDismiss) },
        )
    }

    Scaffold(
        snackbarHost = {
            PixelSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                    ),
                ),
            )
        },
        // The top bar pads for the status bar and the save button for the navigation bar.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        HabitEditScreen(
            state = state,
            name = viewModel.name,
            onAction = { action ->
                when (action) {
                    HabitEditAction.OnBackClick -> leave()

                    HabitEditAction.OnOpenNotificationSettingsClick -> {
                        viewModel.onAction(action)
                        requester.openSettings()
                    }

                    HabitEditAction.OnOpenExactAlarmSettingsClick -> {
                        viewModel.onAction(action)
                        exactAlarms.openSettings()
                    }

                    else -> viewModel.onAction(action)
                }
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * A top bar with back, then the form: the name, the icon, how it repeats, how many times a day, the
 * reminders and, for a stored habit, archiving and deleting, scrolling above the save button, which
 * stays above the keyboard. While a stored habit loads the screen below the bar stays empty; a
 * habit that is gone or could not be read gets a message and a way back instead of the form.
 */
@Composable
internal fun HabitEditScreen(
    state: HabitEditState,
    name: TextFieldState,
    onAction: (HabitEditAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(
        if (state.isNew) R.string.habit_edit_title_new else R.string.habit_edit_title_edit,
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .semantics { paneTitle = title },
    ) {
        PixelTopBar(
            title = title,
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.habit_edit_back),
                    onClick = { onAction(HabitEditAction.OnBackClick) },
                )
            },
        )
        when (state.content) {
            HabitEditContent.LOADING -> ScreenLoading()

            HabitEditContent.FORM -> HabitForm(state, name, onAction)

            HabitEditContent.MISSING -> Unavailable(
                title = stringResource(R.string.habit_edit_missing_title),
                message = stringResource(R.string.habit_edit_missing_message),
                onAction = onAction,
            )

            HabitEditContent.LOAD_FAILED -> Unavailable(
                title = stringResource(R.string.habit_edit_load_failed_title),
                message = stringResource(R.string.habit_edit_load_failed_message),
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun ColumnScope.HabitForm(
    state: HabitEditState,
    name: TextFieldState,
    onAction: (HabitEditAction) -> Unit,
) {
    val spacing = AppTheme.spacing
    val enabled = !state.isSaving
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = spacing.screenMargin, vertical = spacing.sectionGap),
        verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
    ) {
        PixelTextField(
            state = name,
            label = stringResource(R.string.habit_edit_name_label),
            placeholder = stringResource(R.string.habit_edit_name_placeholder),
            errorText = state.nameError?.asString(),
            maxLength = Habit.MAX_NAME_LENGTH,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
        )
        FormSection(stringResource(R.string.habit_edit_icon_label)) {
            HabitIconPicker(
                selected = state.icon,
                onSelect = { onAction(HabitEditAction.OnIconClick(it)) },
                enabled = enabled,
            )
        }
        FormSection(stringResource(R.string.habit_edit_repeat_label)) {
            RepeatPicker(
                selected = state.repeat,
                onSelect = { onAction(HabitEditAction.OnRepeatClick(it)) },
                enabled = enabled,
            )
            when (state.repeat) {
                HabitRepeat.ON_DAYS -> WeekdayPicker(
                    days = state.days,
                    onDayClick = { onAction(HabitEditAction.OnDayClick(it)) },
                    errorText = state.daysError?.asString(),
                    enabled = enabled,
                )

                HabitRepeat.TIMES_PER_WEEK -> TimesPerWeekStepper(
                    times = state.timesPerWeek,
                    onTimesChange = { onAction(HabitEditAction.OnTimesPerWeekChange(it)) },
                    enabled = enabled,
                )
            }
        }
        FormSection(stringResource(R.string.habit_edit_target_label)) {
            DailyTargetStepper(
                target = state.dailyTarget,
                canDecrease = enabled && state.canDecreaseTarget,
                canIncrease = enabled && state.canIncreaseTarget,
                onDecrease = { onAction(HabitEditAction.OnTargetDecreaseClick) },
                onIncrease = { onAction(HabitEditAction.OnTargetIncreaseClick) },
                onTargetChange = { onAction(HabitEditAction.OnTargetChange(it)) },
                enabled = enabled,
            )
        }
        FormSection(stringResource(R.string.habit_edit_reminder_label)) {
            ReminderFields(state, enabled, onAction)
        }
        if (!state.isNew) ArchiveAndDelete(state.isArchived, enabled, onAction)
    }
    PrimaryActionButton(
        text = stringResource(
            if (state.isNew) R.string.habit_edit_save_new else R.string.habit_edit_save,
        ),
        onClick = { onAction(HabitEditAction.OnSaveClick) },
        enabled = enabled,
        modifier = Modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                ),
            )
            .padding(spacing.screenMargin)
            .fillMaxWidth(),
    )
}

/** A heading for a group of controls that has no label of its own, and the controls below it. */
@Composable
private fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        Text(
            text = title,
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.labelLarge,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

/**
 * The reminder switch, saying under it when the settings turned every reminder off. While it is on,
 * the times and a button to add one follow, then a notice when notifications are not allowed, or
 * else how close to their times the reminders come.
 */
@Composable
private fun ReminderFields(
    state: HabitEditState,
    enabled: Boolean,
    onAction: (HabitEditAction) -> Unit,
) {
    PixelSwitchRow(
        text = stringResource(
            when (state.repeat) {
                HabitRepeat.ON_DAYS -> R.string.habit_edit_reminder_switch
                HabitRepeat.TIMES_PER_WEEK -> R.string.habit_edit_reminder_switch_times_per_week
            },
        ),
        description = if (state.areRemindersSwitchedOff) {
            stringResource(R.string.habit_edit_reminder_switched_off)
        } else {
            null
        },
        checked = state.hasReminder,
        onCheckedChange = { onAction(HabitEditAction.OnReminderChange(it)) },
        enabled = enabled,
    )
    if (state.hasReminder) {
        state.reminderTimes.forEachIndexed { index, reminder ->
            key(reminder.id) {
                ReminderTimeRow(
                    time = reminder.time,
                    position = index + 1,
                    onTimeChange = {
                        onAction(HabitEditAction.OnReminderTimeChange(reminder.id, it))
                    },
                    onRemove = { onAction(HabitEditAction.OnReminderRemoveClick(reminder.id)) },
                    enabled = enabled,
                )
            }
        }
        SecondaryActionButton(
            text = stringResource(R.string.habit_edit_reminder_add),
            onClick = { onAction(HabitEditAction.OnReminderAddClick) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (state.isNotificationNoticeVisible) {
        NotificationNotice(
            canAsk = state.notificationPermission != PermissionState.PERMANENTLY_DENIED,
            onAllow = { onAction(HabitEditAction.OnAllowNotificationsClick) },
            onOpenSettings = { onAction(HabitEditAction.OnOpenNotificationSettingsClick) },
            enabled = enabled && !state.isRequestingPermission,
        )
    }
    state.reminderPunctuality?.let { punctuality ->
        PunctualityNotice(
            punctuality = punctuality,
            onAskExact = { onAction(HabitEditAction.OnAskExactRemindersClick) },
            onOpenSettings = { onAction(HabitEditAction.OnOpenExactAlarmSettingsClick) },
            enabled = enabled,
        )
    }
}

/** What archiving does, the archive or bring back button, and the delete button below. */
@Composable
private fun ArchiveAndDelete(
    isArchived: Boolean,
    enabled: Boolean,
    onAction: (HabitEditAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        Text(
            text = stringResource(
                if (isArchived) {
                    R.string.habit_edit_unarchive_message
                } else {
                    R.string.habit_edit_archive_message
                },
            ),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.proseTextStyle,
        )
        SecondaryActionButton(
            text = stringResource(
                if (isArchived) R.string.habit_edit_unarchive else R.string.habit_edit_archive,
            ),
            onClick = { onAction(HabitEditAction.OnArchiveClick) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
        DestructiveActionButton(
            text = stringResource(R.string.habit_edit_delete),
            onClick = { onAction(HabitEditAction.OnDeleteClick) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Unavailable(title: String, message: String, onAction: (HabitEditAction) -> Unit) {
    PixelEmptyState(
        title = title,
        message = message,
        modifier = Modifier.fillMaxSize(),
        action = {
            SecondaryActionButton(
                text = stringResource(R.string.habit_edit_go_back),
                onClick = { onAction(HabitEditAction.OnBackClick) },
            )
        },
    )
}

@Composable
private fun HabitEditScreenPreview(state: HabitEditState, name: String = "") {
    AppTheme { HabitEditScreen(state = state, name = TextFieldState(name), onAction = {}) }
}

@Preview(name = "New", showBackground = true, heightDp = 1200)
@Composable
private fun NewPreview() = HabitEditScreenPreview(HabitEditState(isNew = true))

@Preview(name = "Edit", showBackground = true, heightDp = 1400)
@Composable
private fun EditPreview() = HabitEditScreenPreview(
    HabitEditState(
        isNew = false,
        content = HabitEditContent.FORM,
        icon = HabitIcon.BOOK,
        days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
        dailyTarget = 3,
        hasReminder = true,
        reminderTimes = listOf(
            ReminderTime(id = 0, LocalTime.of(8, 5)),
            ReminderTime(id = 1, LocalTime.of(21, 30)),
        ),
        notificationPermission = PermissionState.NOT_DETERMINED,
    ),
    name = "책 열 쪽 읽기",
)

@Preview(name = "Times a week", showBackground = true, heightDp = 1200)
@Composable
private fun TimesPerWeekPreview() = HabitEditScreenPreview(
    HabitEditState(isNew = true, repeat = HabitRepeat.TIMES_PER_WEEK),
    name = "헬스장 가기",
)

@Preview(name = "Errors", showBackground = true, heightDp = 1200)
@Composable
private fun ErrorsPreview() = HabitEditScreenPreview(
    HabitEditState(
        isNew = true,
        days = emptySet(),
        nameError = UiText.DynamicString("습관 이름을 적어 주세요."),
        daysError = UiText.DynamicString("요일을 하나 이상 골라 주세요."),
    ),
)

@Preview(name = "Missing", showBackground = true)
@Composable
private fun MissingPreview() = HabitEditScreenPreview(
    HabitEditState(isNew = false, content = HabitEditContent.MISSING),
)

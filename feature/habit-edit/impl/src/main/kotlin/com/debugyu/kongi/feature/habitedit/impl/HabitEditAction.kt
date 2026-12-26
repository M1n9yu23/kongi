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

import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.domain.habit.model.HabitIcon
import java.time.DayOfWeek
import java.time.LocalTime

/** What the user does on the habit form. */
internal sealed interface HabitEditAction {

    data class OnIconClick(val icon: HabitIcon) : HabitEditAction

    /** Adds [day] to the days the habit repeats on, or takes it away. */
    data class OnDayClick(val day: DayOfWeek) : HabitEditAction

    /** Switches between days of the week and a number of times a week; both keep their values. */
    data class OnRepeatClick(val repeat: HabitRepeat) : HabitEditAction

    /** Sets how many days a week the habit is done on. */
    data class OnTimesPerWeekChange(val times: Int) : HabitEditAction

    data object OnTargetDecreaseClick : HabitEditAction

    data object OnTargetIncreaseClick : HabitEditAction

    /** Sets how many times a day the habit is done to the [target] the user typed. */
    data class OnTargetChange(val target: Int) : HabitEditAction

    /** Turns the habit's reminders on or off; turning them on asks for notifications if needed. */
    data class OnReminderChange(val enabled: Boolean) : HabitEditAction

    /** Moves the reminder with [id] to [time]. */
    data class OnReminderTimeChange(val id: Int, val time: LocalTime) : HabitEditAction

    data object OnReminderAddClick : HabitEditAction

    /** Takes the reminder with [id] away; without the last one, reminders are off. */
    data class OnReminderRemoveClick(val id: Int) : HabitEditAction

    /** Asks for every habit's reminders at their exact minute; applies at once. */
    data object OnAskExactRemindersClick : HabitEditAction

    /** Opens the system settings that allow exact alarms; the Root opens them. */
    data object OnOpenExactAlarmSettingsClick : HabitEditAction

    /** Whether the device allows exact alarms, as checked when the screen came to the front. */
    data class OnExactAlarmsRechecked(val allowed: Boolean) : HabitEditAction

    /** Asks the system for the notification permission. */
    data object OnAllowNotificationsClick : HabitEditAction

    /** Opens the system's notification settings for the app; the Root opens them. */
    data object OnOpenNotificationSettingsClick : HabitEditAction

    /** The Root has started the request [HabitEditState.isPermissionRequestPending] asked for. */
    data object OnPermissionRequestLaunched : HabitEditAction

    /** The answer to a permission request. */
    data class OnPermissionResult(val state: PermissionState) : HabitEditAction

    /** The permission as checked when the screen came to the front, without asking. */
    data class OnPermissionRechecked(val state: PermissionState) : HabitEditAction

    data object OnSaveClick : HabitEditAction

    /** Puts the habit away, or brings an archived one back. */
    data object OnArchiveClick : HabitEditAction

    /** Asks whether to delete the habit; nothing is deleted yet. */
    data object OnDeleteClick : HabitEditAction

    data object OnDeleteConfirm : HabitEditAction

    data object OnDeleteDismiss : HabitEditAction

    /**
     * Leaves the form without saving. The Root leaves at once when nothing has changed, and
     * otherwise sends it on so that the ViewModel asks first.
     */
    data object OnBackClick : HabitEditAction

    /** Leaves without saving after all; the Root also navigates back. */
    data object OnDiscardConfirm : HabitEditAction

    /** Stays on the form to keep editing. */
    data object OnDiscardDismiss : HabitEditAction

    data object OnMessageShown : HabitEditAction
}

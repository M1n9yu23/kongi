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

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * What the habit form shows. The name is not here: it is a text field state the ViewModel holds
 * beside this one.
 *
 * @property isNew true when the form makes a new habit, false when it edits a stored one.
 * @property repeat which of [days] and [timesPerWeek] is in use. The other is kept, so switching
 *   back brings it back.
 * @property days the days the habit repeats on; all seven means every day.
 * @property hasReminder whether the habit sends reminders at [reminderTimes].
 * @property reminderTimes the reminders in the order they were added, always at least one; kept
 *   while reminders are off so that turning them back on brings them back. Saving puts them in
 *   time order.
 * @property areRemindersSwitchedOff whether the settings turned every reminder off, so that these
 *   would not arrive either.
 * @property wantsExactReminders whether the settings ask for reminders at their exact minute.
 * @property areExactAlarmsAllowed whether the device lets them come so, or null until the screen
 *   has checked.
 * @property notificationPermission where the notification permission stands, or null until the
 *   screen has checked.
 * @property isPermissionRequestPending set when the system should ask for the permission; the Root
 *   asks once and reports it.
 * @property isRequestingPermission true while the system dialog is up.
 * @property isArchived whether the stored habit is put away, which names the archive button.
 * @property isSaving true while a save, an archive or a delete runs; the buttons ignore taps.
 * @property nameError why the last save failed on the name, until the name is edited.
 * @property daysError why the last save failed on the days, until a day is picked.
 * @property isConfirmingDelete whether the dialog asking to delete the habit is open.
 * @property hasUnsavedChanges whether saving would store something different from what is saved,
 *   so that leaving should ask first.
 * @property isConfirmingDiscard whether the dialog asking to leave without saving is open.
 * @property isFinished set once the change is saved; the Root then closes the form.
 * @property isDeleted set with [isFinished] when the change was deleting the habit.
 */
@Immutable
internal data class HabitEditState(
    val isNew: Boolean,
    val content: HabitEditContent = if (isNew) HabitEditContent.FORM else HabitEditContent.LOADING,
    val icon: HabitIcon = HabitIcon.BAMBOO,
    val repeat: HabitRepeat = HabitRepeat.ON_DAYS,
    val days: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val timesPerWeek: Int = DEFAULT_TIMES_PER_WEEK,
    val dailyTarget: Int = Habit.DAILY_TARGETS.first,
    val hasReminder: Boolean = false,
    val reminderTimes: List<ReminderTime> = listOf(DEFAULT_REMINDER),
    val areRemindersSwitchedOff: Boolean = false,
    val wantsExactReminders: Boolean = false,
    val areExactAlarmsAllowed: Boolean? = null,
    val notificationPermission: PermissionState? = null,
    val isPermissionRequestPending: Boolean = false,
    val isRequestingPermission: Boolean = false,
    val isArchived: Boolean = false,
    val isSaving: Boolean = false,
    val nameError: UiText? = null,
    val daysError: UiText? = null,
    val isConfirmingDelete: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val isConfirmingDiscard: Boolean = false,
    val isFinished: Boolean = false,
    val isDeleted: Boolean = false,
    val userMessage: UiText? = null,
) {
    val canDecreaseTarget: Boolean get() = dailyTarget > Habit.DAILY_TARGETS.first
    val canIncreaseTarget: Boolean get() = dailyTarget < Habit.DAILY_TARGETS.last

    /** Whether to say that the reminders cannot arrive because notifications are not allowed. */
    val isNotificationNoticeVisible: Boolean
        get() = hasReminder &&
            notificationPermission != null &&
            notificationPermission != PermissionState.GRANTED

    /**
     * How close to their times the reminders come, or null when there is nothing to say: they are
     * off, cannot arrive at all, or the screen has not checked yet.
     */
    val reminderPunctuality: ReminderPunctuality?
        get() = when {
            !hasReminder || areRemindersSwitchedOff || isNotificationNoticeVisible -> null
            !wantsExactReminders -> ReminderPunctuality.APPROXIMATE
            areExactAlarmsAllowed == null -> null
            areExactAlarmsAllowed -> ReminderPunctuality.EXACT
            else -> ReminderPunctuality.EXACT_NOT_ALLOWED
        }

    companion object {
        /** The number the form starts with when the user first switches to times a week. */
        const val DEFAULT_TIMES_PER_WEEK: Int = 3

        /** The reminder a habit starts with when the user first turns reminders on. */
        val DEFAULT_REMINDER = ReminderTime(id = 0, time = LocalTime.of(9, 0))
    }
}

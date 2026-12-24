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

package com.debugyu.kongi.feature.settings.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.settings.model.ThemeMode

/**
 * What the settings screen shows: the stored settings, and [userMessage], a message to show once,
 * such as a setting that could not be saved. While [isLoading], the settings are their defaults
 * and the screen does not show them, so a stored dark theme never flashes as the system one.
 *
 * @property notificationPermission where the notification permission stands, or null until the
 *   screen has checked, so that a granted permission never flashes the notice asking for it.
 * @property areExactAlarmsAllowed whether the device lets reminders come at their exact minute, or
 *   null until the screen has checked.
 * @property isPermissionRequestPending set when the system should ask for the permission; the Root
 *   asks once and reports it.
 * @property isRequestingPermission true while the system dialog is up; the notice's button
 *   ignores taps.
 * @property installingWatchId the watch whose Play Store page is being opened; every install
 *   button ignores taps until it opens or fails.
 * @property accountTask what is being done with the account or the user's data, from the tap
 *   until it succeeds or fails; every account and deletion button ignores taps meanwhile.
 * @property confirmation the question to ask before signing out or deleting, or null.
 * @property isDataDeleted set once the user's data has left the device; the Root leaves the
 *   settings for onboarding, since there is no Kongi any more.
 */
@Immutable
internal data class SettingsState(
    val isLoading: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hapticsEnabled: Boolean = true,
    val remindersEnabled: Boolean = true,
    val exactReminders: Boolean = false,
    val crashReportingEnabled: Boolean = true,
    val notificationPermission: PermissionState? = null,
    val areExactAlarmsAllowed: Boolean? = null,
    val isPermissionRequestPending: Boolean = false,
    val isRequestingPermission: Boolean = false,
    val watch: WatchStatus = WatchStatus.Checking,
    val installingWatchId: String? = null,
    val account: AccountStatus = AccountStatus.Hidden,
    val accountTask: AccountTask? = null,
    val confirmation: SettingsConfirmation? = null,
    val isDataDeleted: Boolean = false,
    val userMessage: UiText? = null,
) {
    /**
     * Whether to say that reminders cannot arrive: they are on, but the app may not post
     * notifications.
     */
    val isNotificationNoticeVisible: Boolean
        get() = remindersEnabled &&
            notificationPermission != null &&
            notificationPermission != PermissionState.GRANTED

    /**
     * Whether to say that reminders come a little later than asked, because the device does not
     * allow exact alarms. Reminders that cannot arrive at all come first.
     */
    val isExactAlarmNoticeVisible: Boolean
        get() = remindersEnabled &&
            exactReminders &&
            areExactAlarmsAllowed == false &&
            !isNotificationNoticeVisible
}

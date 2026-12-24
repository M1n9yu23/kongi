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

import com.debugyu.kongi.core.credentials.GoogleSignInResult
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.domain.settings.model.ThemeMode

internal sealed interface SettingsAction {

    /** Stores the theme the app draws. */
    data class OnThemeModeClick(val mode: ThemeMode) : SettingsAction

    /** Turns press vibration on or off. */
    data class OnHapticsChange(val enabled: Boolean) : SettingsAction

    /** Turns every habit's reminder on or off; turning them on asks for notifications if needed. */
    data class OnRemindersChange(val enabled: Boolean) : SettingsAction

    /** Asks for reminders at their exact minute, or lets them come a little later. */
    data class OnExactRemindersChange(val enabled: Boolean) : SettingsAction

    /** Opens the system settings that allow exact alarms; the Root opens them. */
    data object OnOpenExactAlarmSettingsClick : SettingsAction

    /** Whether the device allows exact alarms, as checked when the screen came to the front. */
    data class OnExactAlarmsRechecked(val allowed: Boolean) : SettingsAction

    /** Allows or stops sending crash reports. */
    data class OnCrashReportingChange(val enabled: Boolean) : SettingsAction

    /** Asks the system for the notification permission. */
    data object OnAllowNotificationsClick : SettingsAction

    /** Opens the system's notification settings for the app; the Root opens them. */
    data object OnOpenNotificationSettingsClick : SettingsAction

    /** The Root has started the request [SettingsState.isPermissionRequestPending] asked for. */
    data object OnPermissionRequestLaunched : SettingsAction

    /** The answer to a permission request. */
    data class OnPermissionResult(val state: PermissionState) : SettingsAction

    /** The permission as checked when the screen came to the front, without asking. */
    data class OnPermissionRechecked(val state: PermissionState) : SettingsAction

    /** The screen came to the front; reads the watches again, since one may have come or gone. */
    data object OnWatchRecheck : SettingsAction

    /** Opens the app's Play Store page on the watch with [watchId]. */
    data class OnInstallOnWatchClick(val watchId: String) : SettingsAction

    /**
     * The user asked to sign in. The Root shows the Google account picker and reports what came
     * of it with [OnGoogleSignInResult].
     */
    data object OnSignInClick : SettingsAction

    /**
     * What came of the account picker: signs in with the picked account, or confirms the deletion
     * of the account with it while [AccountTask.DELETING_ACCOUNT] is under way.
     */
    data class OnGoogleSignInResult(val result: GoogleSignInResult) : SettingsAction

    /** Asks whether to sign out, which deletes the data on the device. */
    data object OnSignOutClick : SettingsAction

    /** Asks whether to delete the account. */
    data object OnDeleteAccountClick : SettingsAction

    /** Asks whether to delete all data. */
    data object OnDeleteAllDataClick : SettingsAction

    /** Signs out after the user said yes. */
    data object OnSignOutConfirm : SettingsAction

    /**
     * The user said yes to deleting the account. The Root shows the Google account picker, and
     * the account picked there confirms the deletion through [OnGoogleSignInResult].
     */
    data object OnDeleteAccountConfirm : SettingsAction

    /** Deletes all data after the user said yes. */
    data object OnDeleteAllDataConfirm : SettingsAction

    /** Closes the question without doing anything. */
    data object OnConfirmationDismiss : SettingsAction

    /** The Root has left the settings after [SettingsState.isDataDeleted]. */
    data object OnDataDeletedHandled : SettingsAction

    data object OnMessageShown : SettingsAction

    /** Opens the open source notices; handled by the Root as navigation. */
    data object OnLicensesClick : SettingsAction

    /** Opens the privacy policy in a browser; handled by the Root. */
    data object OnPrivacyPolicyClick : SettingsAction

    /** The Root found no app to open a web page with. */
    data object OnLinkOpenFailed : SettingsAction

    /** Leaves the settings; handled by the Root as navigation. */
    data object OnBackClick : SettingsAction
}

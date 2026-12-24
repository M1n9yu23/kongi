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

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.annotation.StringRes
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.credentials.rememberGoogleSignInRequester
import com.debugyu.kongi.core.designsystem.component.DestructiveConfirmDialog
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PixelSwitchRow
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.permissions.Permission
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.permissions.rememberExactAlarmAccess
import com.debugyu.kongi.core.permissions.rememberPermissionRequester
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.feature.settings.impl.component.AccountSection
import com.debugyu.kongi.feature.settings.impl.component.DeleteAllDataSection
import com.debugyu.kongi.feature.settings.impl.component.ExactAlarmNotice
import com.debugyu.kongi.feature.settings.impl.component.LinkRow
import com.debugyu.kongi.feature.settings.impl.component.NotificationNotice
import com.debugyu.kongi.feature.settings.impl.component.ThemePicker
import com.debugyu.kongi.feature.settings.impl.component.WatchSection

/**
 * The settings. Calls [onOpenLicenses] to open the open source notices and [onBack] to leave. Opens
 * the privacy policy, at the address for the app's language, in a Custom Tab over the app.
 * Shows a message at the bottom when a setting could not be saved.
 *
 * Asks for the notification permission when the ViewModel says to, and checks it, whether exact
 * alarms are allowed and the watches again each time the screen comes to the front, so that a permission given in the system
 * settings, or a watch paired in the meantime, shows at once.
 *
 * Signing in shows the Google account picker over the screen; the ViewModel signs in with the
 * account picked there. Deleting the account shows it again, to confirm who the user is. Once
 * signing out or a deletion has taken the user's data off the device, calls [onStartOver].
 */
@Composable
internal fun SettingsRoot(
    onOpenLicenses: () -> Unit,
    onBack: () -> Unit,
    onStartOver: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val tabColor = AppTheme.colorScheme.background
    val privacyPolicyUrl = stringResource(R.string.settings_privacy_policy_url)
    val versionName = remember(context) { context.appVersionName() }
    val requester = rememberPermissionRequester(Permission.NOTIFICATIONS) { result ->
        viewModel.onAction(SettingsAction.OnPermissionResult(result))
    }
    val googleSignIn = rememberGoogleSignInRequester { result ->
        viewModel.onAction(SettingsAction.OnGoogleSignInResult(result))
    }

    val exactAlarms = rememberExactAlarmAccess()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAction(SettingsAction.OnPermissionRechecked(requester.currentState()))
        viewModel.onAction(SettingsAction.OnExactAlarmsRechecked(exactAlarms.isAllowed()))
        viewModel.onAction(SettingsAction.OnWatchRecheck)
    }
    LaunchedEffect(state.isPermissionRequestPending) {
        if (state.isPermissionRequestPending) {
            // First, so that an answer that comes at once lands after the request is marked.
            viewModel.onAction(SettingsAction.OnPermissionRequestLaunched)
            requester.launch()
        }
    }

    val currentOnStartOver by rememberUpdatedState(onStartOver)
    LaunchedEffect(state.isDataDeleted) {
        if (state.isDataDeleted) {
            viewModel.onAction(SettingsAction.OnDataDeletedHandled)
            currentOnStartOver()
        }
    }

    state.userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message.resolve(context))
            viewModel.onAction(SettingsAction.OnMessageShown)
        }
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
        containerColor = AppTheme.colorScheme.background,
        // The top bar pads for the status bar and the settings scroll behind the navigation bar.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        SettingsScreen(
            state = state,
            versionName = versionName,
            onAction = { action ->
                when (action) {
                    SettingsAction.OnLicensesClick -> onOpenLicenses()

                    SettingsAction.OnPrivacyPolicyClick -> {
                        if (!context.openInCustomTab(privacyPolicyUrl, tabColor)) {
                            viewModel.onAction(SettingsAction.OnLinkOpenFailed)
                        }
                    }

                    SettingsAction.OnBackClick -> onBack()

                    SettingsAction.OnSignInClick -> if (state.accountTask == null) {
                        viewModel.onAction(action)
                        googleSignIn.launch()
                    }

                    SettingsAction.OnDeleteAccountConfirm -> if (state.accountTask == null) {
                        viewModel.onAction(action)
                        googleSignIn.launch()
                    }

                    SettingsAction.OnOpenNotificationSettingsClick -> {
                        viewModel.onAction(action)
                        requester.openSettings()
                    }

                    SettingsAction.OnOpenExactAlarmSettingsClick -> {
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
 * A top bar with back, then the theme choice, the vibration and reminder switches, the watch, the
 * account when there is one to show, the crash report switch, the way to delete all data, the ways
 * to the privacy policy and the open source notices and, at the end, [versionName]. Under the reminder switch, a notice
 * says when reminders are on but notifications are not allowed; while they are on, a switch for
 * exact reminders follows, with a notice of its own when the device does not allow them. Below the bar stays empty until
 * the stored settings have loaded. Before signing out or deleting, a dialog asks.
 */
@Composable
internal fun SettingsScreen(
    state: SettingsState,
    versionName: String,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.settings_title)
    Column(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        PixelTopBar(
            title = title,
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.settings_back),
                    onClick = { onAction(SettingsAction.OnBackClick) },
                )
            },
        )
        if (state.isLoading) {
            ScreenLoading()
        } else {
            Settings(state = state, versionName = versionName, onAction = onAction)
        }
    }
    state.confirmation?.let { question ->
        ConfirmationDialog(
            question = question,
            isSignedIn = state.account is AccountStatus.SignedIn,
            onAction = onAction,
        )
    }
}

@Composable
private fun ConfirmationDialog(
    question: SettingsConfirmation,
    isSignedIn: Boolean,
    onAction: (SettingsAction) -> Unit,
) {
    val (title, message, confirmText, confirmAction) = when (question) {
        SettingsConfirmation.SIGN_OUT -> DialogText(
            title = R.string.settings_sign_out_title,
            message = R.string.settings_sign_out_message,
            confirm = R.string.settings_sign_out_confirm,
            action = SettingsAction.OnSignOutConfirm,
        )

        SettingsConfirmation.DELETE_ACCOUNT -> DialogText(
            title = R.string.settings_delete_account_title,
            message = R.string.settings_delete_account_message,
            confirm = R.string.settings_delete_account_confirm,
            action = SettingsAction.OnDeleteAccountConfirm,
        )

        SettingsConfirmation.DELETE_ALL_DATA -> DialogText(
            title = R.string.settings_delete_all_data_title,
            message = if (isSignedIn) {
                R.string.settings_delete_all_data_message_backup
            } else {
                R.string.settings_delete_all_data_message
            },
            confirm = R.string.settings_delete_all_data_confirm,
            action = SettingsAction.OnDeleteAllDataConfirm,
        )
    }
    DestructiveConfirmDialog(
        title = stringResource(title),
        message = stringResource(message),
        confirmText = stringResource(confirmText),
        dismissText = stringResource(R.string.settings_confirmation_dismiss),
        onConfirm = { onAction(confirmAction) },
        onDismiss = { onAction(SettingsAction.OnConfirmationDismiss) },
    )
}

/** The words of one confirmation dialog, and what its confirm button does. */
private data class DialogText(
    @param:StringRes val title: Int,
    @param:StringRes val message: Int,
    @param:StringRes val confirm: Int,
    val action: SettingsAction,
)

@Composable
private fun Settings(
    state: SettingsState,
    versionName: String,
    onAction: (SettingsAction) -> Unit,
) {
    val spacing = AppTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                ),
            )
            .padding(horizontal = spacing.screenMargin, vertical = spacing.sectionGap),
        verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
    ) {
        ThemePicker(
            selected = state.themeMode,
            onSelect = { onAction(SettingsAction.OnThemeModeClick(it)) },
        )
        PixelSwitchRow(
            text = stringResource(R.string.settings_haptics),
            description = stringResource(R.string.settings_haptics_description),
            checked = state.hapticsEnabled,
            onCheckedChange = { onAction(SettingsAction.OnHapticsChange(it)) },
        )
        Column(verticalArrangement = Arrangement.spacedBy(spacing.itemGap)) {
            PixelSwitchRow(
                text = stringResource(R.string.settings_reminders),
                description = stringResource(R.string.settings_reminders_description),
                checked = state.remindersEnabled,
                onCheckedChange = { onAction(SettingsAction.OnRemindersChange(it)) },
            )
            if (state.isNotificationNoticeVisible) {
                NotificationNotice(
                    canAsk = state.notificationPermission != PermissionState.PERMANENTLY_DENIED,
                    onAllow = { onAction(SettingsAction.OnAllowNotificationsClick) },
                    onOpenSettings = { onAction(SettingsAction.OnOpenNotificationSettingsClick) },
                    enabled = !state.isRequestingPermission,
                )
            }
            if (state.remindersEnabled) {
                PixelSwitchRow(
                    text = stringResource(R.string.settings_exact_reminders),
                    description = stringResource(R.string.settings_exact_reminders_description),
                    checked = state.exactReminders,
                    onCheckedChange = { onAction(SettingsAction.OnExactRemindersChange(it)) },
                )
            }
            if (state.isExactAlarmNoticeVisible) {
                ExactAlarmNotice(
                    onOpenSettings = { onAction(SettingsAction.OnOpenExactAlarmSettingsClick) },
                )
            }
        }
        WatchSection(
            status = state.watch,
            onInstall = { onAction(SettingsAction.OnInstallOnWatchClick(it)) },
            isInstalling = state.installingWatchId != null,
        )
        AccountSection(
            status = state.account,
            onSignIn = { onAction(SettingsAction.OnSignInClick) },
            onSignOut = { onAction(SettingsAction.OnSignOutClick) },
            onDeleteAccount = { onAction(SettingsAction.OnDeleteAccountClick) },
            task = state.accountTask,
        )
        PixelSwitchRow(
            text = stringResource(R.string.settings_crash_reporting),
            description = stringResource(R.string.settings_crash_reporting_description),
            checked = state.crashReportingEnabled,
            onCheckedChange = { onAction(SettingsAction.OnCrashReportingChange(it)) },
        )
        DeleteAllDataSection(
            onDelete = { onAction(SettingsAction.OnDeleteAllDataClick) },
            enabled = state.accountTask == null,
            isDeleting = state.accountTask == AccountTask.DELETING_ALL_DATA,
        )
        LinkRow(
            text = stringResource(R.string.settings_privacy_policy),
            onClick = { onAction(SettingsAction.OnPrivacyPolicyClick) },
        )
        LinkRow(
            text = stringResource(R.string.settings_licenses),
            onClick = { onAction(SettingsAction.OnLicensesClick) },
        )
        Text(
            text = stringResource(R.string.settings_version, versionName),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodyMedium,
        )
    }
}

/**
 * Opens [url] in a Custom Tab whose bars take [color], so the page sits over the app in its colours
 * and closing it comes straight back. Returns false when no browser can open it, such as when the
 * only one is turned off.
 */
private fun Context.openInCustomTab(url: String, color: Color): Boolean {
    val bars = CustomTabColorSchemeParams.Builder()
        .setToolbarColor(color.toArgb())
        .setNavigationBarColor(color.toArgb())
        .build()
    val scheme = if (color.luminance() < Tokens.DARK_LUMINANCE) {
        CustomTabsIntent.COLOR_SCHEME_DARK
    } else {
        CustomTabsIntent.COLOR_SCHEME_LIGHT
    }
    val tab = CustomTabsIntent.Builder()
        .setDefaultColorSchemeParams(bars)
        .setColorScheme(scheme)
        .setShowTitle(true)
        .build()
    return try {
        tab.launchUrl(this, Uri.parse(url))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

private object Tokens {
    /** Below this luminance the tab's own icons and menus are drawn light, as on a dark theme. */
    const val DARK_LUMINANCE = 0.5f
}

/** The installed app's version name, such as 1.0.0, or an empty string if it has none. */
private fun Context.appVersionName(): String {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
    }
    return info.versionName.orEmpty()
}

@Composable
private fun SettingsScreenPreview(state: SettingsState) {
    AppTheme { SettingsScreen(state = state, versionName = "0.1.0", onAction = {}) }
}

@Preview(name = "Settings", showBackground = true)
@Composable
private fun SettingsPreview() = SettingsScreenPreview(
    SettingsState(isLoading = false, themeMode = ThemeMode.DARK, hapticsEnabled = true),
)

@Preview(name = "Notifications blocked", showBackground = true, heightDp = 1000)
@Composable
private fun NotificationsBlockedPreview() = SettingsScreenPreview(
    SettingsState(
        isLoading = false,
        notificationPermission = PermissionState.PERMANENTLY_DENIED,
    ),
)

@Preview(name = "Loading", showBackground = true)
@Composable
private fun LoadingPreview() = SettingsScreenPreview(SettingsState())

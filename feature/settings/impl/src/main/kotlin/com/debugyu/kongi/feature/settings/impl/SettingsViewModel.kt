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

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.debugyu.kongi.core.credentials.GoogleSignInResult
import com.debugyu.kongi.core.datalayer.ConnectedWatch
import com.debugyu.kongi.core.datalayer.DataLayerError
import com.debugyu.kongi.core.datalayer.WatchConnection
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.fold
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.permissions.mergeRechecked
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.remoteconfig.FeatureFlag
import com.debugyu.kongi.core.remoteconfig.FeatureFlags
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.usecase.DeleteAccountUseCase
import com.debugyu.kongi.domain.account.usecase.DeleteAllDataUseCase
import com.debugyu.kongi.domain.account.usecase.ObserveAccountUseCase
import com.debugyu.kongi.domain.account.usecase.ObserveLastBackupUseCase
import com.debugyu.kongi.domain.account.usecase.SignInWithGoogleUseCase
import com.debugyu.kongi.domain.account.usecase.SignOutUseCase
import com.debugyu.kongi.domain.settings.error.SettingsError
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import com.debugyu.kongi.domain.settings.usecase.SetCrashReportingEnabledUseCase
import com.debugyu.kongi.domain.settings.usecase.SetExactRemindersUseCase
import com.debugyu.kongi.domain.settings.usecase.SetHapticsEnabledUseCase
import com.debugyu.kongi.domain.settings.usecase.SetRemindersEnabledUseCase
import com.debugyu.kongi.domain.settings.usecase.SetThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * The stored settings, and the writes the settings screen asks for.
 *
 * A control shows the stored value, not what was tapped: it moves once the new value is saved,
 * which takes a moment, and stays where it was when saving fails, with a message saying so. The
 * theme changes for the whole app as soon as it is stored, since the activity reads the same
 * settings.
 *
 * Reminders need the notification permission. Turning them on asks for it unless only the system
 * settings can give it, and while they are on without it the screen says so, with a way to ask
 * or to open those settings. The switch itself stays where the user put it either way: each
 * habit's reminder is set, and starts arriving once notifications are allowed.
 *
 * Reminders at their exact minute need the user to allow exact alarms in the system settings. That
 * switch stays where the user put it too, and while the device does not allow them the screen says
 * that reminders come a little later.
 *
 * The watches are read when the screen starts and again each time it comes to the front, so a
 * watch paired in the meantime shows up; one that gets the app shows it at once. A phone without
 * the Wearable API reads as having no watch.
 *
 * The account shows only where signing in is possible: in a build with Firebase, while the cloud
 * backup is not turned off remotely. Signing in starts in the Root, which shows the Google account
 * picker, and finishes here with the account the user picked.
 *
 * Signing out, deleting the account and deleting all data each ask first, since each takes the
 * user's data off the device. Deleting the account also has the user pick their Google account
 * again, which proves who they are. Once the data is gone, the state says so and the Root leaves
 * for onboarding; a failure says why and leaves everything as it was, so the user can try again.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    observeSettings: ObserveSettingsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setHapticsEnabled: SetHapticsEnabledUseCase,
    private val setRemindersEnabled: SetRemindersEnabledUseCase,
    private val setExactReminders: SetExactRemindersUseCase,
    private val setCrashReportingEnabled: SetCrashReportingEnabledUseCase,
    private val watchConnection: WatchConnection,
    observeAccount: ObserveAccountUseCase,
    private val signInWithGoogle: SignInWithGoogleUseCase,
    private val signOut: SignOutUseCase,
    private val deleteAccount: DeleteAccountUseCase,
    private val deleteAllData: DeleteAllDataUseCase,
    private val observeLastBackup: ObserveLastBackupUseCase,
    featureFlags: FeatureFlags,
    private val clock: AppClock,
) : ViewModel() {

    private val userMessage = MutableStateFlow<UiText?>(null)
    private val permission = MutableStateFlow(ReminderPermissions())
    private val watchChecks = MutableStateFlow(0)
    private val installingWatchId = MutableStateFlow<String?>(null)
    private val accountTask = MutableStateFlow<AccountTask?>(null)
    private val confirmation = MutableStateFlow<SettingsConfirmation?>(null)
    private val isDataDeleted = MutableStateFlow(false)

    // The watch and the account keep their last value while the screen is away. Coming back reads
    // them again but shows what they showed until then: a placeholder would hide the account for a
    // moment, shortening the screen and losing the user's place in it. Only the first visit shows
    // the settings while they are still being read.
    private val watch: StateFlow<WatchStatus> = watchChecks
        .flatMapLatest { watchConnection.observeWatches() }
        .map { it.toWatchStatus() }
        .catch { e ->
            Timber.e(e, "워치 연결 상태를 읽지 못했어요")
            emit(WatchStatus.CheckFailed)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), WatchStatus.Checking)

    private val account: StateFlow<AccountStatus> = combine(
        featureFlags.observe(FeatureFlag.CLOUD_BACKUP),
        observeAccount(),
    ) { backupEnabled, account ->
        account.takeIf { backupEnabled }
    }
        .flatMapLatest { it.toAccountStatus() }
        .catch { e ->
            Timber.e(e, "계정 상태를 읽지 못했어요")
            emit(AccountStatus.Hidden)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), AccountStatus.Hidden)

    private val links: Flow<Links> = combine(
        watch,
        installingWatchId,
        account,
        accountTask,
        ::Links,
    )

    private val questions: Flow<Questions> = combine(confirmation, isDataDeleted, ::Questions)

    val state: StateFlow<SettingsState> = combine(
        observeSettings().catch { e ->
            Timber.e(e, "설정을 불러오지 못해서 기본값을 보여 줘요")
            emit(AppSettings())
        },
        userMessage,
        permission,
        links,
        questions,
    ) { settings, message, permission, links, questions ->
        SettingsState(
            isLoading = false,
            themeMode = settings.themeMode,
            hapticsEnabled = settings.hapticsEnabled,
            remindersEnabled = settings.remindersEnabled,
            exactReminders = settings.exactReminders,
            crashReportingEnabled = settings.crashReportingEnabled,
            notificationPermission = permission.state,
            areExactAlarmsAllowed = permission.areExactAlarmsAllowed,
            isPermissionRequestPending = permission.isRequestPending,
            isRequestingPermission = permission.isRequesting,
            watch = links.watch,
            installingWatchId = links.installingWatchId,
            account = links.account,
            accountTask = links.accountTask,
            confirmation = questions.confirmation,
            isDataDeleted = questions.isDataDeleted,
            userMessage = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SettingsState(),
    )

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.OnThemeModeClick -> write("테마") { setThemeMode(action.mode) }

            is SettingsAction.OnHapticsChange -> write("진동") { setHapticsEnabled(action.enabled) }

            is SettingsAction.OnRemindersChange -> {
                write("리마인더") { setRemindersEnabled(action.enabled) }
                if (action.enabled) askForPermission()
            }

            is SettingsAction.OnExactRemindersChange -> write("제시간에 받기") {
                setExactReminders(action.enabled)
            }

            is SettingsAction.OnExactAlarmsRechecked -> permission.update {
                it.copy(areExactAlarmsAllowed = action.allowed)
            }

            is SettingsAction.OnCrashReportingChange -> write("크래시 리포트") {
                setCrashReportingEnabled(action.enabled)
            }

            SettingsAction.OnAllowNotificationsClick -> askForPermission()

            SettingsAction.OnPermissionRequestLaunched -> permission.update {
                it.copy(isRequestPending = false, isRequesting = true)
            }

            is SettingsAction.OnPermissionResult -> {
                Timber.i("알림 권한 요청 결과: %s", action.state)
                permission.update { it.copy(state = action.state, isRequesting = false) }
            }

            is SettingsAction.OnPermissionRechecked -> permission.update {
                it.copy(
                    state = it.state?.mergeRechecked(action.state) ?: action.state,
                    isRequesting = false,
                )
            }

            SettingsAction.OnWatchRecheck -> watchChecks.update { it + 1 }

            is SettingsAction.OnInstallOnWatchClick -> installOnWatch(action.watchId)

            SettingsAction.OnSignInClick -> startTask(AccountTask.SIGNING_IN)

            is SettingsAction.OnGoogleSignInResult -> onGoogleSignInResult(action.result)

            SettingsAction.OnSignOutClick -> ask(SettingsConfirmation.SIGN_OUT)

            SettingsAction.OnDeleteAccountClick -> ask(SettingsConfirmation.DELETE_ACCOUNT)

            SettingsAction.OnDeleteAllDataClick -> ask(SettingsConfirmation.DELETE_ALL_DATA)

            SettingsAction.OnSignOutConfirm -> confirm(AccountTask.SIGNING_OUT) {
                endTask(signOut(), failureMessage = R.string.settings_sign_out_failed)
            }

            // The deletion goes on once the Root's account picker answers.
            SettingsAction.OnDeleteAccountConfirm -> {
                confirmation.value = null
                startTask(AccountTask.DELETING_ACCOUNT)
            }

            SettingsAction.OnDeleteAllDataConfirm -> confirm(AccountTask.DELETING_ALL_DATA) {
                endTask(deleteAllData(), failureMessage = R.string.settings_delete_failed)
            }

            SettingsAction.OnConfirmationDismiss -> confirmation.value = null

            SettingsAction.OnDataDeletedHandled -> isDataDeleted.value = false

            SettingsAction.OnMessageShown -> userMessage.value = null

            SettingsAction.OnLinkOpenFailed ->
                userMessage.value = UiText.StringResource(R.string.settings_link_open_failed)

            SettingsAction.OnOpenNotificationSettingsClick,
            SettingsAction.OnOpenExactAlarmSettingsClick,
            SettingsAction.OnLicensesClick,
            SettingsAction.OnPrivacyPolicyClick,
            SettingsAction.OnBackClick,
            -> Unit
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

    private fun installOnWatch(watchId: String) {
        if (installingWatchId.value != null) return
        installingWatchId.value = watchId
        viewModelScope.launch { openStoreOnWatch(watchId) }
    }

    /** A function of its own, so the log lines carry the ViewModel's name as their tag. */
    private suspend fun openStoreOnWatch(watchId: String) {
        watchConnection.installApp(watchId).fold(
            onSuccess = {
                Timber.i("워치에서 앱 설치 화면을 열었어요")
                userMessage.value = UiText.StringResource(R.string.settings_watch_install_opened)
            },
            onFailure = { error ->
                Timber.w("워치에서 앱 설치 화면을 열지 못했어요 (오류=%s)", error)
                userMessage.value = UiText.StringResource(R.string.settings_watch_install_failed)
            },
        )
        installingWatchId.value = null
    }

    /** Starts [task] unless another one is under way, and says whether it started. */
    private fun startTask(task: AccountTask): Boolean =
        accountTask.compareAndSet(expect = null, update = task)

    /** Asks [question] unless something is already being done with the account. */
    private fun ask(question: SettingsConfirmation) {
        if (accountTask.value == null) confirmation.value = question
    }

    /** Closes the question and starts [task], running [work] for it. */
    private fun confirm(task: AccountTask, work: suspend () -> Unit) {
        confirmation.value = null
        if (startTask(task)) viewModelScope.launch { work() }
    }

    /**
     * Ends the task with [outcome]: once the data is gone, the Root leaves the settings; a failure
     * is shown with [failureMessage], or a more precise message for the error.
     */
    private fun endTask(outcome: EmptyOutcome<AccountError>, @StringRes failureMessage: Int) {
        outcome.fold(
            onSuccess = { isDataDeleted.value = true },
            onFailure = { error ->
                Timber.w("계정 작업에 실패했어요 (작업=%s, 오류=%s)", accountTask.value, error)
                userMessage.value = UiText.StringResource(
                    when (error) {
                        AccountError.NO_INTERNET -> R.string.settings_delete_offline
                        AccountError.WRONG_ACCOUNT -> R.string.settings_delete_wrong_account
                        AccountError.STORAGE -> R.string.settings_delete_storage_failed
                        AccountError.UNKNOWN -> failureMessage
                    },
                )
            },
        )
        accountTask.value = null
    }

    private fun onGoogleSignInResult(result: GoogleSignInResult) {
        Timber.i("Google 계정 선택 결과: %s", result)
        if (accountTask.value == AccountTask.DELETING_ACCOUNT) {
            onDeletionConfirmed(result)
            return
        }
        when (result) {
            is GoogleSignInResult.Success -> viewModelScope.launch {
                signIn(GoogleIdToken(result.idToken))
            }

            GoogleSignInResult.Cancelled -> accountTask.value = null

            GoogleSignInResult.NoAccount -> endSignIn(R.string.settings_sign_in_no_account)

            GoogleSignInResult.Unavailable -> endSignIn(R.string.settings_sign_in_unavailable)

            GoogleSignInResult.Failed -> endSignIn(R.string.settings_sign_in_failed)
        }
    }

    private suspend fun signIn(token: GoogleIdToken) {
        signInWithGoogle(token).fold(
            onSuccess = { accountTask.value = null },
            onFailure = { error ->
                endSignIn(
                    when (error) {
                        AccountError.NO_INTERNET -> R.string.settings_sign_in_offline

                        AccountError.WRONG_ACCOUNT,
                        AccountError.STORAGE,
                        AccountError.UNKNOWN,
                        -> R.string.settings_sign_in_failed
                    },
                )
            },
        )
    }

    /** Ends a sign-in that did not work out, saying why with [message]. */
    private fun endSignIn(@StringRes message: Int) {
        userMessage.value = UiText.StringResource(message)
        accountTask.value = null
    }

    /** Deletes the account once the picked account proves who the user is. */
    private fun onDeletionConfirmed(result: GoogleSignInResult) {
        when (result) {
            is GoogleSignInResult.Success -> viewModelScope.launch {
                endTask(
                    deleteAccount(GoogleIdToken(result.idToken)),
                    failureMessage = R.string.settings_delete_failed,
                )
            }

            GoogleSignInResult.Cancelled -> accountTask.value = null

            GoogleSignInResult.NoAccount,
            GoogleSignInResult.Unavailable,
            GoogleSignInResult.Failed,
            -> {
                userMessage.value = UiText.StringResource(R.string.settings_delete_unconfirmed)
                accountTask.value = null
            }
        }
    }

    private fun write(setting: String, save: suspend () -> EmptyOutcome<SettingsError>) {
        viewModelScope.launch {
            save().onFailure { error ->
                Timber.w("%s 설정을 저장하지 못했어요 (오류=%s)", setting, error)
                userMessage.value = UiText.StringResource(R.string.settings_save_failed)
            }
        }
    }

    private fun Outcome<List<ConnectedWatch>, DataLayerError>.toWatchStatus(): WatchStatus = fold(
        onSuccess = { watches ->
            if (watches.isEmpty()) WatchStatus.NoWatch else WatchStatus.Connected(watches)
        },
        onFailure = { error ->
            when (error) {
                DataLayerError.UNAVAILABLE -> WatchStatus.NoWatch
                DataLayerError.FAILED -> WatchStatus.CheckFailed
            }
        },
    )

    /** Null while the backup is turned off remotely. */
    private fun AccountState?.toAccountStatus(): Flow<AccountStatus> = when (this) {
        null, AccountState.Unavailable -> flowOf(AccountStatus.Hidden)

        AccountState.SignedOut -> flowOf(AccountStatus.SignedOut)

        is AccountState.SignedIn -> observeLastBackup(account.userId).map { lastBackup ->
            AccountStatus.SignedIn(
                email = account.email,
                lastBackup = lastBackup?.atZone(clock.zone())?.toLocalDateTime(),
            )
        }
    }

    /** What the settings show about the watch and the account. */
    private data class Links(
        val watch: WatchStatus,
        val installingWatchId: String?,
        val account: AccountStatus,
        val accountTask: AccountTask?,
    )

    /** The question the settings ask, and whether the data is gone. */
    private data class Questions(
        val confirmation: SettingsConfirmation?,
        val isDataDeleted: Boolean,
    )

    /**
     * The notification permission and the request for it, and whether exact alarms are allowed, as
     * [SettingsState] shows them.
     */
    private data class ReminderPermissions(
        val state: PermissionState? = null,
        val areExactAlarmsAllowed: Boolean? = null,
        val isRequestPending: Boolean = false,
        val isRequesting: Boolean = false,
    )

    private companion object {
        /** Keeps the state through a configuration change. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

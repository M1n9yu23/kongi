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

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.each
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.credentials.GoogleSignInResult
import com.debugyu.kongi.core.datalayer.ConnectedWatch
import com.debugyu.kongi.core.datalayer.DataLayerError
import com.debugyu.kongi.core.datalayer.FakeWatchConnection
import com.debugyu.kongi.core.datalayer.WatchConnection
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.remoteconfig.FakeFeatureFlags
import com.debugyu.kongi.core.remoteconfig.FeatureFlag
import com.debugyu.kongi.domain.account.FakeCloudBackupParticipant
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.Account
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.FakeAccountRepository
import com.debugyu.kongi.domain.account.usecase.DeleteAccountUseCase
import com.debugyu.kongi.domain.account.usecase.DeleteAllDataUseCase
import com.debugyu.kongi.domain.account.usecase.ObserveAccountUseCase
import com.debugyu.kongi.domain.account.usecase.ObserveLastBackupUseCase
import com.debugyu.kongi.domain.account.usecase.SignInWithGoogleUseCase
import com.debugyu.kongi.domain.account.usecase.SignOutUseCase
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import com.debugyu.kongi.domain.settings.repository.SettingsRepository
import com.debugyu.kongi.domain.settings.usecase.ObserveSettingsUseCase
import com.debugyu.kongi.domain.settings.usecase.SetCrashReportingEnabledUseCase
import com.debugyu.kongi.domain.settings.usecase.SetExactRemindersUseCase
import com.debugyu.kongi.domain.settings.usecase.SetHapticsEnabledUseCase
import com.debugyu.kongi.domain.settings.usecase.SetRemindersEnabledUseCase
import com.debugyu.kongi.domain.settings.usecase.SetThemeModeUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
internal class SettingsViewModelTest {

    private val settings = FakeSettingsRepository(
        AppSettings(themeMode = ThemeMode.DARK, hapticsEnabled = true),
    )

    private val watches = FakeWatchConnection()

    private val accounts = FakeAccountRepository()

    private val flags = FakeFeatureFlags()

    private val backups = FakeCloudBackupParticipant()

    private val clock = FakeAppClock(Instant.parse("2026-12-14T05:00:00Z"), ZoneId.of("Asia/Seoul"))

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel(
        repository: SettingsRepository = settings,
        watchConnection: WatchConnection = watches,
    ) = SettingsViewModel(
        observeSettings = ObserveSettingsUseCase(repository),
        setThemeMode = SetThemeModeUseCase(repository),
        setHapticsEnabled = SetHapticsEnabledUseCase(repository),
        setRemindersEnabled = SetRemindersEnabledUseCase(repository),
        setExactReminders = SetExactRemindersUseCase(repository),
        setCrashReportingEnabled = SetCrashReportingEnabledUseCase(repository),
        watchConnection = watchConnection,
        observeAccount = ObserveAccountUseCase(accounts),
        signInWithGoogle = SignInWithGoogleUseCase(accounts),
        signOut = SignOutUseCase(accounts),
        deleteAccount = DeleteAccountUseCase(accounts),
        deleteAllData = DeleteAllDataUseCase(accounts),
        observeLastBackup = ObserveLastBackupUseCase(setOf(backups)),
        featureFlags = flags,
        clock = clock,
    )

    private fun TestScope.viewModel(
        repository: SettingsRepository = settings,
        watchConnection: WatchConnection = watches,
    ): SettingsViewModel {
        val viewModel = newViewModel(repository, watchConnection)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        return viewModel
    }

    /** Shows the screen, then leaves it for longer than the state is kept for. */
    private fun TestScope.leaveAndComeBack(viewModel: SettingsViewModel) {
        val visit = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        visit.cancel()
        advanceTimeBy(AWAY_MILLIS)
    }

    @Test
    fun state_beforeCollection_isLoading() {
        assertThat(newViewModel().state.value.isLoading).isTrue()
    }

    @Test
    fun state_settingsRead_showsStoredValues() = runTest {
        assertThat(viewModel().state.value).isEqualTo(
            SettingsState(
                isLoading = false,
                themeMode = ThemeMode.DARK,
                hapticsEnabled = true,
                watch = WatchStatus.NoWatch,
                account = AccountStatus.SignedOut,
            ),
        )
    }

    @Test
    fun state_settingsFailToRead_showsDefaults() = runTest {
        val broken = object : SettingsRepository by settings {
            override fun observeSettings(): Flow<AppSettings> = flow { throw IOException("읽기 실패") }
        }

        assertThat(viewModel(broken).state.value).isEqualTo(
            SettingsState(
                isLoading = false,
                themeMode = ThemeMode.SYSTEM,
                hapticsEnabled = true,
                watch = WatchStatus.NoWatch,
                account = AccountStatus.SignedOut,
            ),
        )
    }

    @Test
    fun themeModeClick_saved_storesAndShowsIt() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnThemeModeClick(ThemeMode.LIGHT))

        assertThat(settings.settings.value.themeMode).isEqualTo(ThemeMode.LIGHT)
        assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.LIGHT)
    }

    @Test
    fun hapticsChange_saved_storesAndShowsIt() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnHapticsChange(enabled = false))

        assertThat(settings.settings.value.hapticsEnabled).isFalse()
        assertThat(viewModel.state.value.hapticsEnabled).isFalse()
    }

    @Test
    fun crashReportingChange_saved_storesAndShowsIt() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnCrashReportingChange(enabled = false))

        assertThat(settings.settings.value.crashReportingEnabled).isFalse()
        assertThat(viewModel.state.value.crashReportingEnabled).isFalse()
    }

    @Test
    fun crashReportingChange_saveFails_keepsOldValueAndSaysSo() = runTest {
        val viewModel = viewModel()
        settings.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(SettingsAction.OnCrashReportingChange(enabled = false))

        assertThat(viewModel.state.value.crashReportingEnabled).isTrue()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_save_failed))
    }

    @Test
    fun themeModeClick_saveFails_keepsOldValueAndSaysSo() = runTest {
        val viewModel = viewModel()
        settings.writeFailure = DataError.Local.DISK_FULL

        viewModel.onAction(SettingsAction.OnThemeModeClick(ThemeMode.LIGHT))

        assertThat(viewModel.state.value.themeMode).isEqualTo(ThemeMode.DARK)
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_save_failed))
    }

    @Test
    fun hapticsChange_saveFails_keepsOldValueAndSaysSo() = runTest {
        val viewModel = viewModel()
        settings.writeFailure = DataError.Local.UNKNOWN

        viewModel.onAction(SettingsAction.OnHapticsChange(enabled = false))

        assertThat(viewModel.state.value.hapticsEnabled).isTrue()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_save_failed))
    }

    @Test
    fun messageShown_afterFailure_clearsMessage() = runTest {
        val viewModel = viewModel()
        settings.writeFailure = DataError.Local.UNKNOWN
        viewModel.onAction(SettingsAction.OnHapticsChange(enabled = false))

        viewModel.onAction(SettingsAction.OnMessageShown)

        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun linkOpenFailed_saysThePageCouldNotOpen() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnLinkOpenFailed)

        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_link_open_failed))
    }

    @Test
    fun remindersChange_off_storesItWithoutAsking() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.NOT_DETERMINED))

        viewModel.onAction(SettingsAction.OnRemindersChange(enabled = false))

        assertThat(settings.settings.value.remindersEnabled).isFalse()
        assertThat(viewModel.state.value.isPermissionRequestPending).isFalse()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isFalse()
    }

    @Test
    fun remindersChange_onWithoutPermission_storesItAndAsks() = runTest {
        settings.settings.value = AppSettings(remindersEnabled = false)
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.NOT_DETERMINED))

        viewModel.onAction(SettingsAction.OnRemindersChange(enabled = true))

        assertThat(settings.settings.value.remindersEnabled).isTrue()
        assertThat(viewModel.state.value.isPermissionRequestPending).isTrue()
    }

    @Test
    fun remindersChange_onWithPermission_doesNotAsk() = runTest {
        settings.settings.value = AppSettings(remindersEnabled = false)
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.GRANTED))

        viewModel.onAction(SettingsAction.OnRemindersChange(enabled = true))

        assertThat(viewModel.state.value.isPermissionRequestPending).isFalse()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isFalse()
    }

    @Test
    fun remindersChange_onPermanentlyDenied_doesNotAskButShowsTheNotice() = runTest {
        settings.settings.value = AppSettings(remindersEnabled = false)
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionResult(PermissionState.PERMANENTLY_DENIED))

        viewModel.onAction(SettingsAction.OnRemindersChange(enabled = true))

        assertThat(viewModel.state.value.isPermissionRequestPending).isFalse()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isTrue()
    }

    @Test
    fun exactRemindersChange_deviceDoesNotAllow_storesItAndSaysSo() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnExactAlarmsRechecked(allowed = false))
        assertThat(viewModel.state.value.isExactAlarmNoticeVisible).isFalse()

        viewModel.onAction(SettingsAction.OnExactRemindersChange(enabled = true))
        assertThat(settings.settings.value.exactReminders).isTrue()
        assertThat(viewModel.state.value.isExactAlarmNoticeVisible).isTrue()

        viewModel.onAction(SettingsAction.OnExactAlarmsRechecked(allowed = true))
        assertThat(viewModel.state.value.isExactAlarmNoticeVisible).isFalse()
    }

    @Test
    fun exactAlarmNotice_notificationsNotAllowed_waitsBehindThatNotice() = runTest {
        settings.settings.value = AppSettings(exactReminders = true)
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnExactAlarmsRechecked(allowed = false))

        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.DENIED))

        assertThat(viewModel.state.value.isNotificationNoticeVisible).isTrue()
        assertThat(viewModel.state.value.isExactAlarmNoticeVisible).isFalse()
    }

    @Test
    fun state_beforePermissionIsChecked_hidesTheNotice() = runTest {
        assertThat(viewModel().state.value.isNotificationNoticeVisible).isFalse()
    }

    @Test
    fun allowNotificationsClick_runsOneRequestAtATime() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.DENIED))

        viewModel.onAction(SettingsAction.OnAllowNotificationsClick)
        viewModel.onAction(SettingsAction.OnPermissionRequestLaunched)
        viewModel.onAction(SettingsAction.OnAllowNotificationsClick)

        assertThat(viewModel.state.value.isPermissionRequestPending).isFalse()
        assertThat(viewModel.state.value.isRequestingPermission).isTrue()
    }

    @Test
    fun permissionResult_granted_hidesTheNotice() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.NOT_DETERMINED))
        viewModel.onAction(SettingsAction.OnAllowNotificationsClick)
        viewModel.onAction(SettingsAction.OnPermissionRequestLaunched)

        viewModel.onAction(SettingsAction.OnPermissionResult(PermissionState.GRANTED))

        assertThat(viewModel.state.value.isRequestingPermission).isFalse()
        assertThat(viewModel.state.value.isNotificationNoticeVisible).isFalse()
    }

    @Test
    fun permissionRechecked_afterPermanentRefusal_keepsIt() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionResult(PermissionState.PERMANENTLY_DENIED))

        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.NOT_DETERMINED))

        assertThat(viewModel.state.value.notificationPermission)
            .isEqualTo(PermissionState.PERMANENTLY_DENIED)
    }

    @Test
    fun permissionRechecked_grantedInSystemSettings_hidesTheNotice() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnPermissionResult(PermissionState.PERMANENTLY_DENIED))

        viewModel.onAction(SettingsAction.OnPermissionRechecked(PermissionState.GRANTED))

        assertThat(viewModel.state.value.isNotificationNoticeVisible).isFalse()
    }

    @Test
    fun state_backAfterTheScreenStopped_keepsShowingTheWatchAndTheAccount() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        watches.watches.value = Outcome.Success(listOf(WATCH_WITH_APP))
        val viewModel = newViewModel()
        leaveAndComeBack(viewModel)

        val seen = mutableListOf<SettingsState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.toList(seen)
        }

        assertThat(seen.map { it.account })
            .each { it.isEqualTo(AccountStatus.SignedIn(ACCOUNT.email)) }
        assertThat(seen.map { it.watch })
            .each { it.isEqualTo(WatchStatus.Connected(listOf(WATCH_WITH_APP))) }
    }

    @Test
    fun state_backAfterTheScreenStopped_readsTheWatchesAgain() = runTest {
        val viewModel = newViewModel()
        leaveAndComeBack(viewModel)
        watches.watches.value = Outcome.Success(listOf(WATCH_WITH_APP))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }

        assertThat(watches.collections).isEqualTo(2)
        assertThat(viewModel.state.value.watch)
            .isEqualTo(WatchStatus.Connected(listOf(WATCH_WITH_APP)))
    }

    @Test
    fun watch_watchesNotReadYet_showsTheSettingsWhileChecking() = runTest {
        val pending = object : WatchConnection by watches {
            override fun observeWatches(): Flow<Outcome<List<ConnectedWatch>, DataLayerError>> =
                emptyFlow()
        }
        val viewModel = viewModel(watchConnection = pending)

        assertThat(viewModel.state.value.isLoading).isFalse()
        assertThat(viewModel.state.value.watch).isEqualTo(WatchStatus.Checking)
    }

    @Test
    fun watch_watchesInTouch_listsThem() = runTest {
        watches.watches.value = Outcome.Success(listOf(WATCH_WITH_APP, WATCH_WITHOUT_APP))

        assertThat(viewModel().state.value.watch)
            .isEqualTo(WatchStatus.Connected(listOf(WATCH_WITH_APP, WATCH_WITHOUT_APP)))
    }

    @Test
    fun watch_noWearableApi_showsNoWatch() = runTest {
        watches.watches.value = Outcome.Failure(DataLayerError.UNAVAILABLE)

        assertThat(viewModel().state.value.watch).isEqualTo(WatchStatus.NoWatch)
    }

    @Test
    fun watch_readFails_saysSo() = runTest {
        watches.watches.value = Outcome.Failure(DataLayerError.FAILED)

        assertThat(viewModel().state.value.watch).isEqualTo(WatchStatus.CheckFailed)
    }

    @Test
    fun watch_appInstalledOnTheWatch_showsItAtOnce() = runTest {
        watches.watches.value = Outcome.Success(listOf(WATCH_WITHOUT_APP))
        val viewModel = viewModel()

        watches.watches.value = Outcome.Success(listOf(WATCH_WITHOUT_APP.copy(hasApp = true)))

        assertThat(viewModel.state.value.watch)
            .isEqualTo(WatchStatus.Connected(listOf(WATCH_WITHOUT_APP.copy(hasApp = true))))
    }

    @Test
    fun watchRecheck_screenBack_readsTheWatchesAgain() = runTest {
        val viewModel = viewModel()
        val before = watches.collections

        viewModel.onAction(SettingsAction.OnWatchRecheck)

        assertThat(watches.collections).isEqualTo(before + 1)
    }

    @Test
    fun installOnWatchClick_storeOpens_asksToFinishOnTheWatch() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnInstallOnWatchClick(WATCH_WITHOUT_APP.id))

        assertThat(watches.installRequests).containsExactly(WATCH_WITHOUT_APP.id)
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_watch_install_opened))
        assertThat(viewModel.state.value.installingWatchId).isNull()
    }

    @Test
    fun installOnWatchClick_storeFailsToOpen_saysSo() = runTest {
        watches.installFailure = DataLayerError.FAILED
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnInstallOnWatchClick(WATCH_WITHOUT_APP.id))

        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_watch_install_failed))
        assertThat(viewModel.state.value.installingWatchId).isNull()
    }

    @Test
    fun installOnWatchClick_whileOpening_ignoresTheSecondTap() = runTest {
        val opening = CompletableDeferred<Unit>()
        val slow = object : WatchConnection by watches {
            override suspend fun installApp(watchId: String): EmptyOutcome<DataLayerError> {
                opening.await()
                return watches.installApp(watchId)
            }
        }
        val viewModel = viewModel(watchConnection = slow)

        viewModel.onAction(SettingsAction.OnInstallOnWatchClick(WATCH_WITHOUT_APP.id))
        assertThat(viewModel.state.value.installingWatchId).isEqualTo(WATCH_WITHOUT_APP.id)
        viewModel.onAction(SettingsAction.OnInstallOnWatchClick(WATCH_WITHOUT_APP.id))
        opening.complete(Unit)

        assertThat(watches.installRequests).containsExactly(WATCH_WITHOUT_APP.id)
    }

    @Test
    fun account_signedOut_offersToSignIn() = runTest {
        assertThat(viewModel().state.value.account).isEqualTo(AccountStatus.SignedOut)
    }

    @Test
    fun account_signedIn_namesTheAccount() = runTest {
        accounts.state.value = AccountState.SignedIn(Account(UserId("u"), email = "a@example.com"))

        assertThat(viewModel().state.value.account)
            .isEqualTo(AccountStatus.SignedIn("a@example.com"))
    }

    @Test
    fun account_signedInAndBackedUp_saysWhenInTheDevicesZone() = runTest {
        val user = UserId("u")
        accounts.state.value = AccountState.SignedIn(Account(user, email = "a@example.com"))
        val viewModel = viewModel()

        backups.syncStates.value = mapOf(
            user to BackupSyncState(Instant.parse("2026-12-14T05:05:00Z"), isUpToDate = true),
        )

        assertThat(viewModel.state.value.account).isEqualTo(
            AccountStatus.SignedIn("a@example.com", LocalDateTime.of(2026, 12, 14, 14, 5)),
        )
    }

    @Test
    fun account_buildCannotSignIn_isHidden() = runTest {
        accounts.state.value = AccountState.Unavailable

        assertThat(viewModel().state.value.account).isEqualTo(AccountStatus.Hidden)
    }

    @Test
    fun account_backupTurnedOffRemotely_isHiddenEvenWhenSignedIn() = runTest {
        accounts.state.value = AccountState.SignedIn(Account(UserId("u"), email = null))
        val viewModel = viewModel()

        flags.set(FeatureFlag.CLOUD_BACKUP, enabled = false)

        assertThat(viewModel.state.value.account).isEqualTo(AccountStatus.Hidden)
    }

    @Test
    fun signIn_accountPicked_signsInAndNamesTheAccount() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnSignInClick)
        assertThat(viewModel.state.value.accountTask).isEqualTo(AccountTask.SIGNING_IN)
        viewModel.onAction(
            SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Success("token")),
        )

        assertThat(accounts.tokens).containsExactly(GoogleIdToken("token"))
        assertThat(viewModel.state.value.account)
            .isEqualTo(AccountStatus.SignedIn(accounts.signInAccount.email))
        assertThat(viewModel.state.value.accountTask).isNull()
        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun signIn_offline_saysSoAndStaysSignedOut() = runTest {
        accounts.signInFailure = AccountError.NO_INTERNET
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnSignInClick)
        viewModel.onAction(
            SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Success("token")),
        )

        assertThat(viewModel.state.value.account).isEqualTo(AccountStatus.SignedOut)
        assertThat(viewModel.state.value.accountTask).isNull()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_sign_in_offline))
    }

    @Test
    fun signIn_pickerClosed_endsQuietly() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnSignInClick)
        viewModel.onAction(SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Cancelled))

        assertThat(accounts.tokens).isEmpty()
        assertThat(viewModel.state.value.accountTask).isNull()
        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun signIn_noGoogleAccountOnDevice_asksToAddOne() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnSignInClick)
        viewModel.onAction(SettingsAction.OnGoogleSignInResult(GoogleSignInResult.NoAccount))

        assertThat(viewModel.state.value.accountTask).isNull()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_sign_in_no_account))
    }

    @Test
    fun signOut_confirmed_signsOutAndLeavesForOnboarding() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnSignOutClick)
        assertThat(viewModel.state.value.confirmation).isEqualTo(SettingsConfirmation.SIGN_OUT)
        viewModel.onAction(SettingsAction.OnSignOutConfirm)

        val state = viewModel.state.value
        assertThat(state.confirmation).isNull()
        assertThat(state.accountTask).isNull()
        assertThat(state.isDataDeleted).isTrue()
        assertThat(state.account).isEqualTo(AccountStatus.SignedOut)
        viewModel.onAction(SettingsAction.OnDataDeletedHandled)
        assertThat(viewModel.state.value.isDataDeleted).isFalse()
    }

    @Test
    fun signOut_dismissed_doesNothing() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnSignOutClick)
        viewModel.onAction(SettingsAction.OnConfirmationDismiss)

        assertThat(viewModel.state.value.confirmation).isNull()
        assertThat(viewModel.state.value.account).isInstanceOf(AccountStatus.SignedIn::class)
        assertThat(viewModel.state.value.isDataDeleted).isFalse()
    }

    @Test
    fun signOut_deviceDataNotDeleted_saysSoAndStaysSignedIn() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        accounts.signOutFailure = AccountError.STORAGE
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnSignOutClick)
        viewModel.onAction(SettingsAction.OnSignOutConfirm)

        assertThat(viewModel.state.value.isDataDeleted).isFalse()
        assertThat(viewModel.state.value.accountTask).isNull()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_delete_storage_failed))
    }

    @Test
    fun deleteAccount_confirmedWithTheAccount_deletesAndLeavesForOnboarding() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnDeleteAccountClick)
        viewModel.onAction(SettingsAction.OnDeleteAccountConfirm)
        assertThat(viewModel.state.value.accountTask).isEqualTo(AccountTask.DELETING_ACCOUNT)
        viewModel.onAction(
            SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Success("token")),
        )

        assertThat(accounts.deleteAccountTokens).containsExactly(GoogleIdToken("token"))
        // A deletion is not a sign-in.
        assertThat(accounts.tokens).isEmpty()
        assertThat(viewModel.state.value.isDataDeleted).isTrue()
        assertThat(viewModel.state.value.accountTask).isNull()
    }

    @Test
    fun deleteAccount_anotherAccountPicked_saysSo() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        accounts.deleteAccountFailure = AccountError.WRONG_ACCOUNT
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnDeleteAccountClick)
        viewModel.onAction(SettingsAction.OnDeleteAccountConfirm)
        viewModel.onAction(
            SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Success("token")),
        )

        assertThat(viewModel.state.value.isDataDeleted).isFalse()
        assertThat(viewModel.state.value.accountTask).isNull()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_delete_wrong_account))
    }

    @Test
    fun deleteAccount_offline_saysSo() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        accounts.deleteAccountFailure = AccountError.NO_INTERNET
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnDeleteAccountClick)
        viewModel.onAction(SettingsAction.OnDeleteAccountConfirm)
        viewModel.onAction(
            SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Success("token")),
        )

        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_delete_offline))
    }

    @Test
    fun deleteAccount_pickerClosed_deletesNothing() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnDeleteAccountClick)
        viewModel.onAction(SettingsAction.OnDeleteAccountConfirm)
        viewModel.onAction(SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Cancelled))

        assertThat(accounts.deleteAccountTokens).isEmpty()
        assertThat(viewModel.state.value.accountTask).isNull()
        assertThat(viewModel.state.value.userMessage).isNull()
    }

    @Test
    fun deleteAccount_pickerFailed_saysTheAccountWasNotConfirmed() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnDeleteAccountClick)
        viewModel.onAction(SettingsAction.OnDeleteAccountConfirm)
        viewModel.onAction(SettingsAction.OnGoogleSignInResult(GoogleSignInResult.Failed))

        assertThat(accounts.deleteAccountTokens).isEmpty()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_delete_unconfirmed))
    }

    @Test
    fun deleteAllData_confirmed_deletesAndLeavesForOnboarding() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnDeleteAllDataClick)
        assertThat(viewModel.state.value.confirmation)
            .isEqualTo(SettingsConfirmation.DELETE_ALL_DATA)
        viewModel.onAction(SettingsAction.OnDeleteAllDataConfirm)

        assertThat(accounts.deleteAllDataCalls).isEqualTo(1)
        assertThat(viewModel.state.value.isDataDeleted).isTrue()
    }

    @Test
    fun deleteAllData_backupUnreachable_saysSoAndKeepsTheData() = runTest {
        accounts.deleteAllDataFailure = AccountError.NO_INTERNET
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.OnDeleteAllDataClick)
        viewModel.onAction(SettingsAction.OnDeleteAllDataConfirm)

        assertThat(viewModel.state.value.isDataDeleted).isFalse()
        assertThat(viewModel.state.value.userMessage)
            .isEqualTo(UiText.StringResource(R.string.settings_delete_offline))
    }

    @Test
    fun questions_whileATaskRuns_areNotAsked() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.OnDeleteAccountClick)
        viewModel.onAction(SettingsAction.OnDeleteAccountConfirm)

        viewModel.onAction(SettingsAction.OnDeleteAllDataClick)
        viewModel.onAction(SettingsAction.OnSignOutClick)

        assertThat(viewModel.state.value.confirmation).isNull()
        assertThat(viewModel.state.value.accountTask).isEqualTo(AccountTask.DELETING_ACCOUNT)
    }

    private companion object {
        /** Longer than the five seconds the state is kept for once the screen stops. */
        const val AWAY_MILLIS = 6_000L

        val ACCOUNT = Account(UserId("user-1"), email = "kongi@example.com")
        val WATCH_WITH_APP = ConnectedWatch(id = "node-a", name = "Watch A", hasApp = true)
        val WATCH_WITHOUT_APP = ConnectedWatch(id = "node-b", name = "Watch B", hasApp = false)
    }
}

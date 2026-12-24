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

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.datalayer.ConnectedWatch
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.domain.settings.model.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What the settings send when tapped, and what screen readers hear, in Korean. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko")
internal class SettingsScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<SettingsAction>()

    private fun show(state: SettingsState) {
        composeRule.setContent {
            AppTheme {
                SettingsScreen(state = state, versionName = "0.1.0", onAction = {
                    actions +=
                        it
                })
            }
        }
    }

    @Test
    fun themeTile_tapped_asksForThatTheme() {
        show(SettingsState(isLoading = false, themeMode = ThemeMode.SYSTEM))
        composeRule.onNodeWithContentDescription("기기 설정").assertIsSelected()

        composeRule.onNodeWithContentDescription("어둡게").performClick()

        assertThat(actions).containsExactly(SettingsAction.OnThemeModeClick(ThemeMode.DARK))
    }

    @Test
    fun vibrationRow_tapped_asksToTurnItOn() {
        show(SettingsState(isLoading = false, hapticsEnabled = false))
        val row = composeRule.onNode(switchNamed("진동"))
        row.assertIsOff()

        row.performClick()

        assertThat(actions).containsExactly(SettingsAction.OnHapticsChange(enabled = true))
    }

    @Test
    fun reminderRow_tapped_asksToTurnThemOff() {
        show(SettingsState(isLoading = false, remindersEnabled = true))
        val row = composeRule.onNode(switchNamed("리마인더"))
        row.assertIsOn()

        row.performClick()

        assertThat(actions).containsExactly(SettingsAction.OnRemindersChange(enabled = false))
    }

    @Test
    fun exactRemindersRow_tapped_asksForThem() {
        show(SettingsState(isLoading = false))
        val row = composeRule.onNode(switchNamed("제시간에 받기")).performScrollTo()
        row.assertIsOff()

        row.performClick()

        assertThat(actions).containsExactly(SettingsAction.OnExactRemindersChange(enabled = true))
    }

    @Test
    fun crashReportRow_tapped_asksToStopThem() {
        show(SettingsState(isLoading = false, crashReportingEnabled = true))
        val row = composeRule.onNode(switchNamed("크래시 리포트 보내기")).performScrollTo()
        row.assertIsOn()

        row.performClick()

        assertThat(actions).containsExactly(SettingsAction.OnCrashReportingChange(enabled = false))
    }

    @Test
    fun signedIn_signOutTapped_asksFirst() {
        show(SettingsState(isLoading = false, account = AccountStatus.SignedIn(email = null)))

        composeRule.onNodeWithText("로그아웃").performScrollTo().performClick()
        composeRule.onNodeWithText("계정 삭제").performScrollTo().performClick()

        assertThat(actions).containsExactly(
            SettingsAction.OnSignOutClick,
            SettingsAction.OnDeleteAccountClick,
        )
    }

    @Test
    fun deleteAllData_tapped_asksFirst() {
        show(SettingsState(isLoading = false))

        composeRule.onNodeWithText("모든 데이터 삭제").performScrollTo().performClick()

        assertThat(actions).containsExactly(SettingsAction.OnDeleteAllDataClick)
    }

    @Test
    fun deleteAllDataQuestion_signedIn_saysTheBackupGoesTooAndConfirms() {
        show(
            SettingsState(
                isLoading = false,
                account = AccountStatus.SignedIn(email = null),
                confirmation = SettingsConfirmation.DELETE_ALL_DATA,
            ),
        )

        composeRule.onNodeWithText("백업에서", substring = true).assertExists()
        composeRule.onNodeWithText("모두 삭제").performClick()

        assertThat(actions).containsExactly(SettingsAction.OnDeleteAllDataConfirm)
    }

    @Test
    fun signOutQuestion_dismissed_saysSo() {
        show(
            SettingsState(
                isLoading = false,
                account = AccountStatus.SignedIn(email = null),
                confirmation = SettingsConfirmation.SIGN_OUT,
            ),
        )

        composeRule.onNodeWithText("취소").performClick()

        assertThat(actions).containsExactly(SettingsAction.OnConfirmationDismiss)
    }

    @Test
    fun taskUnderWay_buttonsIgnoreTaps() {
        show(
            SettingsState(
                isLoading = false,
                account = AccountStatus.SignedIn(email = null),
                accountTask = AccountTask.SIGNING_OUT,
            ),
        )

        composeRule.onNodeWithText("로그아웃하는 중…").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("계정 삭제").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("모든 데이터 삭제").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun notificationNotice_notAsked_asksForThePermission() {
        show(
            SettingsState(
                isLoading = false,
                notificationPermission = PermissionState.NOT_DETERMINED,
            ),
        )

        composeRule.onNodeWithText("알림 허용").performScrollTo().performClick()

        assertThat(actions).containsExactly(SettingsAction.OnAllowNotificationsClick)
    }

    @Test
    fun notificationNotice_blocked_opensTheSystemSettings() {
        show(
            SettingsState(
                isLoading = false,
                notificationPermission = PermissionState.PERMANENTLY_DENIED,
            ),
        )

        composeRule.onNodeWithText("설정 열기").performScrollTo().performClick()

        assertThat(actions).containsExactly(SettingsAction.OnOpenNotificationSettingsClick)
    }

    @Test
    fun notificationNotice_granted_isNotShown() {
        show(SettingsState(isLoading = false, notificationPermission = PermissionState.GRANTED))

        composeRule.onNodeWithText("알림 허용").assertDoesNotExist()
        composeRule.onNodeWithText("설정 열기").assertDoesNotExist()
    }

    /** The switch row named [label]. */
    private fun switchNamed(label: String): SemanticsMatcher =
        SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch) and hasText(label)

    @Test
    fun licensesRow_tapped_opensTheNotices() {
        show(SettingsState(isLoading = false))

        composeRule.onNodeWithText("오픈소스 라이선스").performScrollTo().performClick()

        assertThat(actions).containsExactly(SettingsAction.OnLicensesClick)
    }

    @Test
    fun privacyPolicyRow_tapped_opensThePolicy() {
        show(SettingsState(isLoading = false))

        composeRule.onNodeWithText("개인정보처리방침").performScrollTo().performClick()

        assertThat(actions).containsExactly(SettingsAction.OnPrivacyPolicyClick)
    }

    @Test
    fun watchWithoutApp_installTapped_asksToInstallOnThatWatch() {
        show(
            SettingsState(
                isLoading = false,
                watch = WatchStatus.Connected(
                    listOf(ConnectedWatch(id = "node-b", name = "Watch B", hasApp = false)),
                ),
            ),
        )

        composeRule.onNodeWithText("워치에 설치").performScrollTo().performClick()

        assertThat(actions).containsExactly(SettingsAction.OnInstallOnWatchClick("node-b"))
    }

    @Test
    fun watchWithoutApp_installing_ignoresTaps() {
        show(
            SettingsState(
                isLoading = false,
                watch = WatchStatus.Connected(
                    listOf(ConnectedWatch(id = "node-b", name = "Watch B", hasApp = false)),
                ),
                installingWatchId = "node-b",
            ),
        )

        composeRule.onNodeWithText("워치에 설치").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun watchWithApp_offersNoInstall() {
        show(
            SettingsState(
                isLoading = false,
                watch = WatchStatus.Connected(
                    listOf(ConnectedWatch(id = "node-a", name = "Watch A", hasApp = true)),
                ),
            ),
        )

        composeRule.onNodeWithText("워치에 설치").assertDoesNotExist()
    }
}

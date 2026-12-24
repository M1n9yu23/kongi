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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.datalayer.ConnectedWatch
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.feature.settings.impl.component.AccountSection
import com.debugyu.kongi.feature.settings.impl.component.DeleteAllDataSection
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDateTime

/** The settings, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class SettingsScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: SettingsState) = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                SettingsScreen(state = state, versionName = "0.1.0", onAction = {})
            }
        }
    }

    @Test fun settings_light_showsEveryItem() = capture(SETTINGS)

    @Test
    @Config(qualifiers = "+night")
    fun settings_night_showsEveryItem() = capture(SETTINGS)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun settings_largeFont_wrapsWithoutClipping() = capture(SETTINGS)

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun settings_englishLargeFont_stacksThemeTiles() = capture(SETTINGS)

    @Test
    @Config(qualifiers = "+en")
    fun settings_english_fitsThemeTiles() = capture(SETTINGS)

    @Test fun loading_showsOnlyTheBar() = capture(SettingsState())

    @Test
    fun notificationsNotAllowed_asksUnderTheReminderSwitch() =
        capture(SETTINGS.copy(notificationPermission = PermissionState.NOT_DETERMINED))

    @Test
    @Config(qualifiers = "+en")
    fun notificationsBlocked_english_pointsToTheDeviceSettings() =
        capture(SETTINGS.copy(notificationPermission = PermissionState.PERMANENTLY_DENIED))

    @Test
    fun exactAlarmsNotAllowed_pointsToTheDeviceSettings() =
        capture(SETTINGS.copy(exactReminders = true, areExactAlarmsAllowed = false))

    @Test
    fun watchWithoutApp_offersToInstall() = capture(
        SETTINGS.copy(
            watch = WatchStatus.Connected(
                listOf(
                    ConnectedWatch(id = "a", name = "Galaxy Watch8", hasApp = true),
                    ConnectedWatch(id = "b", name = "Pixel Watch 3", hasApp = false),
                ),
            ),
        ),
    )

    @Test
    @Config(qualifiers = "+en")
    fun watchCheckFailed_english_saysToComeBack() =
        capture(SETTINGS.copy(watch = WatchStatus.CheckFailed))

    @Test
    fun signedIn_namesTheAccount() =
        capture(SETTINGS.copy(account = AccountStatus.SignedIn("kongi@example.com")))

    @Test
    @Config(qualifiers = "+en")
    fun signedInAndBackedUp_english_saysWhen() = capture(
        SETTINGS.copy(
            account = AccountStatus.SignedIn(
                email = "kongi@example.com",
                lastBackup = LocalDateTime.of(2026, 12, 14, 14, 5),
            ),
        ),
    )

    @Test
    @Config(qualifiers = "+en")
    fun signingIn_english_disablesTheButton() =
        capture(SETTINGS.copy(accountTask = AccountTask.SIGNING_IN))

    @Test
    @Config(qualifiers = "+en")
    fun deletingAccount_english_saysSoAndDisablesTheButtons() = composeRule.captureThemed {
        AccountSection(
            status = AccountStatus.SignedIn("kongi@example.com"),
            onSignIn = {},
            onSignOut = {},
            onDeleteAccount = {},
            task = AccountTask.DELETING_ACCOUNT,
        )
    }

    @Test
    fun deleteAllData_offersToStartOver() = composeRule.captureThemed {
        DeleteAllDataSection(onDelete = {})
    }

    @Test
    @Config(qualifiers = "+night")
    fun deletingAllData_night_saysSo() = composeRule.captureThemed {
        DeleteAllDataSection(onDelete = {}, enabled = false, isDeleting = true)
    }

    private companion object {
        val SETTINGS = SettingsState(
            isLoading = false,
            themeMode = ThemeMode.SYSTEM,
            hapticsEnabled = false,
            watch = WatchStatus.NoWatch,
            account = AccountStatus.SignedOut,
        )
    }
}

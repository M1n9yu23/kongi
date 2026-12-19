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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemedDialog
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The dialog over a screen, so that the checkerboard scrim has something to shade. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class DestructiveConfirmDialogScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun dialog() = composeRule.captureThemedDialog {
        Text(
            text = "물 마시기",
            style = AppTheme.typography.headlineSmall,
            modifier = Modifier.padding(AppTheme.spacing.screenMargin),
        )
        DestructiveConfirmDialog(
            title = "습관을 삭제할까요?",
            message = "물 마시기와 지금까지의 기록이 모두 사라져요.",
            confirmText = "삭제",
            dismissText = "취소",
            onConfirm = {},
            onDismiss = {},
        )
    }

    @Test fun dialog_light_matchesDesign() = dialog()

    @Test
    @Config(qualifiers = "+night")
    fun dialog_night_usesDarkPanel() = dialog()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun dialog_largeFont_wrapsButtons() = dialog()
}

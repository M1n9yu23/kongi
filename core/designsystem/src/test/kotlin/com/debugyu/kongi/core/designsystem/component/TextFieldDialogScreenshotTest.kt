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
import androidx.compose.foundation.text.input.TextFieldState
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

/** The dialog over a screen, with its field focused as it opens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class TextFieldDialogScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun dialog(text: String = "콩이", errorText: String? = null) =
        composeRule.captureThemedDialog {
            Text(
                text = "콩이",
                style = AppTheme.typography.headlineSmall,
                modifier = Modifier.padding(AppTheme.spacing.screenMargin),
            )
            TextFieldDialog(
                title = "콩이 이름 바꾸기",
                state = TextFieldState(text),
                label = "새 이름",
                confirmText = "바꾸기",
                dismissText = "취소",
                onConfirm = {},
                onDismiss = {},
                errorText = errorText,
                maxLength = 10,
            )
        }

    @Test fun dialog_light_focusesField() = dialog()

    @Test
    @Config(qualifiers = "+night")
    fun dialog_night_usesDarkPanel() = dialog()

    @Test fun dialog_error_saysWhatToDo() = dialog(text = "", errorText = "이름을 한 글자 이상 적어 주세요.")

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun dialog_largeFont_wrapsWithoutClipping() =
        dialog(text = "", errorText = "이름을 한 글자 이상 적어 주세요.")
}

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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.AccessibilityScope
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelTextFieldScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun fields() = composeRule.captureThemed(AccessibilityScope.Gallery) { Fields() }

    @Test fun textFields_light_showEveryState() = fields()

    @Test
    @Config(qualifiers = "+night")
    fun textFields_night_useDarkFaces() = fields()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun textFields_largeFont_growWithoutClipping() = fields()
}

@Composable
private fun Fields() {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sectionGap)) {
        PixelTextField(
            state = remember { TextFieldState("콩이") },
            label = "콩이 이름",
            maxLength = 10,
        )
        PixelTextField(
            state = remember { TextFieldState() },
            label = "습관 이름",
            placeholder = "물 한 잔 마시기",
        )
        PixelTextField(
            state = remember { TextFieldState() },
            label = "콩이 이름",
            errorText = "이름을 한 글자 이상 적어 주세요",
            maxLength = 10,
        )
        PixelTextField(
            state = remember { TextFieldState("콩이") },
            label = "콩이 이름",
            enabled = false,
        )
    }
}

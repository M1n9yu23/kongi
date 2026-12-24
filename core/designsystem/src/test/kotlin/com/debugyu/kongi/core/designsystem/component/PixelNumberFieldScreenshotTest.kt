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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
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
class PixelNumberFieldScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun fields() = composeRule.captureThemed(AccessibilityScope.Gallery) { Fields() }

    @Test fun numberFields_light_padAndCentre() = fields()

    @Test
    @Config(qualifiers = "+night")
    fun numberFields_night_useDarkFaces() = fields()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun numberFields_largeFont_growWithTheDigits() = fields()
}

@Composable
private fun Fields() {
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        PixelNumberField(value = 9, onValueChange = {}, range = 1..12, label = "시")
        PixelNumberField(value = 5, onValueChange = {}, range = 0..59, label = "분", minDigits = 2)
        PixelNumberField(
            value = 30,
            onValueChange = {},
            range = 0..59,
            label = "꺼진 분",
            enabled = false,
        )
    }
}

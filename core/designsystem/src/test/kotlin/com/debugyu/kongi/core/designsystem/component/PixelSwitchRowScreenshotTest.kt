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

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelSwitchRowScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun rows() = composeRule.captureThemed { SwitchRows() }

    @Test fun switchRows_light_matchDesign() = rows()

    @Test
    @Config(qualifiers = "+night")
    fun switchRows_night_useDarkFaces() = rows()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun switchRows_largeFont_wrapBesideTheSwitch() = rows()
}

@Composable
private fun SwitchRows() {
    Column {
        PixelSwitchRow(text = "버튼 진동", checked = true, onCheckedChange = {})
        PixelSwitchRow(
            text = "버튼 진동",
            description = "버튼을 누르거나 습관을 체크할 때 짧게 진동해요",
            checked = false,
            onCheckedChange = {},
        )
        PixelSwitchRow(text = "리마인더", checked = true, onCheckedChange = {}, enabled = false)
    }
}

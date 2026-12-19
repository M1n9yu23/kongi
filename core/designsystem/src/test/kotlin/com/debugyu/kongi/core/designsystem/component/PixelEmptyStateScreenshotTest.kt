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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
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
class PixelEmptyStateScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun emptyState() = composeRule.captureThemed {
        PixelEmptyState(
            title = "아직 습관이 없어요",
            message = "첫 습관을 지키면 콩이가 자라기 시작해요.",
            modifier = Modifier.fillMaxWidth(),
            action = { PrimaryActionButton(text = "습관 만들기", onClick = {}) },
        )
    }

    @Test fun emptyState_light_matchDesign() = emptyState()

    @Test
    @Config(qualifiers = "+night")
    fun emptyState_night_useDarkBackground() = emptyState()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun emptyState_largeFont_wrapsMessage() = emptyState()
}

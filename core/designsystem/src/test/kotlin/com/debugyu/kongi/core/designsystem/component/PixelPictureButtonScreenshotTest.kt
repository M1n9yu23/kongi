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
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.icon.AppIcons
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

/**
 * The two buttons over the picture of Kongi's house, one with something new behind it,
 * and one with a longer name.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelPictureButtonScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun buttons() = composeRule.captureThemed(AccessibilityScope.Gallery) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
            PixelPictureButton(icon = AppIcons.Decorate, text = "꾸미기", onClick = {})
            PixelPictureButton(
                icon = AppIcons.Postcard,
                text = "엽서 3",
                onClick = {},
                highlighted = true,
            )
            PixelPictureButton(icon = AppIcons.Decorate, text = "Decorate the house", onClick = {})
        }
    }

    @Test fun buttons_light_showIconOverName() = buttons()

    @Test
    @Config(qualifiers = "+night")
    fun buttons_night_showIconOverName() = buttons()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun buttons_largeFont_growWithTheText() = buttons()
}

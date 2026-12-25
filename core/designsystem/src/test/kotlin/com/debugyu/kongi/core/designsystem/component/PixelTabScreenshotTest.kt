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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

/** A selected tab beside one that is not, and a label longer than the smallest tab. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelTabScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun tabs() = composeRule.captureThemed(AccessibilityScope.Gallery) { Tabs() }

    private fun largeTabs() =
        composeRule.captureThemed(AccessibilityScope.Gallery) { Tabs(PixelTabSize.Large) }

    @Test fun tabs_light_fillTheSelectedOne() = tabs()

    @Test
    @Config(qualifiers = "+night")
    fun tabs_night_fillTheSelectedOne() = tabs()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun tabs_largeFont_growWithTheText() = tabs()

    @Test fun largeTabs_light_areAsHighAsAButton() = largeTabs()

    @Test
    @Config(qualifiers = "+night")
    fun largeTabs_night_areAsHighAsAButton() = largeTabs()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun largeTabs_largeFont_growWithTheText() = largeTabs()
}

@Composable
private fun Tabs(size: PixelTabSize = PixelTabSize.Small) {
    Row(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
    ) {
        PixelTab(text = "방", selected = true, onClick = {}, size = size)
        PixelTab(text = "마당", selected = false, onClick = {}, size = size)
        PixelTab(text = "담과 바닥", selected = false, onClick = {}, size = size)
    }
}

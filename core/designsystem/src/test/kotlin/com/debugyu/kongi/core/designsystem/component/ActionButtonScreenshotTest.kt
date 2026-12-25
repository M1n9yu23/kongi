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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
 * Robolectric breaks Korean lines between any two syllables: it ignores the theme's phrase-based
 * word break, which the device applies. A wrapped label here can split a word that the emulator
 * keeps whole, so line breaks are checked on the emulator, not in these images.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class ActionButtonScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun buttons() = composeRule.captureThemed(AccessibilityScope.Gallery) {
        ActionButtons()
    }

    @Test fun actionButtons_light_matchDesign() = buttons()

    @Test
    @Config(qualifiers = "+night")
    fun actionButtons_night_useDarkFaces() = buttons()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun actionButtons_largeFont_wrapLongLabel() = buttons()
}

@Composable
private fun ActionButtons() {
    val gap = AppTheme.spacing.itemGap
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        listOf(true, false).forEach { enabled ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                PrimaryActionButton(text = "잎 주기", onClick = {}, enabled = enabled)
                SecondaryActionButton(text = "나중에", onClick = {}, enabled = enabled)
                DestructiveActionButton(text = "삭제", onClick = {}, enabled = enabled)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            SecondaryActionButton(
                text = "배경화면",
                onClick = {},
                modifier = Modifier.weight(1f),
                icon = AppIcons.Picture,
            )
            SecondaryActionButton(
                text = "보내기",
                onClick = {},
                modifier = Modifier.weight(1f),
                icon = AppIcons.Share,
            )
        }
        PrimaryActionButton(
            text = "오늘 할 일을 모두 마치고 콩이에게 잎 주기",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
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

/** A box above what it is about, with its tail down, and one below, with its tail up. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelToolboxScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun boxes() = composeRule.captureThemed(AccessibilityScope.Gallery) {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sectionGap)) {
            PixelToolbox(Tools, isTailDown = { true }, tailX = { TAIL_X })
            PixelToolbox(Tools.dropLast(1), isTailDown = { false }, tailX = { TAIL_X })
        }
    }

    @Test fun boxes_light_pointBothWays() = boxes()

    @Test
    @Config(qualifiers = "+night")
    fun boxes_night_pointBothWays() = boxes()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun boxes_largeFont_growWithTheText() = boxes()

    @Test
    fun box_tooNarrowForALabel_keepsItsToolsAsTallAsEachOther() =
        composeRule.captureThemed(AccessibilityScope.Gallery) {
            PixelToolbox(
                tools = LongTools,
                isTailDown = { true },
                tailX = { TAIL_X },
                modifier = Modifier.widthIn(max = 220.dp),
            )
        }
}

private val Tools = listOf("뒤집기", "색", "보관").map { PixelTool(it, testTag = it) {} }
private val LongTools = listOf("Flip", "Color", "Put away").map { PixelTool(it, testTag = it) {} }
private const val TAIL_X = 200

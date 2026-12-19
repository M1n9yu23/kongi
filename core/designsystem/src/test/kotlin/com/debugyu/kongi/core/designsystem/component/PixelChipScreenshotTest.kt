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

/**
 * The capture is as wide as the narrowest supported phone less the screen margins, so the light
 * and dark images also show that a week of day chips fits one row at the default font size.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelChipScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun chips() = composeRule.captureThemed(AccessibilityScope.Gallery) { Chips() }

    @Test fun chips_light_weekFitsOneRow() = chips()

    @Test
    @Config(qualifiers = "+night")
    fun chips_night_useDarkFaces() = chips()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun chips_largeFont_wrapWithoutClipping() = chips()
}

@Composable
private fun Chips() {
    val days = listOf("월", "화", "수", "목", "금", "토", "일")
    val picked = setOf("월", "수", "금")
    val gap = AppTheme.spacing.chipGap
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            days.forEach { day ->
                PixelChip(text = day, selected = day in picked, onSelectedChange = {})
            }
        }
        // Off and on, disabled.
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            PixelChip(text = "토", selected = false, onSelectedChange = {}, enabled = false)
            PixelChip(text = "일", selected = true, onSelectedChange = {}, enabled = false)
        }
    }
}

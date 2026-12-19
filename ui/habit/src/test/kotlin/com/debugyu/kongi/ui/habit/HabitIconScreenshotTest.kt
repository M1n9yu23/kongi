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

package com.debugyu.kongi.ui.habit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.habit.model.HabitIcon
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every habit icon at the sizes the app draws them: in a today row and in the picker. The icons
 * show no text, so there is no large font variant; the night variant checks that their outlines
 * and thin parts still read on the dark background.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class HabitIconScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun everyIcon() = composeRule.captureThemed {
        Column(verticalArrangement = Arrangement.spacedBy(HabitIconScreenshotTokens.Gap)) {
            IconGrid(HabitIconScreenshotTokens.RowArtPixel)
            IconGrid(HabitIconScreenshotTokens.PickerArtPixel)
        }
    }

    @Test fun habitIcon_everyIcon_drawsInBothSizes() = everyIcon()

    @Test
    @Config(qualifiers = "+night")
    fun habitIcon_everyIconAtNight_keepsOutlineVisible() = everyIcon()
}

/** The icons four to a row, as the picker lays them out. */
@Composable
private fun IconGrid(artPixelSize: Dp) {
    val gap = HabitIconScreenshotTokens.Gap
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        HabitIcon.entries.chunked(HabitIconScreenshotTokens.COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { icon -> HabitIconImage(icon = icon, artPixelSize = artPixelSize) }
            }
        }
    }
}

private object HabitIconScreenshotTokens {
    val Gap = 8.dp
    const val COLUMNS = 4
    val RowArtPixel = 2.dp
    val PickerArtPixel = 4.dp
}

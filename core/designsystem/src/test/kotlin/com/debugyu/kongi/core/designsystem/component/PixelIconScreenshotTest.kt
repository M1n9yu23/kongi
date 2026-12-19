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
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Every icon, and icon buttons enabled and disabled. No text, so no large font variant. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelIconScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun icons() = composeRule.captureThemed { Icons() }

    @Test fun icons_light_matchDesign() = icons()

    @Test
    @Config(qualifiers = "+night")
    fun icons_night_useLightInk() = icons()
}

@Composable
private fun Icons() {
    val gap = AppTheme.spacing.itemGap
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            AppIcons.all.forEach { PixelIcon(icon = it, contentDescription = null) }
        }
        Row {
            PixelIconButton(icon = AppIcons.Back, contentDescription = "뒤로", onClick = {})
            PixelIconButton(icon = AppIcons.Edit, contentDescription = "수정", onClick = {})
            PixelIconButton(
                icon = AppIcons.Delete,
                contentDescription = "삭제",
                onClick = {},
                enabled = false,
            )
        }
    }
}

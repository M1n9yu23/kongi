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

/** Unpicked, picked, and both disabled, with an icon as the content. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelOptionTileScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun tiles() = composeRule.captureThemed(AccessibilityScope.Gallery) { Tiles() }

    @Test fun optionTiles_light_latchThePickedOne() = tiles()

    @Test
    @Config(qualifiers = "+night")
    fun optionTiles_night_useDarkFaces() = tiles()
}

@Composable
private fun Tiles() {
    Row(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
    ) {
        listOf(false to true, true to true, false to false, true to false)
            .forEach { (selected, enabled) ->
                PixelOptionTile(
                    selected = selected,
                    onClick = {},
                    contentDescription = "달력",
                    enabled = enabled,
                ) {
                    PixelIcon(
                        icon = AppIcons.Calendar,
                        contentDescription = null,
                        tint = when {
                            !enabled -> AppTheme.colorScheme.onSurfaceVariant
                            selected -> AppTheme.colorScheme.onPrimary
                            else -> AppTheme.colorScheme.onSurface
                        },
                    )
                }
            }
    }
}

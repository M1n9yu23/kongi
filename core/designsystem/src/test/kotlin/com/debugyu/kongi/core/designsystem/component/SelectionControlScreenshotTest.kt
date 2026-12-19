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
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

/** Checkboxes, switches and progress bars, which show no text, so a large font changes nothing. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class SelectionControlScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun controls() = composeRule.captureThemed(AccessibilityScope.Gallery) {
        SelectionControls()
    }

    @Test fun selectionControls_light_matchDesign() = controls()

    @Test
    @Config(qualifiers = "+night")
    fun selectionControls_night_useDarkFaces() = controls()
}

@Composable
private fun SelectionControls() {
    val gap = AppTheme.spacing.itemGap
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        // Each row: off and on, enabled, then off and on, disabled. A screen names each control
        // with the text beside it; alone here, each gets that name as its description.
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            listOf(true, false).forEach { enabled ->
                listOf(false, true).forEach { checked ->
                    PixelCheckbox(
                        checked = checked,
                        onCheckedChange = {},
                        enabled = enabled,
                        modifier = Modifier.semantics { contentDescription = "물 마시기" },
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            listOf(true, false).forEach { enabled ->
                listOf(false, true).forEach { checked ->
                    PixelSwitch(
                        checked = checked,
                        onCheckedChange = {},
                        enabled = enabled,
                        modifier = Modifier.semantics { contentDescription = "진동" },
                    )
                }
            }
        }
        // Empty, the smallest visible step, half, one step short of full, and full.
        listOf(0f, 0.01f, 0.5f, 0.99f, 1f).forEach { PixelProgressBar(progress = it) }
    }
}

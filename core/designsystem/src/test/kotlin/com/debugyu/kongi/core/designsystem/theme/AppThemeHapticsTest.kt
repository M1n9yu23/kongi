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

package com.debugyu.kongi.core.designsystem.theme

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.debugyu.kongi.core.designsystem.component.PixelSwitchRow
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The theme passes haptics through, or drops them all when vibration is turned off. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK])
class AppThemeHapticsTest {
    @get:Rule val composeRule = createComposeRule()

    private val played = mutableListOf<HapticFeedbackType>()

    @Test
    fun switchRow_hapticsEnabled_turnsOnWithTheToggleOnHaptic() {
        showSwitchRow(hapticsEnabled = true)
        val row = composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch),
        )
        row.assertIsOff()

        row.performClick()

        row.assertIsOn()
        assertThat(played).containsExactly(HapticFeedbackType.ToggleOn)
    }

    @Test
    fun switchRow_hapticsDisabled_turnsOnWithoutAnyHaptic() {
        showSwitchRow(hapticsEnabled = false)
        val row = composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch),
        )

        row.performClick()

        row.assertIsOn()
        assertThat(played).isEmpty()
    }

    private fun showSwitchRow(hapticsEnabled: Boolean) {
        val recorder = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                played += hapticFeedbackType
            }
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                AppTheme(hapticsEnabled = hapticsEnabled) {
                    var checked by remember { mutableStateOf(false) }
                    PixelSwitchRow(text = "버튼 진동", checked = checked, onCheckedChange = {
                        checked =
                            it
                    })
                }
            }
        }
    }
}

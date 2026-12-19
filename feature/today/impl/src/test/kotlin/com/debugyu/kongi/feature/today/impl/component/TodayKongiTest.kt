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

package com.debugyu.kongi.feature.today.impl.component

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Kongi at the top of the today screen opens its room, and says so to screen readers. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class TodayKongiTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun tap_opensRoomAndReadsKongiWithItsName() {
        var opened = 0
        // Kongi's idle loop never ends; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppTheme {
                TodayKongi(
                    name = "Bao",
                    stage = KongiStage.Baby,
                    mood = KongiMood.Cheerful,
                    feedings = 0,
                    progress = null,
                    onClick = { opened++ },
                )
            }
        }

        composeRule.onNodeWithText("Bao")
            .assertContentDescriptionEquals("Baby Kongi, smiling")
            .assert(
                SemanticsMatcher("click label is See growth") {
                    it.config.getOrNull(SemanticsActions.OnClick)?.label == "See growth"
                },
            )
            .performClick()

        assertThat(opened).isEqualTo(1)
    }
}

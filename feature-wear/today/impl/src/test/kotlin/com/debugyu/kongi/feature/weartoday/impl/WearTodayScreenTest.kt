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

package com.debugyu.kongi.feature.weartoday.impl

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Kongi at the top of the watch's today list opens Kongi's screen, and says so. */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [WearTodayScreenScreenshotTest.SDK],
    qualifiers = "en-w227dp-h227dp-round-watch-xhdpi",
)
internal class WearTodayScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun kongiTap_sendsKongiClick() {
        val actions = mutableListOf<WearTodayAction>()
        // Kongi's idle loop never ends; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            WearAppTheme {
                WearTodayScreen(
                    state = WearTodayState(
                        content = WearTodayContent.READY,
                        listDate = LocalDate.of(2026, 12, 13),
                        stage = KongiStage.Baby,
                        mood = KongiMood.Cheerful,
                    ),
                    onAction = { actions += it },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Baby Kongi, smiling")
            .assert(
                SemanticsMatcher("click label is See how it feels") {
                    it.config.getOrNull(SemanticsActions.OnClick)?.label == "See how it feels"
                },
            )
            .performClick()

        assertThat(actions).containsExactly(WearTodayAction.OnKongiClick)
    }
}

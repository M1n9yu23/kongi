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

package com.debugyu.kongi.feature.wearpet.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What a screen reader hears on Kongi's screen on the watch. */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [WearPetScreenScreenshotTest.SDK],
    qualifiers = "en-w227dp-h227dp-round-watch-xhdpi",
)
internal class WearPetScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private fun show(state: WearPetState) {
        // Neither Kongi nor its room ever stops moving; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { WearAppTheme { WearPetScreen(state) } }
    }

    private val ready = WearPetState(
        content = WearPetContent.READY,
        name = "Bao",
        stage = KongiStage.Baby,
        mood = KongiMood.Cheerful,
        leavesToNextStage = 1,
    )

    @Test
    fun growing_saysHowManyLeavesToWhichStage() {
        show(ready)

        composeRule.onNodeWithContentDescription("Baby Kongi, smiling").assertIsDisplayed()
        composeRule.onNodeWithText("1 leaf to grow").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("1 more leaf to Little\u00A0Kongi")
            .assertIsDisplayed()
    }

    @Test
    fun grown_saysSo() {
        show(ready.copy(stage = KongiStage.Grown, leavesToNextStage = null))

        composeRule.onNodeWithContentDescription("All grown up, a full-sized panda")
            .assertIsDisplayed()
    }

    @Test
    fun olderPhone_doesNotClaimToBeGrown() {
        show(ready.copy(leavesToNextStage = null))

        composeRule.onNodeWithText("All grown up").assertDoesNotExist()
    }

    @Test
    fun outdated_waitsInItsRoom() {
        show(WearPetState(WearPetContent.OUTDATED, name = "Bao", stage = KongiStage.Baby))

        composeRule.onNodeWithContentDescription("Baby Kongi, calm").assertIsDisplayed()
        composeRule.onNodeWithText("Getting today's news from your phone. Keep it nearby.")
            .assertIsDisplayed()
    }
}

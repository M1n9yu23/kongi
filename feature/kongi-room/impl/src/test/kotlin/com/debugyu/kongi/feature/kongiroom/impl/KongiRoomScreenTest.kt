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

package com.debugyu.kongi.feature.kongiroom.impl

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.kongiroom.impl.model.GrowthJournalEntryUi
import com.debugyu.kongi.feature.kongiroom.impl.model.KongiGrowthUi
import com.debugyu.kongi.feature.kongiroom.impl.model.NextStageUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** What screen readers hear in Kongi's room, renaming Kongi, and the way back. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class KongiRoomScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<KongiRoomAction>()

    private fun show(state: KongiRoomState = STATE) {
        // Kongi's idle loop never ends; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppTheme {
                KongiRoomScreen(
                    state = state,
                    newName = TextFieldState("Bao"),
                    onAction = { actions += it },
                )
            }
        }
    }

    @Test
    fun stageAndMood_areReadAsOneItem() {
        show()

        composeRule.onNodeWithText("Little\u00A0Kongi")
            .assertTextContains("Smiling, well fed these last few days")
    }

    @Test
    fun leavesAndNextStage_areReadAsOneItem() {
        show()

        composeRule.onNodeWithText("41 bamboo leaves so far")
            .assertTextContains("49 more leaves to Young\u00A0Kongi")
    }

    @Test
    fun journalLine_isReadWithItsDate() {
        show()

        composeRule.onNodeWithText("Growth journal").assert(isHeading())
        composeRule.onNodeWithText("Sat up for the first time").assertTextContains("November 6")
    }

    @Test
    fun back_leavesRoom() {
        show()

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertThat(actions).containsExactly(KongiRoomAction.OnBackClick)
    }

    @Test
    fun rename_pencil_asksForName() {
        show()

        composeRule.onNodeWithContentDescription("Rename your panda").performClick()

        assertThat(actions).containsExactly(KongiRoomAction.OnRenameClick)
    }

    @Test
    fun rename_noKongiStored_isNotOffered() {
        show(STATE.copy(name = null))

        composeRule.onNodeWithContentDescription("Rename your panda").assertDoesNotExist()
    }

    @Test
    fun renameDialog_opens_readyToTypeAndDoneKeyConfirms() {
        show(STATE.copy(isRenaming = true))
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithContentDescription("New name").assertIsFocused().performImeAction()

        assertThat(actions).containsExactly(KongiRoomAction.OnRenameConfirm)
    }

    @Test
    fun renameDialog_cancel_dismisses() {
        show(STATE.copy(isRenaming = true))

        composeRule.onNodeWithText("Cancel").performClick()

        assertThat(actions).containsExactly(KongiRoomAction.OnRenameDismiss)
    }

    private companion object {
        val STATE = KongiRoomState(
            today = LocalDate.of(2026, 12, 13),
            content = KongiRoomContent.READY,
            name = "Bao",
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            growth = KongiGrowthUi(
                bambooLeaves = 41,
                nextStage = NextStageUi(
                    KongiStage.Young,
                    bambooLeavesLeft = 49,
                    progress = 11 / 60f,
                ),
            ),
            journal = listOf(
                GrowthJournalEntryUi(KongiStage.Newborn, LocalDate.of(2026, 11, 2)),
                GrowthJournalEntryUi(KongiStage.Baby, LocalDate.of(2026, 11, 6)),
            ),
        )
    }
}

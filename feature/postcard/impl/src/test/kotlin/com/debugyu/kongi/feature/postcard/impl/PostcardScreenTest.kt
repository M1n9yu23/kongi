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

package com.debugyu.kongi.feature.postcard.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.postcard.impl.PostcardFixtures.BAMBOO_GROVE
import com.debugyu.kongi.feature.postcard.impl.PostcardFixtures.SNOWY_VILLAGE
import com.debugyu.kongi.feature.postcard.impl.component.PostcardCardTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Turning postcards over, going through several of them, and what screen readers hear. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en-${ScreenshotDevice.QUALIFIERS}")
internal class PostcardScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<PostcardAction>()
    private var state by mutableStateOf(
        PostcardFixtures.STATE.copy(postcards = listOf(SNOWY_VILLAGE, BAMBOO_GROVE)),
    )

    private fun show() = composeRule.setContent {
        AppTheme {
            PostcardScreen(
                state = state,
                onAction = { action ->
                    actions += action
                    if (action is PostcardAction.OnTurnClick) {
                        state = state.copy(
                            turnedOver = action.firstDay.takeIf { it != state.turnedOver },
                        )
                    }
                },
            )
        }
    }

    @Test
    fun picture_isReadAsThePlaceAndWhatItShows() {
        show()

        composeRule.onNodeWithContentDescription(
            "Picture of the snowy village. It snowed all night, so I put on my scarf.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("December 14 – 20").assertIsDisplayed()
    }

    @Test
    fun turnButton_showsTheLetterAndThePictureAgain() {
        show()

        composeRule.onNodeWithTag(PostcardScreenTags.BTN_TURN).performClick()
        composeRule.onNodeWithTag(PostcardCardTags.IMG_BACK).assertIsDisplayed()
        composeRule.onNodeWithText("스트레칭").assertTextContains("4 days")
        composeRule.onNodeWithText("See the picture again").performClick()

        composeRule.onNodeWithTag(PostcardCardTags.IMG_FRONT).assertIsDisplayed()
    }

    @Test
    fun card_tap_turnsItOver() {
        show()

        composeRule.onNodeWithTag(PostcardCardTags.IMG_FRONT).performClick()

        composeRule.onNodeWithTag(PostcardCardTags.IMG_BACK).assertIsDisplayed()
    }

    @Test
    fun nextButton_showsAndReportsTheOlderOne() {
        show()
        composeRule.onNodeWithContentDescription("Previous postcard").assertIsNotEnabled()

        composeRule.onNodeWithContentDescription("Next postcard").performClick()

        composeRule.onNodeWithContentDescription("Postcard 2 of 2").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Next postcard").assertIsNotEnabled()
        composeRule.onNodeWithText("December 28 – January 3").assertIsDisplayed()
        assertThat(actions).containsExactly(
            PostcardAction.OnPostcardShown(SNOWY_VILLAGE.firstDay),
            PostcardAction.OnPostcardShown(BAMBOO_GROVE.firstDay),
        )
    }

    @Test
    fun swipe_thenTurn_turnsTheOneThatIsUp() {
        show()

        composeRule.onNodeWithTag(PostcardCardTags.IMG_FRONT).performTouchInput { swipeLeft() }
        composeRule.onNodeWithTag(PostcardScreenTags.BTN_TURN).performClick()

        composeRule.onNodeWithText(
            "You made a start on some days, so I went to the bamboo grove.",
        ).assertIsDisplayed()
    }

    @Test
    fun wallpaperAndSend_nameThePostcardThatIsUp() {
        show()
        composeRule.onNodeWithContentDescription("Next postcard").performClick()

        composeRule.onNodeWithTag(PostcardScreenTags.BTN_WALLPAPER).performClick()
        composeRule.onNodeWithTag(PostcardScreenTags.BTN_SEND).performClick()

        assertThat(actions.takeLast(2)).containsExactly(
            PostcardAction.OnWallpaperClick(BAMBOO_GROVE.firstDay),
            PostcardAction.OnSendClick(BAMBOO_GROVE.firstDay),
        )
    }

    @Test
    fun openedFromTheAlbum_startsAtThePickedOneAndSaysWhereItIsFrom() {
        state = state.copy(openedAt = BAMBOO_GROVE.firstDay)
        show()

        composeRule.onNodeWithText("Postcard from the bamboo grove").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Postcard 2 of 2").assertIsDisplayed()
        composeRule.onNodeWithText("It's in your album now").assertDoesNotExist()
        assertThat(actions).containsExactly(PostcardAction.OnPostcardShown(BAMBOO_GROVE.firstDay))
    }

    @Test
    fun close_leaves() {
        state = state.copy(postcards = emptyList(), content = PostcardContent.EMPTY)
        show()

        composeRule.onNodeWithText("Go back").performClick()

        assertThat(actions).containsExactly(PostcardAction.OnCloseClick)
    }
}

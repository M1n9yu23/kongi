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

package com.debugyu.kongi.feature.postcardalbum.impl

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.postcardalbum.impl.AlbumFixtures.POSTCARDS
import com.debugyu.kongi.feature.postcardalbum.impl.AlbumFixtures.STATE
import com.debugyu.kongi.feature.postcardalbum.impl.component.AlbumPostcardTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Opening postcards from the album, and what screen readers hear. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en-${ScreenshotDevice.QUALIFIERS}")
internal class PostcardAlbumScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<PostcardAlbumAction>()

    private fun show(state: PostcardAlbumState = STATE) = composeRule.setContent {
        AppTheme { PostcardAlbumScreen(state = state, onAction = { actions += it }) }
    }

    @Test
    fun postcard_tap_opensThatOne() {
        show()

        composeRule.onNodeWithText("From Dec 22").performClick()

        assertThat(actions)
            .containsExactly(PostcardAlbumAction.OnPostcardClick(POSTCARDS[3].firstDay))
    }

    @Test
    fun months_otherYear_haveTheirYear() {
        show()

        composeRule.onNodeWithText("January").assertIsDisplayed()
        composeRule.onNodeWithText("December 2025").assertIsDisplayed()
        composeRule.onNodeWithText("8 cards").assertIsDisplayed()
    }

    @Test
    fun unreadPostcard_isReadAsSuch() {
        show()

        composeRule.onAllNodesWithTag(AlbumPostcardTags.ITEM_POSTCARD).onFirst().assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Not read yet"),
        )
    }

    @Test
    fun back_leaves() {
        show(STATE.copy(content = PostcardAlbumContent.EMPTY, months = emptyList()))

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertThat(actions).containsExactly(PostcardAlbumAction.OnBackClick)
    }
}

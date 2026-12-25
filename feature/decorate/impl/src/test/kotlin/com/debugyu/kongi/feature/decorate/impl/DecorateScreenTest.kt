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

package com.debugyu.kongi.feature.decorate.impl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.feature.decorate.impl.component.ArrangeableCabinTags
import com.debugyu.kongi.feature.decorate.impl.component.DecorateHeaderTags
import com.debugyu.kongi.feature.decorate.impl.component.FurnitureTileTags
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureStatus
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Whether everything on the screen can be reached, whatever the size of the window. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
internal class DecorateScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<DecorateAction>()

    @Test
    fun list_scrolledOnAPhone_keepsTheButtonsAbove() {
        setScreen()

        scrollTo(FurnitureTileTags.tileOf(LAST))

        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "+w411dp-h453dp")
    fun list_splitScreen_reachesEveryPieceAndTheButtons() = reachEverythingInALowWindow()

    @Test
    @Config(qualifiers = "+w411dp-h453dp", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun list_splitScreenLargeFont_reachesEveryPieceAndTheButtons() = reachEverythingInALowWindow()

    @Test
    @Config(qualifiers = "+w411dp-h260dp")
    fun list_lowestWindow_reachesEveryPieceAndTheButtons() = reachEverythingInALowWindow()

    /** The window of an open screen gets low when the user splits the screen. */
    @Test
    fun window_getsLowWhileOpen_keepsTheButtonsInSight() {
        val height = mutableStateOf(WHOLE_SCREEN)
        setScreen { Modifier.height(height.value) }
        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).assertIsDisplayed()

        height.value = SPLIT_SCREEN
        frames()

        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).assertIsDisplayed()
        composeRule.onNodeWithTag(FurnitureTileTags.tileOf(LAST)).assertDoesNotExist()
    }

    private fun reachEverythingInALowWindow() {
        setScreen()

        scrollTo(FurnitureTileTags.tileOf(LAST))
        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).assertDoesNotExist()
        composeRule.onNodeWithTag(FurnitureTileTags.tileOf(LAST)).performClick()
        composeRule.onNodeWithTag(ArrangeableCabinTags.SCENE).assertIsDisplayed()
        scrollTo(DecorateHeaderTags.BTN_DONE)
        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).performClick()

        assertThat(actions).containsExactly(
            DecorateAction.OnFurnitureClick(LAST),
            DecorateAction.OnDoneClick,
        )
    }

    /** Not `performScrollToNode`, which waits for the clock this test holds. */
    private fun scrollTo(tag: String) {
        val list = composeRule.onNodeWithTag(DecorateScreenTags.LIST)
        val items = list.fetchSemanticsNode().config[SemanticsProperties.CollectionInfo].rowCount
        for (index in 0 until items) {
            list.performSemanticsAction(SemanticsActions.ScrollToIndex) { it(index) }
            frames()
            val found = composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes()
            if (found.isNotEmpty()) break
        }
        composeRule.onNodeWithTag(tag).assertIsDisplayed()
    }

    private fun frames() = repeat(3) {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun setScreen(modifier: () -> Modifier = { Modifier }) {
        // The scene and Kongi's idle loop never end; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppTheme {
                Box(modifier()) { DecorateScreen(state = STATE, onAction = { actions += it }) }
            }
        }
        frames()
    }

    private companion object {
        val STATE = DecorateState(
            cabin = Cabin.Default,
            furniture = Furniture.entries.map { FurnitureUi(it, FurnitureStatus.PutAway) },
            isLoading = false,
        )
        val LAST = Furniture.entries.last()
        val WHOLE_SCREEN = 914.dp
        val SPLIT_SCREEN = 453.dp
    }
}

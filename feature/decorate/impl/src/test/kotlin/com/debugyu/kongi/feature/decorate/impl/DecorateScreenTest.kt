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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.feature.decorate.impl.component.AmbienceControlsTags
import com.debugyu.kongi.feature.decorate.impl.component.ArrangeableHouseTags
import com.debugyu.kongi.feature.decorate.impl.component.ArrangedItemsTags
import com.debugyu.kongi.feature.decorate.impl.component.DecorateHeaderTags
import com.debugyu.kongi.feature.decorate.impl.component.EffectTileTags
import com.debugyu.kongi.feature.decorate.impl.component.ItemListTags
import com.debugyu.kongi.feature.decorate.impl.component.ItemTileTags
import com.debugyu.kongi.feature.decorate.impl.component.SectionTabsTags
import com.debugyu.kongi.feature.decorate.impl.component.SnackListTags
import com.debugyu.kongi.feature.decorate.impl.model.DecorateNotice
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.feature.decorate.impl.model.effects
import com.debugyu.kongi.feature.decorate.impl.model.items
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Whether everything on the screen can be reached, whatever the size of the window. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
internal class DecorateScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<DecorateAction>()
    private var state by mutableStateOf(stateOf(DecorateSection.Furniture))

    @Test
    fun list_scrolledOnAPhone_keepsTheButtonsAbove() {
        setScreen()

        scrollTo(ItemTileTags.tileOf(LAST))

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

    @Test
    fun places_tapped_reportTheOneToShow() {
        setScreen()

        composeRule.onNodeWithTag(ArrangeableHouseTags.tabOf(HousePlace.Cabin)).assertIsSelected()
        composeRule.onNodeWithTag(ArrangeableHouseTags.tabOf(HousePlace.Yard)).performClick()

        assertThat(actions).containsExactly(DecorateAction.OnPlaceClick(HousePlace.Yard))
    }

    @Test
    fun place_changes_slidesToTheOtherSceneAndItsSections() {
        setScreen()

        state = stateOf(DecorateSection.YardItems)
        composeRule.mainClock.advanceTimeBy(TRANSITION_MILLIS)
        frames()

        composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(YardItem.Pond)).assertIsDisplayed()
        composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(Furniture.Bed)).assertDoesNotExist()
        composeRule.onNodeWithTag(SectionTabsTags.tabOf(DecorateSection.Backdrop))
            .assertIsDisplayed()
        composeRule.onNodeWithTag(SectionTabsTags.tabOf(DecorateSection.View)).assertDoesNotExist()
    }

    /** Text only has its real width with native graphics. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun sections_tapped_reportTheOneToShow() {
        setScreen()

        val view = composeRule.onNodeWithTag(SectionTabsTags.tabOf(DecorateSection.View))
        view.assertIsNotSelected().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        view.performClick()

        assertThat(actions).containsExactly(
            DecorateAction.OnSectionClick(DecorateSection.View),
        )
    }

    /** The tabs reach up behind the header, whose buttons come first. */
    @Test
    @Config(qualifiers = "+w320dp-h700dp")
    fun undo_tappedAtItsLowerEdge_isNotATab() {
        state = stateOf(DecorateSection.FenceAndGround).copy(canUndo = true)
        setScreen()

        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_UNDO)
            .performTouchInput { click(bottomCenter - Offset(0f, 2f)) }

        assertThat(actions).containsExactly(DecorateAction.OnUndoClick)
    }

    @Test
    fun screenReader_putAwayAndUndo_hearsWhatHappened() {
        setScreen()
        val notice = composeRule.onNodeWithTag(ArrangeableHouseTags.NOTICE)
        notice.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))

        listOf(
            DecorateNotice.PutAway(Furniture.Bed) to "Bed, put away",
            DecorateNotice.Undone(stepsLeft = 2) to "Undone. 2 more changes to take back",
            DecorateNotice.Undone(stepsLeft = 1) to "Undone. 1 more change to take back",
            DecorateNotice.Undone(stepsLeft = 0) to "Undone. Nothing more to take back",
        ).forEach { (said, text) ->
            state = state.copy(notice = said)
            frames()

            notice.assertContentDescriptionEquals(text)
        }
    }

    @Test
    @Config(qualifiers = "+w320dp-h700dp", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun section_selectedOutOfSight_scrollsIntoView() {
        setScreen()

        state = stateOf(DecorateSection.FenceAndGround)
        composeRule.mainClock.advanceTimeBy(TRANSITION_MILLIS)
        frames()

        composeRule.onNodeWithTag(SectionTabsTags.tabOf(DecorateSection.FenceAndGround))
            .assertIsDisplayed()
    }

    @Test
    fun choices_everySection_canAllBeReachedAndTapped() {
        listOf(
            DecorateSection.View,
            DecorateSection.WallsAndFloor,
            DecorateSection.Backdrop,
            DecorateSection.FenceAndGround,
        )
            .forEach { section ->
                actions.clear()
                state = stateOf(section)
                if (section == DecorateSection.View) setScreen() else frames()

                section.items.forEach { item ->
                    scrollTo(ItemTileTags.tileOf(item))
                    composeRule.onNodeWithTag(ItemTileTags.tileOf(item)).performClick()
                }

                assertThat(actions, section.name)
                    .containsExactly(*section.items.map(DecorateAction::OnItemClick).toTypedArray())
            }
    }

    @Test
    fun snacks_tappedInEitherPlace_reportEachOne() {
        state = stateOf(DecorateSection.CabinSnacks)
        setScreen()

        listOf(DecorateSection.CabinSnacks, DecorateSection.YardSnacks).forEach { section ->
            actions.clear()
            state = stateOf(section)
            frames()

            Snack.entries.forEach { snack ->
                scrollTo(SnackListTags.tileOf(snack))
                composeRule.onNodeWithTag(SnackListTags.tileOf(snack)).performClick()
            }

            assertThat(actions, section.name)
                .containsExactly(*Snack.entries.map(DecorateAction::OnSnackClick).toTypedArray())
        }
    }

    @Test
    fun effects_tapped_reportEachOne() {
        state = stateOf(DecorateSection.CabinEffects)
        setScreen()

        DecorateSection.CabinEffects.effects.forEach { effect ->
            scrollTo(EffectTileTags.tileOf(effect))
            composeRule.onNodeWithTag(EffectTileTags.tileOf(effect)).performClick()
        }

        assertThat(actions).containsExactly(
            *DecorateSection.CabinEffects.effects.map(DecorateAction::OnEffectClick).toTypedArray(),
        )
    }

    @Test
    fun effect_turnedOn_isCheckedForScreenReaders() {
        state = stateOf(DecorateSection.YardEffects)
            .copy(conditions = SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Rain)))
        setScreen()

        scrollTo(EffectTileTags.tileOf(HouseEffect.Rain))

        composeRule.onNodeWithTag(EffectTileTags.tileOf(HouseEffect.Rain)).assertIsOn()
        composeRule.onNodeWithTag(EffectTileTags.tileOf(HouseEffect.Butterflies)).assertIsOff()
    }

    @Test
    fun timeAndDaily_tapped_reportTheChoice() {
        state = stateOf(DecorateSection.YardEffects)
            .copy(ambience = Ambience.Default.copy(time = HouseTime.Dusk))
        setScreen()
        val night = composeRule.onNodeWithTag(AmbienceControlsTags.optionOf(HouseTime.Night))
        val clock = composeRule.onNodeWithTag(AmbienceControlsTags.optionOf(time = null))

        night.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).performClick()
        clock.assertIsNotSelected().performClick()
        composeRule.onNodeWithTag(AmbienceControlsTags.SWITCH_DAILY).performClick()

        assertThat(actions).containsExactly(
            DecorateAction.OnTimeClick(HouseTime.Night),
            DecorateAction.OnTimeClick(null),
            DecorateAction.OnDailyChange(true),
        )
    }

    /** Butterflies are as many in every strength. */
    @Test
    fun strength_canBeChosenOnlyWhereItChangesSomething() {
        state = stateOf(DecorateSection.YardEffects)
            .copy(conditions = SceneConditions(SceneLight.Day, setOf(HouseEffect.Butterflies)))
        setScreen()
        val strong = composeRule.onNodeWithTag(AmbienceControlsTags.optionOf(EffectStrength.Strong))
        strong.assertIsNotEnabled()

        state = state.copy(
            conditions = SceneConditions(SceneLight.Day, setOf(HouseEffect.Petals)),
        )
        frames()
        strong.assertIsEnabled().performClick()

        assertThat(actions)
            .containsExactly(DecorateAction.OnStrengthClick(EffectStrength.Strong))
    }

    @Test
    @Config(qualifiers = "+w411dp-h260dp", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun effects_lowestWindowLargeFont_reachTheLastOneAndTheButtons() {
        state = stateOf(DecorateSection.YardEffects)
        setScreen()

        scrollTo(EffectTileTags.tileOf(HouseEffect.ShootingStars))
        scrollTo(DecorateHeaderTags.BTN_DONE)
    }

    /** The window of an open screen gets low when the user splits the screen. */
    @Test
    fun window_getsLowWhileOpen_keepsTheButtonsInSight() {
        val height = mutableStateOf(WHOLE_SCREEN)
        setScreen { Modifier.height(height.value) }
        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).assertIsDisplayed()

        height.value = SPLIT_SCREEN
        frames()

        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).assertIsDisplayed()
        composeRule.onNodeWithTag(ItemTileTags.tileOf(LAST)).assertDoesNotExist()
    }

    private fun reachEverythingInALowWindow() {
        setScreen()

        scrollTo(ItemTileTags.tileOf(LAST))
        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).assertDoesNotExist()
        composeRule.onNodeWithTag(ItemTileTags.tileOf(LAST)).performClick()
        composeRule.onNodeWithTag(ArrangedItemsTags.SCENE).assertIsDisplayed()
        scrollTo(DecorateHeaderTags.BTN_DONE)
        composeRule.onNodeWithTag(DecorateHeaderTags.BTN_DONE).performClick()

        assertThat(actions).containsExactly(
            DecorateAction.OnItemClick(LAST),
            DecorateAction.OnDoneClick,
        )
    }

    /** Not `performScrollToNode`, which waits for the clock this test holds. */
    private fun scrollTo(tag: String) {
        val list = composeRule.onNodeWithTag(ItemListTags.LIST)
        val items = list.fetchSemanticsNode().config[SemanticsProperties.CollectionInfo].rowCount
        for (index in 0 until items) {
            list.performSemanticsAction(SemanticsActions.ScrollToIndex) { scrollTo ->
                scrollTo(index)
            }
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
                Box(modifier()) { DecorateScreen(state = state, onAction = { actions += it }) }
            }
        }
        frames()
    }

    private companion object {
        fun stateOf(section: DecorateSection) = DecorateState(
            section = section,
            items = section.items.map { HouseItemUi(it, ItemStatus.Owned) },
            isLoading = false,
        )

        /** Longer than the scenes take to slide. */
        const val TRANSITION_MILLIS = 1_000L
        val LAST = DecorateSection.Furniture.items.last()
        val WHOLE_SCREEN = 914.dp
        val SPLIT_SCREEN = 453.dp
    }
}

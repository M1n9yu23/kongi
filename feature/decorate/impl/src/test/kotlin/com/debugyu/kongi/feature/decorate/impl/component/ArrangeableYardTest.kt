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

package com.debugyu.kongi.feature.decorate.impl.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntRect
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Arranging the yard, as far as it differs from [arranging the room][ArrangeableCabinTest]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en-${ScreenshotDevice.QUALIFIERS}")
internal class ArrangeableYardTest {
    @get:Rule val composeRule = createComposeRule()

    private var yard by mutableStateOf(Yard.Default)
    private var picked by mutableStateOf<YardItem?>(null)
    private var controls: IntRect? = null
    private val actions = mutableListOf<DecorateAction>()

    @Test
    fun drag_item_reportsOneMoveAndStaysWhereItWasLetGo() {
        setYard()
        val before = boundsOf(YardItem.Pond)

        touch {
            down(before.center)
            repeat(10) { moveBy(Offset(-20f, 0f)) }
            up()
        }

        val move = actions.single() as DecorateAction.OnMove
        assertThat(move.placed.item).isEqualTo(YardItem.Pond)
        val dropped = boundsOf(YardItem.Pond)
        yard = yard.put(move.placed as PlacedYardItem)
        frames()
        assertThat(boundsOf(YardItem.Pond)).isEqualTo(dropped)
    }

    @Test
    fun tap_groundWithAnItemPicked_movesItThere() {
        picked = YardItem.Jars
        setYard()

        touch { tap(Offset(150f, bottom - 60f)) }

        assertThat(actions.single()).isInstanceOf<DecorateAction.OnMove>()
    }

    @Test
    fun tap_skyWithAnItemPicked_letsGoOfIt() {
        picked = YardItem.Jars
        setYard()

        touch { tap(Offset(400f, 120f)) }

        assertThat(actions).containsExactly(DecorateAction.OnPick(null))
    }

    @Test
    fun screenReader_everyItem_hasItsNameAndPlace() {
        setYard()

        val config = composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(YardItem.Pond))
            .fetchSemanticsNode().config

        assertThat(config[SemanticsProperties.ContentDescription]).containsExactly("Pond")
        assertThat(config[SemanticsActions.CustomActions].map { it.label }).containsExactly(
            "Move left",
            "Move right",
            "Move back",
            "Move forward",
            "Flip",
            "Put away",
        )
    }

    /** They are in front, and a tool under them could not be tapped. */
    @Test
    fun tools_besideTheTabsOverTheScene_stayClearOfThem() {
        yard = Yard.Default.copy(items = listOf(PlacedYardItem(YardItem.PersimmonTree, 100, 0)))
        picked = YardItem.PersimmonTree
        controls = IntRect(780, 60, 1060, 300)
        setYard()

        listOf(PieceToolboxTags.BTN_FLIP, PieceToolboxTags.BTN_PUT_AWAY).forEach { tag ->
            val tool = composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            assertThat(tool.overlaps(Rect(780f, 60f, 1060f, 300f)), tag).isFalse()
            composeRule.onNodeWithTag(tag).performClick()
        }

        assertThat(actions).containsExactly(
            DecorateAction.OnFlip(YardItem.PersimmonTree),
            DecorateAction.OnPutAway(YardItem.PersimmonTree),
        )
    }

    private fun boundsOf(item: YardItem): Rect =
        composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(item)).fetchSemanticsNode().boundsInRoot

    private fun touch(block: TouchInjectionScope.() -> Unit) {
        composeRule.onNodeWithTag(ArrangedItemsTags.SCENE).performTouchInput(block)
        frames()
    }

    private fun TouchInjectionScope.tap(position: Offset) {
        down(position)
        up()
    }

    private fun frames() = repeat(3) {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun setYard() {
        // The scene and Kongi's idle loop never end; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppTheme {
                ArrangeableYard(
                    yard = yard,
                    picked = picked,
                    conditions = SceneConditions(SceneLight.Day),
                    kongi = rememberKongiAtHomeState(
                        stage = KongiStage.Little,
                        mood = KongiMood.Calm,
                        feedings = 0,
                        act = null,
                        isStill = false,
                    ),
                    onAction = { actions += it },
                    controls = { controls },
                )
            }
        }
        frames()
    }
}

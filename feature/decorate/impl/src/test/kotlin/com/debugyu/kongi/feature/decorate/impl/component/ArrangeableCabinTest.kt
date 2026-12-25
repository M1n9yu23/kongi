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

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isInstanceOf
import assertk.assertions.startsWith
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneDirection
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.movedTo
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Arranging the room by touch, and by the actions screen readers offer instead. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en-${ScreenshotDevice.QUALIFIERS}")
internal class ArrangeableCabinTest {
    @get:Rule val composeRule = createComposeRule()

    private var cabin by mutableStateOf(Cabin.Default)
    private var picked by mutableStateOf<Furniture?>(null)
    private val actions = mutableListOf<DecorateAction>()
    private val input = FakeInputModeManager()

    @Test
    fun drag_piece_reportsOneMoveInTheDirectionOfTheFinger() {
        setCabin()
        val from = boundsOf(Furniture.Cushion).center

        touch {
            down(from)
            repeat(10) { moveBy(Offset(-20f, 0f)) }
        }
        assertThat(actions).isEmpty()
        // It is under the finger before it is let go.
        assertThat(from.x - boundsOf(Furniture.Cushion).center.x).isGreaterThan(100f)
        touch { up() }

        val move = actions.single() as DecorateAction.OnMove
        assertThat(move.placed.item).isEqualTo(Furniture.Cushion)
        assertThat(move.placed.row).isEqualTo(Cabin.Default[Furniture.Cushion]!!.row)
        assertThat(Cabin.Default[Furniture.Cushion]!!.column).isGreaterThan(move.placed.column)
    }

    /** The room still has it at the old place until the change comes back around. */
    @Test
    fun drop_beforeTheRoomChanges_staysWhereItWasLetGo() {
        setCabin()
        val from = boundsOf(Furniture.Cushion).center
        touch {
            down(from)
            repeat(10) { moveBy(Offset(-20f, 0f)) }
        }
        val dropped = boundsOf(Furniture.Cushion)

        touch { up() }
        frames()
        assertThat(boundsOf(Furniture.Cushion)).isEqualTo(dropped)

        cabin = cabin.put((actions.single() as DecorateAction.OnMove).placed as PlacedFurniture)
        frames()
        assertThat(boundsOf(Furniture.Cushion)).isEqualTo(dropped)

        cabin = Cabin.Default
        frames()
        assertThat(boundsOf(Furniture.Cushion).center).isEqualTo(from)
    }

    @Test
    fun drag_farPastTheEdge_keepsThePieceInTheRoom() {
        setCabin()

        touch {
            down(boundsOf(Furniture.Cushion).center)
            repeat(10) { moveBy(Offset(-400f, 900f)) }
        }

        val scene = composeRule.onNodeWithTag(ArrangedItemsTags.SCENE)
            .fetchSemanticsNode().boundsInRoot
        val piece = boundsOf(Furniture.Cushion)
        assertThat(scene.intersect(piece)).isEqualTo(piece)
        touch { up() }
    }

    /** Saving can fail so soon that the room never shows the change. */
    @Test
    fun drop_roomNeverChanges_goesBackAfterAMoment() {
        setCabin()
        val before = boundsOf(Furniture.Cushion)
        touch {
            down(before.center)
            repeat(10) { moveBy(Offset(-20f, 0f)) }
            up()
        }

        composeRule.mainClock.advanceTimeBy(1_000)
        frames()

        assertThat(boundsOf(Furniture.Cushion)).isEqualTo(before)
    }

    @Test
    fun drag_backToWhereItWas_onlyPicksThePiece() {
        setCabin()

        touch {
            down(boundsOf(Furniture.Cushion).center)
            repeat(5) { moveBy(Offset(20f, 0f)) }
            repeat(5) { moveBy(Offset(-20f, 0f)) }
            up()
        }

        assertThat(actions).containsExactly(DecorateAction.OnPick(Furniture.Cushion))
    }

    @Test
    fun drag_cutShort_putsThePieceBack() {
        setCabin()
        val before = boundsOf(Furniture.Cushion)

        touch {
            down(before.center)
            repeat(10) { moveBy(Offset(-20f, 0f)) }
            cancel()
        }
        frames()

        assertThat(boundsOf(Furniture.Cushion)).isEqualTo(before)
        assertThat(actions).isEmpty()
    }

    @Test
    fun tap_piece_picksItAndASecondTapLetsGo() {
        setCabin()
        val center = boundsOf(Furniture.Clock).center

        touch { tap(center) }
        picked = Furniture.Clock
        frames()
        touch { tap(center) }

        assertThat(actions).containsExactly(
            DecorateAction.OnPick(Furniture.Clock),
            DecorateAction.OnPick(null),
        )
    }

    @Test
    fun tap_emptyFloorWithAPiecePicked_movesItThere() {
        cabin = Cabin.Default.copy(furniture = listOf(Cabin.Default[Furniture.Cushion]!!))
        picked = Furniture.Cushion
        setCabin()

        touch { tap(Offset(200f, bottom - 60f)) }

        assertThat(actions.single()).isInstanceOf<DecorateAction.OnMove>()
    }

    @Test
    fun swipe_acrossEmptyFloorWithAPiecePicked_leavesItWhereItIs() {
        cabin = Cabin.Default.copy(furniture = listOf(Cabin.Default[Furniture.Cushion]!!))
        picked = Furniture.Cushion
        setCabin()

        touch {
            down(Offset(400f, bottom - 60f))
            repeat(5) { moveBy(Offset(40f, 0f)) }
            up()
        }

        assertThat(actions).isEmpty()
    }

    @Test
    fun tap_wallWithAFloorPiecePicked_letsGoOfIt() {
        cabin = Cabin.Default.copy(furniture = listOf(Cabin.Default[Furniture.Cushion]!!))
        picked = Furniture.Cushion
        setCabin()

        touch { tap(Offset(200f, 200f)) }

        assertThat(actions).containsExactly(DecorateAction.OnPick(null))
    }

    @Test
    fun tools_ofThePickedPiece_flipItChangeItsColourAndPutItAway() {
        picked = Furniture.Bed
        setCabin()

        composeRule.onNodeWithTag(PieceToolboxTags.BTN_FLIP).performClick()
        composeRule.onNodeWithTag(PieceToolboxTags.BTN_COLOR).performClick()
        composeRule.onNodeWithTag(PieceToolboxTags.BTN_PUT_AWAY).performClick()

        assertThat(actions).containsExactly(
            DecorateAction.OnFlip(Furniture.Bed),
            DecorateAction.OnColorClick(Furniture.Bed),
            DecorateAction.OnPutAway(Furniture.Bed),
        )
    }

    @Test
    fun screenReader_everyPiece_canBePickedMovedChangedAndPutAway() {
        setCabin()
        val piece = Cabin.Default[Furniture.Cushion]!!
        val node = nodeOf(Furniture.Cushion)

        assertThat(node.config[SemanticsProperties.ContentDescription])
            .containsExactly("Floor cushion")
        assertThat(node.config[SemanticsActions.OnClick].label).isEqualTo("Pick")
        assertThat(node.config[SemanticsActions.OnClick].action!!()).isEqualTo(true)
        node.custom("Move left")
        node.custom("Move back")
        node.custom("Flip")
        node.custom("Change color")
        node.custom("Put away")

        assertThat(actions).containsExactly(
            DecorateAction.OnPick(Furniture.Cushion),
            DecorateAction.OnMove(piece.movedTo(SceneDirection.Left)!!),
            DecorateAction.OnMove(piece.movedTo(SceneDirection.Up)!!),
            DecorateAction.OnFlip(Furniture.Cushion),
            DecorateAction.OnColorClick(Furniture.Cushion),
            DecorateAction.OnPutAway(Furniture.Cushion),
        )
    }

    /** A direction with nowhere left to go is not offered. */
    @Test
    fun screenReader_pieceInTheCorner_offersOnlyTheWaysOut() {
        var piece: PlacedItem = Cabin.Default[Furniture.Cushion]!!
        while (true) piece = piece.movedTo(SceneDirection.Left) ?: break
        while (true) piece = piece.movedTo(SceneDirection.Up) ?: break
        cabin = Cabin.Default.copy(furniture = listOf(piece as PlacedFurniture))
        setCabin()

        val labels = nodeOf(Furniture.Cushion).config[SemanticsActions.CustomActions]
            .map { it.label }

        assertThat(labels)
            .containsExactly("Move right", "Move forward", "Flip", "Change color", "Put away")
    }

    /** Mirrored, its hands would tell another time. */
    @Test
    fun clock_picked_cannotBeFlipped() {
        picked = Furniture.Clock
        setCabin()

        val labels = nodeOf(Furniture.Clock).config[SemanticsActions.CustomActions]
            .map { it.label }

        assertThat(labels).doesNotContain("Flip")
        composeRule.onNodeWithTag(PieceToolboxTags.BTN_FLIP).assertDoesNotExist()
        composeRule.onNodeWithTag(PieceToolboxTags.BTN_PUT_AWAY).assertIsDisplayed()
    }

    @Test
    fun flip_everyPieceButTheClock_isOffered() {
        cabin = Furniture.entries.fold(Cabin.Default) { room, item ->
            if (room[item] == null) room.put(PlacedFurniture(item, column = 60, row = 20)) else room
        }
        setCabin()

        val offered = Furniture.entries.filter { item ->
            nodeOf(item).config[SemanticsActions.CustomActions].any { it.label == "Flip" }
        }

        assertThat(offered).isEqualTo(Furniture.entries - Furniture.Clock)
    }

    @Test
    fun colour_changed_isReadWithThePieceAndTheTool() {
        picked = Furniture.Rug
        setCabin()
        assertThat(stateOf(nodeOf(Furniture.Rug))).startsWith("Picked, Red, ")

        cabin = cabin.recolor(Furniture.Rug)
        frames()

        assertThat(stateOf(nodeOf(Furniture.Rug))).startsWith("Picked, Green, ")
        val tool = composeRule.onNodeWithTag(PieceToolboxTags.BTN_COLOR).fetchSemanticsNode()
        assertThat(stateOf(tool)).isEqualTo("Green")
    }

    @Test
    fun colour_pieceInOneLookOnly_isNotOffered() {
        picked = Furniture.Stove
        setCabin()

        val labels = nodeOf(Furniture.Stove).config[SemanticsActions.CustomActions]
            .map { it.label }

        assertThat(labels).doesNotContain("Change color")
        composeRule.onNodeWithTag(PieceToolboxTags.BTN_COLOR).assertDoesNotExist()
    }

    @Test
    fun keyboard_enterAndArrows_pickThePieceAndMoveIt() {
        setCabin()
        val piece = Cabin.Default[Furniture.Cushion]!!
        focus(Furniture.Cushion)

        press(Key.Enter)
        picked = Furniture.Cushion
        frames()
        press(Key.DirectionRight)
        press(Key.DirectionUp)
        press(Key.Enter)

        assertThat(actions).containsExactly(
            DecorateAction.OnPick(Furniture.Cushion),
            DecorateAction.OnMove(piece.movedTo(SceneDirection.Right)!!),
            DecorateAction.OnMove(piece.movedTo(SceneDirection.Up)!!),
            DecorateAction.OnPick(null),
        )
    }

    /** Before that the arrows go from piece to piece, as on any screen. */
    @Test
    fun keyboard_arrowOnAPieceThatIsNotPicked_leavesItWhereItIs() {
        setCabin()
        focus(Furniture.Cushion)

        press(Key.DirectionRight)

        assertThat(actions).isEmpty()
    }

    /** A change puts the piece last in the room, which must not hand the focus to another one. */
    @Test
    fun keyboard_severalMoves_keepTheFocusOnThePiece() {
        picked = Furniture.Bed
        setCabin()
        focus(Furniture.Bed)

        repeat(3) {
            press(Key.DirectionRight)
            cabin = cabin.put((actions.last() as DecorateAction.OnMove).placed as PlacedFurniture)
            frames()
        }

        composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(Furniture.Bed)).assertIsFocused()
        assertThat(actions.map { (it as DecorateAction.OnMove).placed.item }.distinct())
            .containsExactly(Furniture.Bed)
    }

    @Test
    fun keyboard_thenATouch_takesTheFocusAway() {
        setCabin()
        focus(Furniture.Cushion)

        input.inputMode = InputMode.Touch
        frames()

        composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(Furniture.Cushion))
            .assertIsNotFocused()
    }

    private fun focus(item: Furniture) {
        composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(item)).requestFocus()
        frames()
    }

    private fun press(key: Key) {
        composeRule.onNode(isFocused()).performKeyInput { pressKey(key) }
        frames()
    }

    private fun SemanticsNode.custom(label: String) =
        config.getOrNull(SemanticsActions.CustomActions)!!.single { it.label == label }.action()

    private fun stateOf(node: SemanticsNode) = node.config[SemanticsProperties.StateDescription]

    private fun nodeOf(item: Furniture) =
        composeRule.onNodeWithTag(ArrangedItemsTags.pieceOf(item)).fetchSemanticsNode()

    private fun boundsOf(item: Furniture): Rect = nodeOf(item).boundsInRoot

    private fun touch(block: TouchInjectionScope.() -> Unit) {
        composeRule.onNodeWithTag(ArrangedItemsTags.SCENE).performTouchInput(block)
        frames()
    }

    /** Position in the scene, which fills the root from the top left. */
    private fun TouchInjectionScope.tap(position: Offset) {
        down(position)
        up()
    }

    private fun frames() = repeat(3) {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun setCabin() {
        // The scene and Kongi's idle loop never end; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalInputModeManager provides input) {
                AppTheme {
                    ArrangeableCabin(
                        cabin = cabin,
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
                    )
                }
            }
        }
        frames()
    }

    /** A device whose user has a keyboard until the test says that they touch the screen. */
    private class FakeInputModeManager : InputModeManager {
        override var inputMode by mutableStateOf(InputMode.Keyboard)

        override fun requestInputMode(inputMode: InputMode): Boolean = false
    }
}

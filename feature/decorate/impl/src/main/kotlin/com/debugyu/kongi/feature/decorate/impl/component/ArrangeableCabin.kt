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

import androidx.annotation.StringRes
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.focusIndication
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.CabinScene
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneDirection
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.SceneScope
import com.debugyu.kongi.ui.house.SceneSpot
import com.debugyu.kongi.ui.house.area
import com.debugyu.kongi.ui.house.bedSpot
import com.debugyu.kongi.ui.house.floorSpot
import com.debugyu.kongi.ui.house.movedNear
import com.debugyu.kongi.ui.house.movedOnto
import com.debugyu.kongi.ui.house.movedTo
import com.debugyu.kongi.ui.house.pieceAt
import com.debugyu.kongi.ui.house.position
import com.debugyu.kongi.ui.house.rememberPowerSaving
import com.debugyu.kongi.ui.house.seatSpot
import com.debugyu.kongi.ui.pet.KongiAtHome
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * The room as a picture the user rearranges. Dragging a piece moves it, and tapping one picks it:
 * the picked piece stands out, a [PieceToolbox] beside it flips it or puts it away, and tapping an
 * empty part of the room it belongs to moves it there without a drag. Tapping it again, or a part it
 * cannot go to, lets go of it.
 *
 * A piece follows the finger from place to place, and [onAction] hears of it once, when it is let
 * go. Screen readers find every piece with all of this as actions, and a step in each direction in
 * place of the drag. On a keyboard, Enter picks the piece that has the focus and lets go of it again,
 * and in between the arrow keys move it.
 *
 * Kongi sits where it does at home. It gets up from the bed or the sofa while that is picked.
 * The toolbox keeps [topInset] pixels clear at the top, for the status bar.
 */
@Composable
internal fun ArrangeableCabin(
    cabin: Cabin,
    picked: Furniture?,
    conditions: SceneConditions,
    stage: KongiStage,
    mood: KongiMood,
    onAction: (DecorateAction) -> Unit,
    modifier: Modifier = Modifier,
    topInset: Int = 0,
) {
    var held by remember { mutableStateOf<HeldPiece?>(null) }
    // The piece stays where it was let go until the room has it there instead. A change that is taken
    // back at once may never show in the room, so the wait is short either way.
    LaunchedEffect(cabin) { if (held?.isMoving == false) held = null }
    LaunchedEffect(held) {
        if (held?.isMoving == false) {
            delay(SceneTokens.DROP_WAIT_MILLIS)
            held = null
        }
    }
    val shown = held?.let { cabin.put(it.piece) } ?: cabin
    val shownPicked = held?.piece?.item ?: picked

    val isPowerSaving by rememberPowerSaving()
    val kongi = rememberKongiAtHomeState(
        stage = stage,
        mood = mood,
        feedings = 0,
        act = null,
        isStill = isPowerSaving,
    )
    val spot = shown.kongiSpot(kongi.isAsleep, shownPicked)
    CabinScene(
        cabin = shown,
        conditions = conditions,
        spot = spot,
        picked = shownPicked,
        modifier = modifier,
        overlay = {
            Pieces(
                cabin = shown,
                picked = shownPicked,
                onHold = { held = it },
                onAction = onAction,
            )
            val piece = shownPicked?.let { shown[it] }
            if (piece != null && held == null) {
                val others = (shown.furniture - piece).map { it.area } + spot.area
                PieceToolbox(piece, spot.faceArea, others, topInset, onAction)
            }
        },
    ) {
        KongiAtHome(
            state = kongi,
            artPixelSize = artPixelSize,
            isNight = conditions.light == SceneLight.Night,
            isOutdoors = false,
            isInBed = spot == shown.bedSpot,
            // Part of the picture here: what can be acted on is the furniture.
            contentDescription = null,
            modifier = Modifier.at(spot),
        )
    }
}

/** A piece under the finger, or let go a moment ago once it is no longer [isMoving]. */
private data class HeldPiece(val piece: PlacedFurniture, val isMoving: Boolean)

private fun Cabin.kongiSpot(isAsleep: Boolean, picked: Furniture?): SceneSpot = when {
    isAsleep && picked != Furniture.Bed -> bedSpot ?: seatSpotUnless(picked)
    else -> seatSpotUnless(picked)
}

private fun Cabin.seatSpotUnless(picked: Furniture?): SceneSpot =
    if (picked == Furniture.Sofa) floorSpot else seatSpot

/** The part of the scene that takes touches, with a node for every piece for all other input. */
@Composable
private fun SceneScope.Pieces(
    cabin: Cabin,
    picked: Furniture?,
    onHold: (HeldPiece?) -> Unit,
    onAction: (DecorateAction) -> Unit,
) {
    val currentCabin by rememberUpdatedState(cabin)
    val currentPicked by rememberUpdatedState(picked)
    val currentOnAction by rememberUpdatedState(onAction)
    val scene = this
    val reach = ceil(SceneTokens.TouchTarget / artPixelSize).toInt()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(ArrangeableCabinTags.SCENE)
            .pointerInput(scene, reach) {
                arrangePieces(
                    pieceAt = { offset ->
                        val item = currentCabin.pieceAt(
                            column = columnAt(offset.x),
                            row = rowAt(offset.y),
                            reach = reach,
                            picked = currentPicked,
                        )
                        item?.let { currentCabin[it] }
                    },
                    cellPx = artPixelSize.toPx(),
                    onHold = onHold,
                    onDrop = { piece, hasMoved ->
                        currentOnAction(
                            if (hasMoved) {
                                DecorateAction.OnMove(piece)
                            } else {
                                DecorateAction.OnPick(piece.item)
                            },
                        )
                    },
                    onTap = { offset, tapped ->
                        val held = currentPicked?.let { currentCabin[it] }
                        currentOnAction(
                            actionForTap(columnAt(offset.x), rowAt(offset.y), tapped, held),
                        )
                    },
                )
            },
    ) {
        // In an order that no change to the room affects, so that the focus stays where it is.
        Furniture.entries.mapNotNull { cabin[it] }.forEach { piece ->
            key(piece.item) {
                scene.PieceNode(piece, isPicked = piece.item == picked, onAction)
            }
        }
    }
}

/** What a tap on [tapped], or on none at that pixel, does while [picked] is picked. */
private fun actionForTap(
    column: Int,
    row: Int,
    tapped: PlacedFurniture?,
    picked: PlacedFurniture?,
): DecorateAction = when {
    tapped != null -> DecorateAction.OnPick(tapped.item.takeIf { it != picked?.item })

    else -> picked?.movedOnto(column, row)?.let { DecorateAction.OnMove(it) }
        ?: DecorateAction.OnPick(null)
}

/**
 * Follows one finger at a time. A drag that starts on a piece holds it, and moves it by whole places
 * as the finger goes; [onDrop] gets it where it ends up, with whether that is another place. If the
 * drag is cut short, by a system gesture or a rotation, the piece goes back.
 */
private suspend fun PointerInputScope.arrangePieces(
    pieceAt: (Offset) -> PlacedFurniture?,
    cellPx: Float,
    onHold: (HeldPiece?) -> Unit,
    onDrop: (piece: PlacedFurniture, hasMoved: Boolean) -> Unit,
    onTap: (Offset, PlacedFurniture?) -> Unit,
) = awaitEachGesture {
    val down = awaitFirstDown()
    val piece = pieceAt(down.position)
    // Taken even off a piece: a swipe across the empty floor is not a tap on it.
    val dragged = awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
    when {
        dragged == null -> {
            val isLifted = currentEvent.changes.none { it.pressed || it.isConsumed }
            if (isLifted) onTap(down.position, piece)
        }

        piece != null -> {
            var moved = piece
            fun follow(position: Offset) {
                val way = (position - down.position) / cellPx
                moved = piece.movedNear(
                    column = piece.column + way.x.roundToInt(),
                    row = piece.row + way.y.roundToInt(),
                )
                onHold(HeldPiece(moved, isMoving = true))
            }
            var isDropped = false
            try {
                follow(dragged.position)
                isDropped = drag(dragged.id) { change ->
                    change.consume()
                    follow(change.position)
                }
            } finally {
                val hasMoved = isDropped && moved != piece
                onHold(if (hasMoved) HeldPiece(moved, isMoving = false) else null)
            }
            if (isDropped) onDrop(moved, moved != piece)
        }
    }
}

/**
 * One piece for screen readers and keyboards, over its picture. Draws nothing but the focus and lets
 * touches through.
 */
@Composable
private fun SceneScope.PieceNode(
    piece: PlacedFurniture,
    isPicked: Boolean,
    onAction: (DecorateAction) -> Unit,
) {
    val name = stringResource(piece.item.nameRes)
    val position = piece.position
    val place = stringResource(
        if (piece.item.spot.isOnWall) R.string.decorate_place_on_wall else R.string.decorate_place,
        (position.x * PERCENT).roundToInt(),
        (position.y * PERCENT).roundToInt(),
    )
    val state = if (isPicked) stringResource(R.string.decorate_picked, place) else place
    val pickLabel = stringResource(
        if (isPicked) R.string.decorate_action_let_go else R.string.decorate_action_pick,
    )
    val actions = pieceActions(piece, onAction)
    val togglePicked = { onAction(DecorateAction.OnPick(piece.item.takeIf { !isPicked })) }
    val interactionSource = remember { MutableInteractionSource() }
    val inputMode = LocalInputModeManager.current
    Box(
        modifier = Modifier
            .over(piece.area)
            // A piece at the edge of the screen has to move, not go back a screen.
            .systemGestureExclusion()
            .testTag(ArrangeableCabinTags.pieceOf(piece.item))
            .onKeyEvent { event ->
                val direction = event.key.direction.takeIf { isPicked }
                when {
                    event.key in SceneTokens.PickKeys ->
                        if (event.type == KeyEventType.KeyUp) togglePicked()

                    direction != null -> if (event.type == KeyEventType.KeyDown) {
                        piece.movedTo(direction)?.let { onAction(DecorateAction.OnMove(it)) }
                    }

                    else -> return@onKeyEvent false
                }
                true
            }
            .indication(interactionSource, focusIndication())
            // As with a button, the focus goes away with the first touch.
            .focusProperties { canFocus = inputMode.inputMode != InputMode.Touch }
            .focusable(interactionSource = interactionSource)
            .semantics {
                contentDescription = name
                stateDescription = state
                role = Role.Button
                onClick(pickLabel) {
                    togglePicked()
                    true
                }
                customActions = actions
            },
    )
}

@Composable
private fun pieceActions(
    piece: PlacedFurniture,
    onAction: (DecorateAction) -> Unit,
): List<CustomAccessibilityAction> {
    val resources = LocalResources.current
    return remember(piece, onAction, resources) {
        val moves = SceneDirection.entries.mapNotNull { direction ->
            piece.movedTo(direction)?.let { moved ->
                resources.getString(direction.labelRes(piece.item.spot)) to
                    DecorateAction.OnMove(moved)
            }
        }
        val flip = resources.getString(R.string.decorate_flip) to DecorateAction.OnFlip(piece.item)
        val tools = listOfNotNull(
            flip.takeIf { piece.item.isFlippable },
            resources.getString(R.string.decorate_put_away) to
                DecorateAction.OnPutAway(piece.item),
        )
        (moves + tools).map { (label, action) ->
            CustomAccessibilityAction(label) {
                onAction(action)
                true
            }
        }
    }
}

/** The way this key moves a picked piece, or null if it is not an arrow. */
private val Key.direction: SceneDirection?
    get() = when (this) {
        Key.DirectionLeft -> SceneDirection.Left
        Key.DirectionRight -> SceneDirection.Right
        Key.DirectionUp -> SceneDirection.Up
        Key.DirectionDown -> SceneDirection.Down
        else -> null
    }

private val FurnitureSpot.isOnWall: Boolean
    get() = this == FurnitureSpot.Wall || this == FurnitureSpot.Ceiling

@StringRes
private fun SceneDirection.labelRes(spot: FurnitureSpot): Int = when (this) {
    SceneDirection.Left -> R.string.decorate_action_left

    SceneDirection.Right -> R.string.decorate_action_right

    SceneDirection.Up ->
        if (spot.isOnWall) R.string.decorate_action_up else R.string.decorate_action_back

    SceneDirection.Down ->
        if (spot.isOnWall) R.string.decorate_action_down else R.string.decorate_action_front
}

/** Tags tests find the room and its pieces by. */
internal object ArrangeableCabinTags {
    const val SCENE = "scene_decorate_cabin"

    fun pieceOf(item: Furniture): String = "item_decorate_piece_${item.name}"
}

private object SceneTokens {
    /** The smallest a piece is to the touch, however small it is drawn. */
    val TouchTarget: Dp = 48.dp

    /** What presses a button. */
    val PickKeys = setOf(Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar)

    /** Longer than a change takes to come back around to the screen. */
    const val DROP_WAIT_MILLIS = 500L
}

private const val PERCENT = 100

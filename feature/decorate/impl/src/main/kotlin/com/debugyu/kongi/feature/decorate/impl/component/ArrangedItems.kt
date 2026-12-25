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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.focusIndication
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.SceneDirection
import com.debugyu.kongi.ui.house.SceneScope
import com.debugyu.kongi.ui.house.SceneSpot
import com.debugyu.kongi.ui.house.area
import com.debugyu.kongi.ui.house.movedNear
import com.debugyu.kongi.ui.house.movedOnto
import com.debugyu.kongi.ui.house.movedTo
import com.debugyu.kongi.ui.house.position
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * What arranges the [items] of a scene, over it. Dragging an item moves it, and tapping one picks
 * it: a [PieceToolbox] beside the [picked] one flips it, changes its colour or puts it away, and
 * tapping an empty part of the scene it belongs to moves it there without a drag. Tapping it again,
 * or a part it cannot go to, lets go of it. [itemAt] finds the item at a pixel of the scene, for a
 * finger that covers a number of them, and [colorOf] says which colour an item has, or null if it
 * comes in one look only.
 *
 * An item follows the finger from place to place: [onHold] hears of each, for the caller to show it
 * there and pass it back as [held], and [onAction] hears of the last, when it is let go.
 *
 * Screen readers find every item with all of this as actions, and a step in each direction in place
 * of the drag. On a keyboard, Enter picks the item that has the focus and lets go of it again, and in
 * between the arrow keys move it.
 *
 * The toolbox stays off [kongi]'s face if it can. It keeps [topInset] pixels clear at the top, for the
 * status bar, and what [controls] returns, for what else is over the scene.
 *
 * @param items in an order that no change to the scene affects, so that the focus stays where it is.
 */
@Composable
internal fun SceneScope.ArrangedItems(
    items: List<PlacedItem>,
    picked: PlaceableItem?,
    itemAt: (column: Int, row: Int, reach: Int) -> PlacedItem?,
    colorOf: (PlaceableItem) -> ItemColor?,
    held: HeldItem?,
    onHold: (HeldItem?) -> Unit,
    kongi: SceneSpot,
    topInset: Int,
    controls: () -> IntRect?,
    onAction: (DecorateAction) -> Unit,
) {
    val pickedItem = items.find { it.item == picked }
    TouchLayer(items, pickedItem, itemAt, colorOf, onHold, onAction)
    if (pickedItem != null && held == null) {
        val others = (items - pickedItem).map { it.area } + kongi.area
        PieceToolbox(
            piece = pickedItem,
            color = colorOf(pickedItem.item),
            face = kongi.faceArea,
            others = others,
            topInset = topInset,
            controls = controls,
            onAction = onAction,
        )
    }
}

/** The part of the scene that takes touches, with a node for every item for all other input. */
@Composable
private fun SceneScope.TouchLayer(
    items: List<PlacedItem>,
    picked: PlacedItem?,
    itemAt: (column: Int, row: Int, reach: Int) -> PlacedItem?,
    colorOf: (PlaceableItem) -> ItemColor?,
    onHold: (HeldItem?) -> Unit,
    onAction: (DecorateAction) -> Unit,
) {
    val currentItemAt by rememberUpdatedState(itemAt)
    val currentPicked by rememberUpdatedState(picked)
    val currentOnAction by rememberUpdatedState(onAction)
    val scene = this
    val reach = ceil(SceneTokens.TouchTarget / artPixelSize).toInt()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(ArrangedItemsTags.SCENE)
            .pointerInput(scene, reach) {
                arrangeItems(
                    itemAt = { currentItemAt(columnAt(it.x), rowAt(it.y), reach) },
                    cellPx = artPixelSize.toPx(),
                    onHold = onHold,
                    onDrop = { placed, hasMoved ->
                        currentOnAction(
                            if (hasMoved) {
                                DecorateAction.OnMove(placed)
                            } else {
                                DecorateAction.OnPick(placed.item)
                            },
                        )
                    },
                    onTap = { offset, tapped ->
                        val column = columnAt(offset.x)
                        val row = rowAt(offset.y)
                        currentOnAction(actionForTap(column, row, tapped, currentPicked))
                    },
                )
            },
    ) {
        items.forEach { placed ->
            key(placed.item) {
                scene.ItemNode(placed, colorOf(placed.item), isPicked = placed == picked, onAction)
            }
        }
    }
}

/** What a tap on [tapped], or on none at that pixel, does while [picked] is picked. */
private fun actionForTap(
    column: Int,
    row: Int,
    tapped: PlacedItem?,
    picked: PlacedItem?,
): DecorateAction = when {
    tapped != null -> DecorateAction.OnPick(tapped.item.takeIf { it != picked?.item })

    else -> picked?.movedOnto(column, row)?.let { DecorateAction.OnMove(it) }
        ?: DecorateAction.OnPick(null)
}

/**
 * Follows one finger at a time. A drag that starts on an item holds it, and moves it by whole places
 * as the finger goes; [onDrop] gets it where it ends up, with whether that is another place. If the
 * drag is cut short, by a system gesture or a rotation, the item goes back.
 */
private suspend fun PointerInputScope.arrangeItems(
    itemAt: (Offset) -> PlacedItem?,
    cellPx: Float,
    onHold: (HeldItem?) -> Unit,
    onDrop: (placed: PlacedItem, hasMoved: Boolean) -> Unit,
    onTap: (Offset, PlacedItem?) -> Unit,
) = awaitEachGesture {
    val down = awaitFirstDown()
    val placed = itemAt(down.position)
    // Taken even off an item: a swipe across the empty floor is not a tap on it.
    val dragged = awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
    when {
        dragged == null -> {
            val isLifted = currentEvent.changes.none { it.pressed || it.isConsumed }
            if (isLifted) onTap(down.position, placed)
        }

        placed != null -> {
            var moved = placed
            fun follow(position: Offset) {
                val way = (position - down.position) / cellPx
                moved = placed.movedNear(
                    column = placed.column + way.x.roundToInt(),
                    row = placed.row + way.y.roundToInt(),
                )
                onHold(HeldItem(moved, isMoving = true))
            }
            var isDropped = false
            try {
                follow(dragged.position)
                isDropped = drag(dragged.id) { change ->
                    change.consume()
                    follow(change.position)
                }
            } finally {
                val hasMoved = isDropped && moved != placed
                onHold(if (hasMoved) HeldItem(moved, isMoving = false) else null)
            }
            if (isDropped) onDrop(moved, moved != placed)
        }
    }
}

/**
 * One item for screen readers and keyboards, over its picture. Draws nothing but the focus and lets
 * touches through.
 */
@Composable
private fun SceneScope.ItemNode(
    placed: PlacedItem,
    color: ItemColor?,
    isPicked: Boolean,
    onAction: (DecorateAction) -> Unit,
) {
    val name = stringResource(placed.item.nameRes)
    val position = placed.position
    val place = stringResource(
        if (placed.item.hangs) R.string.decorate_place_on_wall else R.string.decorate_place,
        (position.x * PERCENT).roundToInt(),
        (position.y * PERCENT).roundToInt(),
    )
    val look = color?.let {
        stringResource(R.string.decorate_color_and_place, stringResource(it.nameRes), place)
    } ?: place
    val state = if (isPicked) stringResource(R.string.decorate_picked, look) else look
    val pickLabel = stringResource(
        if (isPicked) R.string.decorate_action_let_go else R.string.decorate_action_pick,
    )
    val actions = itemActions(placed, onAction)
    val togglePicked = { onAction(DecorateAction.OnPick(placed.item.takeIf { !isPicked })) }
    val interactionSource = remember { MutableInteractionSource() }
    val inputMode = LocalInputModeManager.current
    Box(
        modifier = Modifier
            .over(placed.area)
            // An item at the edge of the screen has to move, not go back a screen.
            .systemGestureExclusion()
            .testTag(ArrangedItemsTags.pieceOf(placed.item))
            .onKeyEvent { event ->
                val direction = event.key.direction.takeIf { isPicked }
                when {
                    event.key in SceneTokens.PickKeys ->
                        if (event.type == KeyEventType.KeyUp) togglePicked()

                    direction != null -> if (event.type == KeyEventType.KeyDown) {
                        placed.movedTo(direction)?.let { onAction(DecorateAction.OnMove(it)) }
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
private fun itemActions(
    placed: PlacedItem,
    onAction: (DecorateAction) -> Unit,
): List<CustomAccessibilityAction> {
    val resources = LocalResources.current
    return remember(placed, onAction, resources) {
        val moves = SceneDirection.entries.mapNotNull { direction ->
            placed.movedTo(direction)?.let { moved ->
                resources.getString(direction.labelRes(placed.item.hangs)) to
                    DecorateAction.OnMove(moved)
            }
        }
        val flip = resources.getString(R.string.decorate_flip) to DecorateAction.OnFlip(placed.item)
        val recolor =
            resources.getString(R.string.decorate_action_color) to
                DecorateAction.OnColorClick(placed.item)
        val tools = listOfNotNull(
            flip.takeIf { placed.item.isFlippable },
            recolor.takeIf { placed.item.colors.isNotEmpty() },
            resources.getString(R.string.decorate_put_away) to
                DecorateAction.OnPutAway(placed.item),
        )
        (moves + tools).map { (label, action) ->
            CustomAccessibilityAction(label) {
                onAction(action)
                true
            }
        }
    }
}

/** The way this key moves a picked item, or null if it is not an arrow. */
private val Key.direction: SceneDirection?
    get() = when (this) {
        Key.DirectionLeft -> SceneDirection.Left
        Key.DirectionRight -> SceneDirection.Right
        Key.DirectionUp -> SceneDirection.Up
        Key.DirectionDown -> SceneDirection.Down
        else -> null
    }

@StringRes
private fun SceneDirection.labelRes(hangs: Boolean): Int = when (this) {
    SceneDirection.Left -> R.string.decorate_action_left

    SceneDirection.Right -> R.string.decorate_action_right

    SceneDirection.Up ->
        if (hangs) R.string.decorate_action_up else R.string.decorate_action_back

    SceneDirection.Down ->
        if (hangs) R.string.decorate_action_down else R.string.decorate_action_front
}

/** Tags tests find the scene and what is in it by. */
internal object ArrangedItemsTags {
    const val SCENE = "scene_decorate"

    fun pieceOf(item: PlaceableItem): String = "item_decorate_piece_${item.name}"
}

private object SceneTokens {
    /** The smallest an item is to the touch, however small it is drawn. */
    val TouchTarget: Dp = 48.dp

    /** What presses a button. */
    val PickKeys = setOf(Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar)
}

private const val PERCENT = 100

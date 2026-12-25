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

package com.debugyu.kongi.feature.habitlist.impl.component

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

/**
 * Remembers the state that lets one habit at a time be dragged to another place in [listState]'s
 * list. The rows' keys are the habit ids, and a habit moves only among rows of its own content
 * type.
 *
 * [onDragPast] is called with the dragged habit, another one and whether the first now belongs
 * below the second, again on each frame until the list shows it so. [onDrop] is called once the
 * dragged habit is let go.
 */
@Composable
internal fun rememberHabitDragState(
    listState: LazyListState,
    onDragPast: (habitId: Long, otherId: Long, isBelow: Boolean) -> Unit,
    onDrop: (habitId: Long) -> Unit,
): HabitDragState {
    val haptics = LocalHapticFeedback.current
    val motion = AppTheme.motion
    val scope = rememberCoroutineScope()
    val currentOnDragPast by rememberUpdatedState(onDragPast)
    val currentOnDrop by rememberUpdatedState(onDrop)
    val state = remember(listState, haptics, motion, scope) {
        HabitDragState(
            listState = listState,
            haptics = haptics,
            settleSpec = tween(motion.transition, easing = motion.easing),
            scope = scope,
            onDragPast = { habitId, otherId, isBelow ->
                currentOnDragPast(habitId, otherId, isBelow)
            },
            onDrop = { habitId -> currentOnDrop(habitId) },
        )
    }
    LaunchedEffect(state, state.heldId) {
        if (state.heldId != null) state.followFinger()
    }
    return state
}

/** Which habit is being dragged and how far its row is from its place in the list. */
@Stable
internal class HabitDragState(
    private val listState: LazyListState,
    private val haptics: HapticFeedback,
    private val settleSpec: AnimationSpec<Float>,
    private val scope: CoroutineScope,
    private val onDragPast: (habitId: Long, otherId: Long, isBelow: Boolean) -> Unit,
    private val onDrop: (habitId: Long) -> Unit,
) {
    /** The habit under the finger, or null. */
    var heldId: Long? by mutableStateOf(null)
        private set

    /** The habit gliding into its place after it was let go, or null. */
    private var settlingId: Long? by mutableStateOf(null)

    /** Where the finger holds the row's top, in the list's own coordinates. */
    private var heldTop by mutableFloatStateOf(0f)

    /** How much of the way to its place a settling row still has to go, from 1 to 0. */
    private var wayLeft by mutableFloatStateOf(0f)

    private var settling: Job? = null

    /** Returns whether the row of [habitId] is drawn away from its place in the list. */
    fun isMoving(habitId: Long): Boolean = habitId == heldId || habitId == settlingId

    /** How far below its place in the list the row of [habitId] is drawn, in pixels. */
    fun offsetOf(habitId: Long): Float {
        val item = itemOf(habitId)?.takeIf { isMoving(habitId) } ?: return 0f
        val share = if (habitId == heldId) 1f else wayLeft
        return (heldTop - item.offset) * share
    }

    /** Starts dragging [habitId], unless another finger already drags a habit. */
    fun pickUp(habitId: Long) {
        val item = itemOf(habitId)
        if (heldId != null || item == null) return
        settling?.cancel()
        heldTop = item.offset + offsetOf(habitId)
        settlingId = null
        heldId = habitId
        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
    }

    /** Moves the row of [habitId] down by [distance] pixels if it is the one held. */
    fun dragBy(habitId: Long, distance: Float) {
        if (habitId == heldId) heldTop += distance
    }

    /** Lets [habitId] go where it is, if it is the one held, and glides its row into place. */
    fun drop(habitId: Long) {
        if (habitId != heldId) return
        moveToNearestPlace()
        wayLeft = 1f
        settlingId = habitId
        heldId = null
        settling = scope.launch {
            animate(1f, 0f, animationSpec = settleSpec) { value, _ -> wayLeft = value }
            settlingId = null
        }
        haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
        onDrop(habitId)
    }

    /**
     * Keeps the list in step with the held row on every frame until cancelled: scrolls while the
     * row is past an edge, moves the habit to the place it is over, and ticks for each place it
     * passes.
     */
    suspend fun followFinger() {
        var lastFrame = withFrameNanos { it }
        var lastIndex = heldId?.let(::itemOf)?.index
        while (coroutineContext.isActive) {
            val frame = withFrameNanos { it }
            scrollPastEdge(seconds = (frame - lastFrame) / NANOS_PER_SECOND)
            moveToNearestPlace()
            val index = heldId?.let(::itemOf)?.index
            if (index != lastIndex) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            lastFrame = frame
            lastIndex = index
        }
    }

    /** The further the held row is past the top or the bottom edge, the faster this scrolls. */
    private fun scrollPastEdge(seconds: Float) {
        val held = heldId?.let(::itemOf) ?: return
        val layout = listState.layoutInfo
        val top = layout.viewportStartOffset + layout.beforeContentPadding
        val bottom = layout.viewportEndOffset - layout.afterContentPadding
        val pastTop = (heldTop - top).coerceAtMost(0f)
        val pastBottom = (heldTop + held.size - bottom).coerceAtLeast(0f)
        val distance = (pastTop + pastBottom) * SCROLLS_PER_SECOND * seconds
        if (distance != 0f) listState.dispatchRawDelta(distance)
    }

    private fun moveToNearestPlace() {
        val habitId = heldId ?: return
        val held = itemOf(habitId) ?: return
        val nearest = listState.layoutInfo.visibleItemsInfo
            .filter { it.contentType == held.contentType }
            .minByOrNull { abs(heldTop - it.topOnceTakenBy(held)) }
            ?: return
        val isNearer =
            abs(heldTop - nearest.topOnceTakenBy(held)) < abs(heldTop - held.offset)
        val otherId = nearest.key as? Long
        if (!isNearer || otherId == null) return
        // The list keeps its first visible row in place when rows move, so it would scroll along
        // with that row if it is one of the two.
        val first = listState.firstVisibleItemIndex
        if (first == held.index || first == nearest.index) {
            listState.requestScrollToItem(first, listState.firstVisibleItemScrollOffset)
        }
        onDragPast(habitId, otherId, nearest.index > held.index)
    }

    /**
     * Where the top of [held] would be if it took the place of this row. Rows differ in height, so
     * below its own place that is not where this row's top is now.
     */
    private fun LazyListItemInfo.topOnceTakenBy(held: LazyListItemInfo): Int =
        if (index > held.index) offset + size - held.size else offset

    private fun itemOf(habitId: Long): LazyListItemInfo? =
        listState.layoutInfo.visibleItemsInfo.find { it.key == habitId }

    private companion object {
        const val NANOS_PER_SECOND = 1_000_000_000f

        /** How many times the distance past the edge the list scrolls in a second. */
        const val SCROLLS_PER_SECOND = 8f
    }
}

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

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelIcon
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * The dots at the start of a habit's row that the habit is dragged by, up or down, without holding
 * first. A tap on them goes through to the row.
 *
 * Screen readers skip it; for them the row offers moving up and down as actions. A drag that ends
 * because the row goes away, as when the screen turns, drops the habit where it is.
 */
@Composable
internal fun HabitDragHandle(
    habitId: Long,
    dragState: HabitDragState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(HabitDragHandleTokens.TouchTarget)
            .testTag(HabitDragHandleTags.BTN_HABIT_DRAG)
            .pointerInput(habitId, dragState) {
                try {
                    detectVerticalDragGestures(
                        onDragStart = { dragState.pickUp(habitId) },
                        onDragEnd = { dragState.drop(habitId) },
                        onDragCancel = { dragState.drop(habitId) },
                    ) { change, distance ->
                        change.consume()
                        dragState.dragBy(habitId, distance)
                    }
                } finally {
                    dragState.drop(habitId)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        PixelIcon(
            icon = AppIcons.Grip,
            contentDescription = null,
            tint = AppTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Tags tests find the handles by. */
internal object HabitDragHandleTags {
    const val BTN_HABIT_DRAG = "btn_habit_drag"
}

private object HabitDragHandleTokens {
    val TouchTarget = 48.dp
}

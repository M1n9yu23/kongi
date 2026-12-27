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

package com.debugyu.kongi.feature.habitlist.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.feature.habitlist.impl.component.HabitDragHandle
import com.debugyu.kongi.feature.habitlist.impl.component.HabitDragState
import com.debugyu.kongi.feature.habitlist.impl.component.HabitListRow
import com.debugyu.kongi.feature.habitlist.impl.component.rememberHabitDragState
import com.debugyu.kongi.feature.habitlist.impl.model.HabitListItemUi
import java.time.DayOfWeek
import kotlin.math.roundToInt

/**
 * The list of every habit. Calls [onHabitClick] with the habit's id to open its detail screen,
 * [onAddHabit] to open the form for a new habit and [onBack] to leave. A failure shows in a
 * snackbar.
 */
@Composable
internal fun HabitListRoot(
    onHabitClick: (Long) -> Unit,
    onAddHabit: () -> Unit,
    onBack: () -> Unit,
    viewModel: HabitListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    state.userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message.resolve(context))
            viewModel.onAction(HabitListAction.OnMessageShown)
        }
    }

    Scaffold(
        snackbarHost = {
            PixelSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                    ),
                ),
            )
        },
        // The top bar pads for the status bar and the habits scroll behind the navigation bar.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        HabitListScreen(
            state = state,
            onAction = { action ->
                when (action) {
                    is HabitListAction.OnHabitClick -> onHabitClick(action.habitId)
                    HabitListAction.OnAddHabitClick -> onAddHabit()
                    HabitListAction.OnBackClick -> onBack()
                    else -> viewModel.onAction(action)
                }
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * A top bar with back and a button that adds a habit, then the habits the user keeps now and,
 * under a heading of their own, the archived ones. With no habit kept it says so and offers to
 * make one; while the habits load nothing is shown under the bar, and if they cannot be read it
 * says what to do instead.
 *
 * Two or more habits under one heading can be put in another order: by dragging the dots at the
 * start of a row, or with the row's actions for screen readers.
 */
@Composable
internal fun HabitListScreen(
    state: HabitListState,
    onAction: (HabitListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.habit_list_title)
    val listState = rememberLazyListState()
    val dragState = rememberHabitDragState(
        listState = listState,
        onDragPast = { habitId, otherId, isBelow ->
            onAction(HabitListAction.OnHabitDragPast(habitId, otherId, isBelow))
        },
        onDrop = { habitId -> onAction(HabitListAction.OnHabitDrop(habitId)) },
    )
    Column(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        PixelTopBar(
            title = title,
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.habit_list_back),
                    onClick = { onAction(HabitListAction.OnBackClick) },
                )
            },
            actions = {
                PixelIconButton(
                    icon = AppIcons.Add,
                    contentDescription = stringResource(R.string.habit_list_add_habit),
                    onClick = { onAction(HabitListAction.OnAddHabitClick) },
                )
            },
        )
        if (state.content == HabitListContent.LOADING) {
            ScreenLoading()
        } else {
            Habits(state, listState, dragState, onAction, Modifier.weight(1f))
        }
    }
}

/**
 * The scrolling part of the screen. It is composed only once there is something to show: a row
 * that joins a list already on screen fades in, which is for a habit brought back from the
 * archive and not for every row each time the screen opens.
 */
@Composable
private fun Habits(
    state: HabitListState,
    listState: LazyListState,
    dragState: HabitDragState,
    onAction: (HabitListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
            .add(
                WindowInsets(
                    left = spacing.screenMargin,
                    top = spacing.sectionGap,
                    right = spacing.screenMargin,
                    bottom = spacing.sectionGap,
                ),
            )
            .asPaddingValues(),
        verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
        if (state.content == HabitListContent.LOAD_FAILED) {
            item(key = KEY_MESSAGE) {
                PixelEmptyState(
                    title = stringResource(R.string.habit_list_load_failed_title),
                    message = stringResource(R.string.habit_list_load_failed_message),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            habitItems(state, dragState, onAction)
        }
    }
}

private fun LazyListScope.habitItems(
    state: HabitListState,
    dragState: HabitDragState,
    onAction: (HabitListAction) -> Unit,
) {
    if (state.habits.isEmpty()) {
        item(key = KEY_MESSAGE) { NoHabits(hasArchived = state.archived.isNotEmpty(), onAction) }
    }
    habitGroup(state.habits, HabitGroup.KEPT, dragState, onAction)
    if (state.archived.isNotEmpty()) {
        item(key = KEY_ARCHIVED_HEADER) { ArchivedHeader(Modifier.animateItem()) }
    }
    habitGroup(state.archived, HabitGroup.ARCHIVED, dragState, onAction)
}

/** The rows of [habits], which can be dragged among themselves when there are at least two. */
private fun LazyListScope.habitGroup(
    habits: List<HabitListItemUi>,
    group: HabitGroup,
    dragState: HabitDragState,
    onAction: (HabitListAction) -> Unit,
) {
    val canMove = habits.size > 1
    itemsIndexed(habits, key = { _, habit -> habit.id }, contentType = { _, _ -> group }) {
            index,
            habit,
        ->
        // A row away from its place follows the finger, so the list must not animate it as well.
        val placement = if (dragState.isMoving(habit.id)) {
            Modifier
                .zIndex(1f)
                .graphicsLayer {
                    translationY = dragState.offsetOf(habit.id).roundToInt().toFloat()
                }
        } else {
            Modifier.animateItem()
        }
        HabitListRow(
            habit = habit,
            onClick = { onAction(HabitListAction.OnHabitClick(habit.id)) },
            modifier = placement.then(
                if (canMove) {
                    Modifier.moveActions(habit.id, index, count = habits.size, onAction)
                } else {
                    Modifier
                },
            ),
            raised = habit.id == dragState.heldId,
            dragHandle = if (canMove) {
                { HabitDragHandle(habit.id, dragState) }
            } else {
                null
            },
        )
    }
}

/**
 * Tells screen readers that the row is at [index] of [count] and lets them move it one place up or
 * down.
 */
@Composable
private fun Modifier.moveActions(
    habitId: Long,
    index: Int,
    count: Int,
    onAction: (HabitListAction) -> Unit,
): Modifier {
    val place = stringResource(R.string.habit_list_place, index + 1, count)
    val moveUp = stringResource(R.string.habit_list_move_up)
    val moveDown = stringResource(R.string.habit_list_move_down)
    return semantics {
        stateDescription = place
        customActions = buildList {
            if (index > 0) {
                add(
                    CustomAccessibilityAction(moveUp) {
                        onAction(HabitListAction.OnMoveUpClick(habitId))
                        true
                    },
                )
            }
            if (index < count - 1) {
                add(
                    CustomAccessibilityAction(moveDown) {
                        onAction(HabitListAction.OnMoveDownClick(habitId))
                        true
                    },
                )
            }
        }
    }
}

/**
 * Says no habit is kept now and offers to make one. With archived habits below it also points
 * to them, since one of those can be brought back instead.
 */
@Composable
private fun NoHabits(hasArchived: Boolean, onAction: (HabitListAction) -> Unit) {
    PixelEmptyState(
        title = stringResource(
            if (hasArchived) {
                R.string.habit_list_none_kept_title
            } else {
                R.string.habit_list_empty_title
            },
        ),
        message = stringResource(
            if (hasArchived) {
                R.string.habit_list_none_kept_message
            } else {
                R.string.habit_list_empty_message
            },
        ),
        modifier = Modifier.fillMaxWidth(),
        action = {
            PrimaryActionButton(
                text = stringResource(R.string.habit_list_empty_action),
                onClick = { onAction(HabitListAction.OnAddHabitClick) },
            )
        },
    )
}

/** The heading above the archived habits and what being archived means. */
@Composable
private fun ArchivedHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(top = AppTheme.spacing.sectionGap),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = stringResource(R.string.habit_list_archived_heading),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.labelLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.habit_list_archived_message),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.proseTextStyle,
        )
    }
}

/** Which heading a habit is listed under. A habit is dragged only among its own group. */
private enum class HabitGroup { KEPT, ARCHIVED }

private const val KEY_MESSAGE = "message"
private const val KEY_ARCHIVED_HEADER = "archived_header"

@Composable
private fun HabitListScreenPreview(state: HabitListState) {
    AppTheme { HabitListScreen(state = state, onAction = {}) }
}

private val PreviewHabits = listOf(
    HabitListItemUi(1, "아침에 물 한 잔", HabitIcon.WATER, Schedule.Daily, 1),
    HabitListItemUi(
        id = 2,
        name = "책 열 쪽 읽기",
        icon = HabitIcon.BOOK,
        schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)),
        dailyTarget = 1,
    ),
    HabitListItemUi(3, "스트레칭", HabitIcon.STRETCH, Schedule.Daily, 3),
)

@Preview(name = "Habits", showBackground = true)
@Composable
private fun HabitsPreview() = HabitListScreenPreview(
    HabitListState(
        content = HabitListContent.READY,
        habits = PreviewHabits,
        archived = listOf(HabitListItemUi(4, "영어 단어 외우기", HabitIcon.PENCIL, Schedule.Daily, 1)),
    ),
)

@Preview(name = "Empty", showBackground = true)
@Composable
private fun EmptyPreview() =
    HabitListScreenPreview(HabitListState(content = HabitListContent.READY))

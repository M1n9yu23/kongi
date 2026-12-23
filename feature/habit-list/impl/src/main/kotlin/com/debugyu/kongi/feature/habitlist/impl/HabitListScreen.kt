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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.feature.habitlist.impl.component.HabitListRow
import com.debugyu.kongi.feature.habitlist.impl.model.HabitListItemUi
import java.time.DayOfWeek

/**
 * The list of every habit. Calls [onHabitClick] with the habit's id to open its detail screen,
 * [onAddHabit] to open the form for a new habit and [onBack] to leave.
 */
@Composable
internal fun HabitListRoot(
    onHabitClick: (Long) -> Unit,
    onAddHabit: () -> Unit,
    onBack: () -> Unit,
    viewModel: HabitListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
        HabitListScreen(
            state = state,
            onAction = { action ->
                when (action) {
                    is HabitListAction.OnHabitClick -> onHabitClick(action.habitId)
                    HabitListAction.OnAddHabitClick -> onAddHabit()
                    HabitListAction.OnBackClick -> onBack()
                }
            },
        )
    }
}

/**
 * A top bar with back and a button that adds a habit, then the habits the user keeps now and,
 * under a heading of their own, the archived ones. With no habit kept it says so and offers to
 * make one; while the habits load the list stays empty, and if they cannot be read it says what
 * to do instead.
 */
@Composable
internal fun HabitListScreen(
    state: HabitListState,
    onAction: (HabitListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val title = stringResource(R.string.habit_list_title)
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
        LazyColumn(
            modifier = Modifier.weight(1f),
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
            when (state.content) {
                HabitListContent.LOADING -> item(key = KEY_MESSAGE) { ScreenLoading() }

                HabitListContent.LOAD_FAILED -> item(key = KEY_MESSAGE) {
                    PixelEmptyState(
                        title = stringResource(R.string.habit_list_load_failed_title),
                        message = stringResource(R.string.habit_list_load_failed_message),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                HabitListContent.READY -> habitItems(state, onAction)
            }
        }
    }
}

private fun LazyListScope.habitItems(state: HabitListState, onAction: (HabitListAction) -> Unit) {
    if (state.habits.isEmpty()) {
        item(key = KEY_MESSAGE) { NoHabits(hasArchived = state.archived.isNotEmpty(), onAction) }
    }
    items(state.habits, key = { it.id }) { habit ->
        HabitListRow(
            habit = habit,
            onClick = { onAction(HabitListAction.OnHabitClick(habit.id)) },
            modifier = Modifier.animateItem(),
        )
    }
    if (state.archived.isNotEmpty()) {
        item(key = KEY_ARCHIVED_HEADER) { ArchivedHeader(Modifier.animateItem()) }
    }
    items(state.archived, key = { it.id }) { habit ->
        HabitListRow(
            habit = habit,
            onClick = { onAction(HabitListAction.OnHabitClick(habit.id)) },
            modifier = Modifier.animateItem(),
        )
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

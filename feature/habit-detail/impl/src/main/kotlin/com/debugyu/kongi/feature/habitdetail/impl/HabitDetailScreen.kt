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

package com.debugyu.kongi.feature.habitdetail.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.feature.habitdetail.impl.component.HabitCalendarPanel
import com.debugyu.kongi.feature.habitdetail.impl.component.HabitStatsPanel
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDetailUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitStatsUi
import com.debugyu.kongi.ui.habit.HabitIconImage
import com.debugyu.kongi.ui.habit.habitScheduleText
import java.time.DayOfWeek

/**
 * The detail screen of the habit with [habitId]. Shows failures in a snackbar, calls [onEdit] to
 * open the habit form and [onBack] to leave.
 */
@Composable
internal fun HabitDetailRoot(
    habitId: Long,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    viewModel: HabitDetailViewModel =
        hiltViewModel<HabitDetailViewModel, HabitDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(habitId) },
        ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    state.userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message.resolve(context))
            viewModel.onAction(HabitDetailAction.OnMessageShown)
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
        // The top bar pads for the status bar and the record scrolls behind the navigation bar.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        HabitDetailScreen(
            state = state,
            onAction = { action ->
                when (action) {
                    HabitDetailAction.OnEditClick -> onEdit()
                    HabitDetailAction.OnBackClick -> onBack()
                    else -> viewModel.onAction(action)
                }
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * A top bar with back, the habit's name and an edit button, then the habit's pixel icon with how
 * often it repeats and whether it is archived, its record, and a month of its calendar, where a past
 * day can be picked and changed; the screen stays above the keyboard meanwhile. While the habit
 * loads the screen below the bar stays empty; a habit that is gone or could not be read gets a
 * message and a way back instead.
 */
@Composable
internal fun HabitDetailScreen(
    state: HabitDetailState,
    onAction: (HabitDetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val habit = state.habit
    val title = habit?.name ?: stringResource(R.string.habit_detail_title)
    Column(modifier = modifier.fillMaxSize().imePadding().semantics { paneTitle = title }) {
        PixelTopBar(
            title = title,
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.habit_detail_back),
                    onClick = { onAction(HabitDetailAction.OnBackClick) },
                )
            },
            actions = {
                if (habit != null) {
                    PixelIconButton(
                        icon = AppIcons.Edit,
                        contentDescription = stringResource(R.string.habit_detail_edit),
                        onClick = { onAction(HabitDetailAction.OnEditClick) },
                    )
                }
            },
        )
        when (state.content) {
            HabitDetailContent.LOADING -> ScreenLoading()

            HabitDetailContent.FOUND -> if (habit != null) HabitRecord(habit, state, onAction)

            HabitDetailContent.MISSING -> Unavailable(
                title = stringResource(R.string.habit_detail_missing_title),
                message = stringResource(R.string.habit_detail_missing_message),
                onAction = onAction,
            )

            HabitDetailContent.LOAD_FAILED -> Unavailable(
                title = stringResource(R.string.habit_detail_load_failed_title),
                message = stringResource(R.string.habit_detail_load_failed_message),
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun HabitRecord(
    habit: HabitDetailUi,
    state: HabitDetailState,
    onAction: (HabitDetailAction) -> Unit,
) {
    val spacing = AppTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                ),
            )
            .padding(horizontal = spacing.screenMargin, vertical = spacing.sectionGap),
        verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
    ) {
        HabitSummary(habit)
        state.stats?.let { HabitStatsPanel(it) }
        state.calendar?.let {
            HabitCalendarPanel(
                calendar = it,
                day = state.day,
                onAction = onAction,
                hasOwnDays = habit.schedule !is Schedule.TimesPerWeek,
            )
        }
        if (state.isRecordFailed) {
            Text(
                text = stringResource(R.string.habit_detail_stats_failed),
                color = AppTheme.colorScheme.onSurfaceVariant,
                style = AppTheme.proseTextStyle,
            )
        }
    }
}

/** The habit's icon beside how often it repeats and, for an archived habit, what that means. */
@Composable
private fun HabitSummary(habit: HabitDetailUi) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.screenMargin),
    ) {
        // Decorative: the top bar names the habit.
        HabitIconImage(icon = habit.icon, artPixelSize = HabitDetailTokens.IconArtPixel)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
        ) {
            Text(
                text = habitScheduleText(habit.schedule, habit.dailyTarget),
                color = AppTheme.colorScheme.onSurface,
                style = AppTheme.typography.bodyLarge,
            )
            if (habit.isArchived) {
                Text(
                    text = stringResource(R.string.habit_detail_archived),
                    color = AppTheme.colorScheme.onSurfaceVariant,
                    style = AppTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun Unavailable(title: String, message: String, onAction: (HabitDetailAction) -> Unit) {
    PixelEmptyState(
        title = title,
        message = message,
        modifier = Modifier.fillMaxSize(),
        action = {
            SecondaryActionButton(
                text = stringResource(R.string.habit_detail_go_back),
                onClick = { onAction(HabitDetailAction.OnBackClick) },
            )
        },
    )
}

private object HabitDetailTokens {
    /** The habit's icon at the size of the form's icon picker, so it reads as the same picture. */
    val IconArtPixel = 4.dp
}

@Composable
private fun HabitDetailScreenPreview(state: HabitDetailState) {
    AppTheme { HabitDetailScreen(state = state, onAction = {}) }
}

private val PreviewHabit = HabitDetailUi(
    name = "책 열 쪽 읽기",
    icon = HabitIcon.BOOK,
    schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)),
    dailyTarget = 2,
    isArchived = false,
)

@Preview(name = "Found", showBackground = true)
@Composable
private fun FoundPreview() = HabitDetailScreenPreview(
    HabitDetailState(
        content = HabitDetailContent.FOUND,
        habit = PreviewHabit,
        stats = HabitStatsUi(
            currentStreak = 4,
            longestStreak = 9,
            recentFilledDays = 10,
            recentDueDays = 13,
            recentPercent = 76,
        ),
    ),
)

@Preview(name = "New habit", showBackground = true)
@Composable
private fun NewHabitPreview() = HabitDetailScreenPreview(
    HabitDetailState(
        content = HabitDetailContent.FOUND,
        habit = PreviewHabit.copy(isArchived = true),
        stats = HabitStatsUi(0, 0, 0, 0, recentPercent = null),
    ),
)

@Preview(name = "Missing", showBackground = true)
@Composable
private fun MissingPreview() =
    HabitDetailScreenPreview(HabitDetailState(content = HabitDetailContent.MISSING))

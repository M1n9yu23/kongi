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

package com.debugyu.kongi.feature.today.impl

import android.text.format.DateFormat
import androidx.activity.compose.ReportDrawnWhen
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.component.TodayHabitRow
import com.debugyu.kongi.feature.today.impl.component.TodayKongi
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The app's home screen. Shows failures in a snackbar, plays the confirm haptic each time a
 * check-in is saved, calls [onAddHabit] to open the form for a new habit, [onOpenHabitList] to
 * open the list of every habit, [onOpenKongiRoom] to open Kongi's room and [onOpenSettings] to open
 * the settings. Reports the activity fully drawn once today's habits have loaded, so startup timing
 * ends when the list is on screen.
 */
@Composable
internal fun TodayRoot(
    onAddHabit: () -> Unit,
    onOpenHabitList: () -> Unit,
    onOpenKongiRoom: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Startup is over once the habits due today are on screen, not when the first frame is.
    ReportDrawnWhen { !state.isLoading }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    state.userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message.resolve(context))
            viewModel.onAction(TodayAction.OnMessageShown)
        }
    }
    FeedingHaptic(feedings = state.feedings)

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
        // The screen lays itself out under the bars: the top bar pads for the status bar and the
        // list scrolls behind the navigation bar.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        TodayScreen(
            state = state,
            onAction = { action ->
                when (action) {
                    TodayAction.OnAddHabitClick -> onAddHabit()
                    TodayAction.OnHabitListClick -> onOpenHabitList()
                    TodayAction.OnKongiClick -> onOpenKongiRoom()
                    TodayAction.OnSettingsClick -> onOpenSettings()
                    else -> viewModel.onAction(action)
                }
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * Plays the confirm haptic when [feedings] goes up: a check-in was saved. Nothing plays when the
 * screen first shows or comes back.
 */
@Composable
private fun FeedingHaptic(feedings: Int) {
    val haptics = LocalHapticFeedback.current
    val playedFor = remember { mutableIntStateOf(feedings) }
    LaunchedEffect(feedings) {
        if (feedings >
            playedFor.intValue
        ) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        }
        playedFor.intValue = feedings
    }
}

/**
 * Today's date in the top bar with buttons that open the list of every habit and the settings,
 * Kongi with how far today has come, and the habits due today. Kongi opens its room. With no
 * habit due it explains where habits come from and offers to make one; while the first load runs
 * the list stays empty rather than flashing that message.
 */
@Composable
internal fun TodayScreen(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val title = stringResource(R.string.today_title)
    Column(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        PixelTopBar(
            title = rememberDateTitle(state.date),
            actions = {
                PixelIconButton(
                    icon = AppIcons.Checklist,
                    contentDescription = stringResource(R.string.today_habit_list),
                    onClick = { onAction(TodayAction.OnHabitListClick) },
                    modifier = Modifier.testTag(TodayScreenTags.BTN_HABIT_LIST),
                )
                PixelIconButton(
                    icon = AppIcons.Settings,
                    contentDescription = stringResource(R.string.today_settings),
                    onClick = { onAction(TodayAction.OnSettingsClick) },
                    modifier = Modifier.testTag(TodayScreenTags.BTN_SETTINGS),
                )
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f).testTag(TodayScreenTags.LIST_TODAY),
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
            item(key = KEY_KONGI) {
                TodayKongi(
                    name = state.kongiName,
                    stage = state.stage,
                    mood = state.mood,
                    feedings = state.feedings,
                    progress = state.progress,
                    onClick = { onAction(TodayAction.OnKongiClick) },
                )
            }
            when {
                state.isLoading -> Unit

                state.habits.isEmpty() -> item(key = KEY_EMPTY) {
                    PixelEmptyState(
                        title = stringResource(R.string.today_empty_title),
                        message = stringResource(R.string.today_empty_message),
                        modifier = Modifier.fillMaxWidth(),
                        action = {
                            PrimaryActionButton(
                                text = stringResource(R.string.today_empty_action),
                                onClick = { onAction(TodayAction.OnAddHabitClick) },
                            )
                        },
                    )
                }

                else -> items(state.habits, key = { it.id }) { habit ->
                    TodayHabitRow(
                        habit = habit,
                        onCheckIn = { onAction(TodayAction.OnCheckInClick(habit.id)) },
                        onUndo = { onAction(TodayAction.OnUndoClick(habit.id)) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

/** [date] as the locale writes a weekday with its day and month, such as "Saturday, December 12". */
@Composable
private fun rememberDateTitle(date: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(date, locale) {
        val pattern = keepMonthWithDay(DateFormat.getBestDateTimePattern(locale, DATE_SKELETON))
        date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}

/**
 * [pattern] with the space between the month name and the day number made non-breaking, so a
 * title too long for one line wraps as "Saturday," / "December 19" rather than leaving the day
 * number alone on the second line. Patterns that put other text between the two are returned
 * unchanged.
 */
internal fun keepMonthWithDay(pattern: String): String = pattern
    .replace(MONTH_THEN_DAY, "$1$NO_BREAK_SPACE$2")
    .replace(DAY_THEN_MONTH, "$1$NO_BREAK_SPACE$2")

/** Tags tests and the startup benchmarks find the screen's controls by. */
internal object TodayScreenTags {
    const val BTN_HABIT_LIST = "btn_today_habit_list"
    const val BTN_SETTINGS = "btn_today_settings"
    const val LIST_TODAY = "list_today"
}

/** Month name, day and weekday, ordered and punctuated by the locale. */
private const val DATE_SKELETON = "MMMMdEEEE"

/** A full month name followed by the day, as in "MMMM d". */
private val MONTH_THEN_DAY = Regex("""([ML]{3,}) (d{1,2})""")

/** The day, with the period some locales put after it, followed by a full month name. */
private val DAY_THEN_MONTH = Regex("""(d{1,2}\.?) ([ML]{3,})""")
private const val NO_BREAK_SPACE = '\u00A0'
private const val KEY_KONGI = "kongi"
private const val KEY_EMPTY = "empty"

@Composable
private fun TodayScreenPreview(state: TodayState) {
    AppTheme { TodayScreen(state = state, onAction = {}) }
}

private val PreviewDate = LocalDate.of(2026, 12, 12)

private val PreviewHabits = listOf(
    TodayHabitUi(
        id = 1,
        name = "아침에 물 한 잔",
        icon = HabitIcon.WATER,
        count = 1,
        target = 1,
        isFilled = true,
    ),
    TodayHabitUi(
        id = 2,
        name = "스트레칭",
        icon = HabitIcon.STRETCH,
        count = 1,
        target = 3,
        isFilled = false,
    ),
    TodayHabitUi(
        id = 3,
        name = "책 열 쪽 읽기",
        icon = HabitIcon.BOOK,
        count = 0,
        target = 1,
        isFilled = false,
    ),
)

@Preview(name = "Habits", showBackground = true)
@Composable
private fun HabitsPreview() = TodayScreenPreview(
    TodayState(
        date = PreviewDate,
        kongiName = "콩이",
        stage = KongiStage.Baby,
        mood = KongiMood.Cheerful,
        habits = PreviewHabits,
        progress = TodayProgressUi(UiText.DynamicString("오늘 습관 3개 중 1개를 지켰어요"), 1 / 3f),
        isLoading = false,
    ),
)

@Preview(name = "Empty", showBackground = true)
@Composable
private fun EmptyPreview() = TodayScreenPreview(
    TodayState(date = PreviewDate, kongiName = "콩이", isLoading = false),
)

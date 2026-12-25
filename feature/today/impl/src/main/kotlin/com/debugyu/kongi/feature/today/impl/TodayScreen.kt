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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.StatusBarIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.presentation.DeviceConfiguration
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.currentDeviceConfiguration
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.component.TodayHabitRow
import com.debugyu.kongi.feature.today.impl.component.TodayHouse
import com.debugyu.kongi.feature.today.impl.component.TodaySummary
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The app's home screen. Shows failures in a snackbar, plays the confirm haptic each time a
 * check-in is saved, calls [onAddHabit] to open the form for a new habit, [onOpenHabitList] to
 * open the list of every habit, [onDecorate] to arrange the house, [onOpenPostcards] to look at the
 * postcards, [onOpenKongiRoom] to open Kongi's room and [onOpenSettings] to open the settings.
 * Reports the activity fully drawn once today's habits have loaded, so startup timing ends when the
 * list is on screen.
 */
@Composable
internal fun TodayRoot(
    onAddHabit: () -> Unit,
    onOpenHabitList: () -> Unit,
    onDecorate: (HousePlace) -> Unit,
    onOpenPostcards: (hasUnread: Boolean) -> Unit,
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
        // The screen lays itself out under the bars: the house reaches the top edge and the list
        // scrolls behind the navigation bar.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        TodayScreen(
            state = state,
            onAction = { action ->
                when (action) {
                    TodayAction.OnAddHabitClick -> onAddHabit()
                    TodayAction.OnHabitListClick -> onOpenHabitList()
                    is TodayAction.OnDecorateClick -> onDecorate(action.place)
                    TodayAction.OnPostcardsClick -> onOpenPostcards(state.unreadPostcards > 0)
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
 * Kongi's house, what today comes to and the habits due today. Kongi opens its growth, the button
 * over the house arranges it, and the buttons beside the date open the list of every habit and the
 * settings.
 *
 * In a narrow window they are one list, with the house at the top, under the status bar; it scrolls
 * away with the rest. A wider one keeps the house on the left while the habits scroll on the right.
 *
 * With no habit due it explains where habits come from and offers to make one. Until everything has
 * loaded the screen stays empty, rather than showing a house the user has arranged differently.
 */
@Composable
internal fun TodayScreen(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    modifier: Modifier = Modifier,
    configuration: DeviceConfiguration = currentDeviceConfiguration(),
) {
    val title = stringResource(R.string.today_title)
    val pagerState = rememberPagerState { HousePlace.entries.size }
    Box(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        when {
            state.isLoading -> ScreenLoading()

            configuration == DeviceConfiguration.MOBILE_PORTRAIT ->
                StackedToday(state, onAction, pagerState)

            else -> SideBySideToday(
                state = state,
                onAction = onAction,
                pagerState = pagerState,
                // A phone on its side has no room for anything under the house.
                summaryUnderHouse = configuration != DeviceConfiguration.MOBILE_LANDSCAPE,
            )
        }
    }
}

@Composable
private fun StackedToday(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    pagerState: PagerState,
) {
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val statusBarHeight = WindowInsets.statusBars.getTop(density)
    val isBarOverPlainWall by remember(density, statusBarHeight) {
        val room = with(density) { TodayScreenTokens.PlainTop.roundToPx() } - statusBarHeight
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 &&
                listState.firstVisibleItemScrollOffset <= room.coerceAtLeast(0)
        }
    }
    val sides = Modifier.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
    )
    if (isBarOverPlainWall) {
        val light = state.conditions.light
        StatusBarIcons(
            dark = when (HousePlace.entries[pagerState.currentPage]) {
                HousePlace.Cabin -> light.isWallPale
                HousePlace.Yard -> light.isSkyPale
            },
        )
    }
    Box {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag(TodayScreenTags.LIST_TODAY),
            contentPadding = listEndPadding(),
        ) {
            item(key = KEY_HOUSE) { House(state, onAction, pagerState) }
            item(key = KEY_SUMMARY) { Summary(state, onAction, sides) }
            habits(state, onAction, sides)
        }
        if (!isBarOverPlainWall) {
            // Keeps the clock and the icons readable over what scrolls under them.
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(AppTheme.colorScheme.background),
            )
        }
    }
}

@Composable
private fun SideBySideToday(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    pagerState: PagerState,
    summaryUnderHouse: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        ) {
            // Measured after the summary, so that the picture gives way and not the text.
            House(
                state = state,
                onAction = onAction,
                pagerState = pagerState,
                modifier = Modifier.weight(1f, fill = false),
                buttonTopGap = AppTheme.spacing.itemGap,
            )
            if (summaryUnderHouse) Summary(state, onAction)
        }
        Spacer(
            modifier = Modifier
                .fillMaxHeight()
                .width(AppTheme.spacing.uiPixel)
                .background(AppTheme.colorScheme.outline),
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag(TodayScreenTags.LIST_TODAY),
            contentPadding = listEndPadding(),
        ) {
            if (!summaryUnderHouse) item(key = KEY_SUMMARY) { Summary(state, onAction) }
            habits(state, onAction)
        }
    }
}

@Composable
private fun House(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    buttonTopGap: Dp = 0.dp,
) {
    TodayHouse(
        house = state.house,
        conditions = state.conditions,
        name = state.kongiName,
        stage = state.stage,
        mood = state.mood,
        feedings = state.feedings,
        act = state.act,
        onKongiClick = { onAction(TodayAction.OnKongiClick) },
        onDecorateClick = { onAction(TodayAction.OnDecorateClick(it)) },
        unreadPostcards = state.unreadPostcards,
        onPostcardsClick = { onAction(TodayAction.OnPostcardsClick) },
        pagerState = pagerState,
        modifier = modifier,
        buttonTopGap = buttonTopGap,
    )
}

@Composable
private fun Summary(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    TodaySummary(
        date = rememberDateTitle(state.date),
        progress = state.progress,
        leaves = state.leaves,
        onHabitListClick = { onAction(TodayAction.OnHabitListClick) },
        onSettingsClick = { onAction(TodayAction.OnSettingsClick) },
        modifier = modifier,
    )
}

/** The habits due today, or what to do when there are none. [modifier] applies to each item. */
private fun LazyListScope.habits(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.habits.isEmpty()) {
        item(key = KEY_EMPTY) { NoHabits(onAction, modifier) }
    }
    items(state.habits, key = { it.id }) { habit ->
        TodayHabitRow(
            habit = habit,
            onCheckIn = { onAction(TodayAction.OnCheckInClick(habit.id)) },
            onUndo = { onAction(TodayAction.OnUndoClick(habit.id)) },
            modifier = modifier
                .animateItem()
                .padding(horizontal = AppTheme.spacing.screenMargin)
                .padding(top = AppTheme.spacing.itemGap),
        )
    }
}

@Composable
private fun NoHabits(onAction: (TodayAction) -> Unit, modifier: Modifier = Modifier) {
    PixelEmptyState(
        title = stringResource(R.string.today_empty_title),
        message = stringResource(R.string.today_empty_message),
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = AppTheme.spacing.screenMargin,
                vertical = AppTheme.spacing.sectionGap,
            ),
        action = {
            PrimaryActionButton(
                text = stringResource(R.string.today_empty_action),
                onClick = { onAction(TodayAction.OnAddHabitClick) },
            )
        },
    )
}

/** Room under the last habit, above the navigation bar the list scrolls behind. */
@Composable
private fun listEndPadding(): PaddingValues = WindowInsets.safeDrawing
    .only(WindowInsetsSides.Bottom)
    .add(WindowInsets(bottom = AppTheme.spacing.sectionGap))
    .asPaddingValues()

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

/** Tags tests and the startup benchmarks find the screen by. */
internal object TodayScreenTags {
    const val LIST_TODAY = "list_today"
}

/** Month name, day and weekday, ordered and punctuated by the locale. */
private const val DATE_SKELETON = "MMMMdEEEE"

/** A full month name followed by the day, as in "MMMM d". */
private val MONTH_THEN_DAY = Regex("""([ML]{3,}) (d{1,2})""")

/** The day, with the period some locales put after it, followed by a full month name. */
private val DAY_THEN_MONTH = Regex("""(d{1,2}\.?) ([ML]{3,})""")
private const val NO_BREAK_SPACE = '\u00A0'
private object TodayScreenTokens {
    /** The top of the house that is only wall or sky, above the lamp, the window and the sun. */
    val PlainTop = 56.dp
}

private const val KEY_HOUSE = "house"
private const val KEY_SUMMARY = "summary"
private const val KEY_EMPTY = "empty"

@Composable
private fun TodayScreenPreview(
    state: TodayState,
    configuration: DeviceConfiguration = DeviceConfiguration.MOBILE_PORTRAIT,
) {
    AppTheme { TodayScreen(state = state, onAction = {}, configuration = configuration) }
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

@Composable
private fun HabitsPreview(configuration: DeviceConfiguration) = TodayScreenPreview(
    TodayState(
        date = PreviewDate,
        kongiName = "콩이",
        stage = KongiStage.Baby,
        mood = KongiMood.Cheerful,
        habits = PreviewHabits,
        progress = TodayProgressUi(UiText.DynamicString("오늘 습관 3개 중 1개를 지켰어요"), 1 / 3f),
        leaves = 128,
        isLoading = false,
    ),
    configuration,
)

@Preview(name = "Habits", showBackground = true)
@Composable
private fun HabitsPreview() = HabitsPreview(DeviceConfiguration.MOBILE_PORTRAIT)

@Preview(name = "Phone on its side", showBackground = true, widthDp = 891, heightDp = 411)
@Composable
private fun LandscapePreview() = HabitsPreview(DeviceConfiguration.MOBILE_LANDSCAPE)

@Preview(name = "Unfolded", showBackground = true, widthDp = 851, heightDp = 883)
@Composable
private fun UnfoldedPreview() = HabitsPreview(DeviceConfiguration.TABLET_LANDSCAPE)

@Preview(name = "Empty", showBackground = true)
@Composable
private fun EmptyPreview() = TodayScreenPreview(
    TodayState(date = PreviewDate, kongiName = "콩이", isLoading = false),
)

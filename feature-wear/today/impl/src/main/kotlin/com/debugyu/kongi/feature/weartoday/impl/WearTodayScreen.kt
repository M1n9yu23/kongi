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

package com.debugyu.kongi.feature.weartoday.impl

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.FailureConfirmationDialog
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.confirmationDialogCurvedText
import androidx.wear.tooling.preview.devices.WearDevices
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.pixelart.SteppedCornerShape
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.weartoday.impl.component.WearHabitButton
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import com.debugyu.kongi.ui.pet.Kongi
import java.time.LocalDate
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

private object WearTodayTokens {
    /** Four device pixels per art pixel on a 2x watch: Kongi is 64 dp, a third of the screen. */
    val KongiArtPixel = 2.dp

    /** Two UI pixels between rows, so their stepped corners read as separate buttons. */
    val ItemSpacing = 4.dp

    /** Keeps a message's longest lines clear of the round edge. */
    val MessageHorizontalPadding = 24.dp

    /** The press ripple stays inside stepped corners, like a habit button's. */
    val KongiPressShape = SteppedCornerShape(steps = 2, unit = 2.dp)
}

/** The watch's today screen, wired to its ViewModel. */
@Composable
internal fun WearTodayRoot(
    onOpenKongi: () -> Unit,
    onOpenLicenses: () -> Unit,
    viewModel: WearTodayViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Read here: the dialog's curved text builder is not composable.
    val messageText = state.userMessage?.asString().orEmpty()
    val messageStyle = ConfirmationDialogDefaults.curvedTextStyle

    WearTodayScreen(
        state = state,
        onAction = { action ->
            when (action) {
                WearTodayAction.OnKongiClick -> onOpenKongi()
                WearTodayAction.OnLicensesClick -> onOpenLicenses()
                else -> viewModel.onAction(action)
            }
        },
    )

    FailureConfirmationDialog(
        visible = state.userMessage != null,
        onDismissRequest = { viewModel.onAction(WearTodayAction.OnMessageShown) },
        curvedText = { confirmationDialogCurvedText(messageText, messageStyle) },
    )
}

/**
 * Kongi at the top, how far today has come, and a button per habit due today; a tap on Kongi
 * opens its screen. Until the phone's list for today is here, a short message in the middle says
 * what is missing and what to do.
 */
@Composable
internal fun WearTodayScreen(
    state: WearTodayState,
    onAction: (WearTodayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.wear_today_title)
    val screenModifier = modifier.semantics { paneTitle = title }
    when (state.content) {
        WearTodayContent.LOADING -> ScreenScaffold(modifier = screenModifier) {}

        WearTodayContent.READY -> HabitList(state, onAction, screenModifier)

        WearTodayContent.NOT_RECEIVED -> Message(
            text = stringResource(R.string.wear_today_not_received),
            modifier = screenModifier,
        )

        WearTodayContent.NOT_ADOPTED -> Message(
            text = stringResource(R.string.wear_today_not_adopted),
            modifier = screenModifier,
        )

        WearTodayContent.OUTDATED -> Message(
            text = stringResource(R.string.wear_today_outdated),
            modifier = screenModifier,
        ) {
            KongiSprite(state)
        }
    }
}

/**
 * Items keep their size while they scroll past the curved edge instead of shrinking with Wear's
 * list transformation: a fractional scale would blur Kongi, the icons and the pixel font.
 */
@Composable
private fun HabitList(
    state: WearTodayState,
    onAction: (WearTodayAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columnState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = columnState, modifier = modifier) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(WearTodayTokens.ItemSpacing),
        ) {
            item(key = "kongi") {
                KongiSprite(state, onClick = { onAction(WearTodayAction.OnKongiClick) })
            }
            item(key = "progress") {
                val text = state.progress?.asString()
                    ?: stringResource(WatchTodayR.string.watch_today_progress_empty)
                ProgressHeader(text)
            }
            items(state.habits, key = { it.id }) { habit ->
                WearHabitButton(
                    habit = habit,
                    onClick = { onAction(WearTodayAction.OnHabitClick(habit.id)) },
                    onLongClick = { onAction(WearTodayAction.OnHabitLongClick(habit.id)) }
                        .takeIf { habit.count > 0 },
                    modifier = Modifier.minimumVerticalContentPadding(
                        ButtonDefaults.minimumVerticalListContentPadding,
                    ),
                )
            }
            item(key = "licenses") {
                LicensesButton(
                    onClick = { onAction(WearTodayAction.OnLicensesClick) },
                    modifier = Modifier.minimumVerticalContentPadding(
                        ButtonDefaults.minimumVerticalListContentPadding,
                    ),
                )
            }
        }
    }
}

/** Kongi in the middle of the row; with [onClick], Kongi itself is a button that calls it. */
@Composable
private fun KongiSprite(state: WearTodayState, onClick: (() -> Unit)? = null) {
    val centered = Modifier
        .fillMaxWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)
    Kongi(
        stage = state.stage,
        mood = state.mood,
        artPixelSize = WearTodayTokens.KongiArtPixel,
        onDark = true,
        feedings = state.feedings,
        modifier = if (onClick == null) {
            centered
        } else {
            centered
                .clip(WearTodayTokens.KongiPressShape)
                .clickable(
                    onClickLabel = stringResource(R.string.wear_today_open_kongi),
                    role = Role.Button,
                    onClick = onClick,
                )
        },
    )
}

/**
 * The way to the open source licenses, at the very end of the list. The watch has no settings
 * screen, so it sits here, as a text button that does not compete with the habits.
 */
@Composable
private fun LicensesButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    CompactButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally),
        colors = ButtonDefaults.childButtonColors(),
        label = { Text(text = stringResource(R.string.wear_today_licenses)) },
    )
}

@Composable
private fun TransformingLazyColumnItemScope.ProgressHeader(text: String) {
    ListHeader(
        modifier = Modifier
            .fillMaxWidth()
            .minimumVerticalContentPadding(ListHeaderDefaults.minimumTopListContentPadding),
    ) {
        Text(text = text, style = WearAppTheme.typography.titleSmall, textAlign = TextAlign.Center)
    }
}

/**
 * A message in the middle of the screen, under [above] if given. It does not scroll: the longest
 * message still fits under Kongi at the largest font size, which the screenshot tests check.
 */
@Composable
private fun Message(
    text: String,
    modifier: Modifier = Modifier,
    above: @Composable () -> Unit = {},
) {
    ScreenScaffold(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = WearTodayTokens.MessageHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(
                WearTodayTokens.ItemSpacing,
                Alignment.CenterVertically,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            above()
            Text(
                text = text,
                style = WearAppTheme.typography.bodyLarge,
                color = WearAppTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private val previewHabits = listOf(
    WearHabitUi(1, "물 마시기", HabitIcon.WATER, count = 1, target = 1, isFilled = true),
    WearHabitUi(2, "책 30쪽 읽기", HabitIcon.BOOK, count = 1, target = 3, isFilled = false),
    WearHabitUi(3, "스트레칭", HabitIcon.STRETCH, count = 0, target = 1, isFilled = false),
)

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearTodayScreenReadyPreview() {
    WearAppTheme {
        WearTodayScreen(
            state = WearTodayState(
                content = WearTodayContent.READY,
                listDate = LocalDate.of(2026, 12, 13),
                stage = KongiStage.Baby,
                mood = KongiMood.Cheerful,
                habits = previewHabits,
                progress = UiText.DynamicString("3개 중 1개 지켰어요"),
            ),
            onAction = {},
        )
    }
}

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearTodayScreenOutdatedPreview() {
    WearAppTheme {
        WearTodayScreen(
            state = WearTodayState(content = WearTodayContent.OUTDATED, stage = KongiStage.Baby),
            onAction = {},
        )
    }
}

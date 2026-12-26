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

package com.debugyu.kongi.feature.wearpet.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.tooling.preview.devices.WearDevices
import com.debugyu.kongi.core.designsystemwear.component.WearProgressBar
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.SmallCabinScene
import com.debugyu.kongi.ui.house.bedSpot
import com.debugyu.kongi.ui.house.rememberPowerSaving
import com.debugyu.kongi.ui.house.seatSpot
import com.debugyu.kongi.ui.pet.KongiAtHome
import com.debugyu.kongi.ui.pet.kongiStageName
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import com.debugyu.kongi.ui.pet.R as PetR
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

private object WearPetTokens {
    /** Art pixels of the room from top to bottom: all the walls of it that are not under the time. */
    const val ROOM_ROWS = 100

    /** Fewer while a message has to fit under the room. */
    const val WAITING_ROOM_ROWS = 78

    /** What the time takes of the top of the screen, for each pixel of its font size. */
    const val TIME_HEIGHT = 4 / 3f

    /** Above today's progress and above the mood. */
    val SectionSpacing = 14.dp

    /** Two UI pixels between the progress and its bar. */
    val BarSpacing = 4.dp

    /** Keeps lines of text clear of the round edge. */
    val TextHorizontalPadding = 24.dp

    val ProgressBarWidth = 96.dp
}

/** Kongi's screen on the watch, wired to its ViewModel. */
@Composable
internal fun WearPetRoot(viewModel: WearPetViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WearPetScreen(state = state)
}

/**
 * Kongi at home in the room the user arranged on the phone, with its name and how far it is from
 * growing. Below the first screen come how far today has come, as a line and a bar, and a line on
 * how Kongi feels. While the list is another day's, a message says so instead. Until the watch
 * knows a Kongi, there is only a short message on what is missing.
 *
 * [timeAboveRoom] is the time while all of the room is in view. The usual one has a rounded patch
 * behind it that would bite into the walls.
 */
@Composable
internal fun WearPetScreen(
    state: WearPetState,
    modifier: Modifier = Modifier,
    timeAboveRoom: @Composable () -> Unit = { TimeText(backgroundColor = Color.Transparent) },
) {
    val title = state.name ?: stringResource(PetR.string.pet_kongi_default_name)
    val screenModifier = modifier.semantics { paneTitle = title }
    when (state.content) {
        WearPetContent.LOADING -> ScreenScaffold(modifier = screenModifier) {}

        WearPetContent.READY -> KongiHome(state, title, timeAboveRoom, screenModifier)

        WearPetContent.NOT_RECEIVED -> Message(
            text = stringResource(R.string.wear_pet_not_received),
            modifier = screenModifier,
        )

        WearPetContent.NOT_ADOPTED -> Message(
            text = stringResource(R.string.wear_pet_not_adopted),
            modifier = screenModifier,
        )

        WearPetContent.OUTDATED -> if (state.name == null) {
            Message(text = stringResource(R.string.wear_pet_outdated), modifier = screenModifier)
        } else {
            KongiHome(state, title, timeAboveRoom, screenModifier)
        }
    }
}

/**
 * A list, so that the largest font still reaches every line by scrolling. Items keep their size
 * past the curved edge instead of shrinking with Wear's list transformation, which would blur
 * the room and the pixel font.
 *
 * The room starts right below the time instead of behind it: the walls are light in the morning and
 * dark at night, and no one colour of the time can be read on all of them.
 */
@Composable
private fun KongiHome(
    state: WearPetState,
    name: String,
    timeAboveRoom: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val columnState = rememberTransformingLazyColumnState()
    val isWaiting = state.content == WearPetContent.OUTDATED
    val timeHeight = with(LocalDensity.current) {
        WearAppTheme.typography.arcMedium.fontSize.toDp() * WearPetTokens.TIME_HEIGHT
    }
    val isAtTop by remember(columnState) { derivedStateOf { !columnState.canScrollBackward } }
    ScreenScaffold(
        scrollState = columnState,
        modifier = modifier,
        timeText = if (isAtTop) timeAboveRoom else null,
    ) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = PaddingValues(
                top = timeHeight,
                bottom = contentPadding.calculateBottomPadding(),
            ),
            // The line height of the name and the growth keeps them apart: more would push the
            // growth down to where the round screen is too narrow for it.
            verticalArrangement = Arrangement.Top,
        ) {
            item(key = "room") {
                KongiRoom(
                    state = state,
                    rows = if (isWaiting) {
                        WearPetTokens.WAITING_ROOM_ROWS
                    } else {
                        WearPetTokens.ROOM_ROWS
                    },
                )
            }
            item(key = "name") { Name(name) }
            if (isWaiting) {
                item(key = "message") { Line(stringResource(R.string.wear_pet_outdated)) }
            } else {
                if (state.isGrowthKnown) {
                    item(key = "growth") { Growth(state.stage, state.leavesToNextStage) }
                }
                item(key = "progress") { Progress(state.progress) }
                item(key = "mood") {
                    Line(
                        text = stringResource(state.mood.lineRes),
                        modifier = Modifier.padding(top = WearPetTokens.SectionSpacing),
                    )
                }
            }
        }
    }
}

/** The room across the whole screen, with Kongi where it is on the phone's home screen as well. */
@Composable
private fun KongiRoom(state: WearPetState, rows: Int) {
    val isPowerSaving by rememberPowerSaving()
    val kongi = rememberKongiAtHomeState(
        stage = state.stage,
        mood = state.mood,
        feedings = 0,
        act = null,
        isStill = isPowerSaving,
    )
    val bed = state.cabin.bedSpot.takeIf { kongi.isAsleep }
    val spot = bed ?: state.cabin.seatSpot
    SmallCabinScene(
        cabin = state.cabin,
        conditions = state.conditions,
        spot = spot,
        rows = rows,
    ) {
        KongiAtHome(
            state = kongi,
            artPixelSize = artPixelSize,
            isNight = state.conditions.light == SceneLight.Night,
            isOutdoors = false,
            isInBed = bed != null,
            modifier = Modifier.at(spot),
        )
    }
}

/** False while an older phone app leaves out how many leaves are missing. */
private val WearPetState.isGrowthKnown: Boolean
    get() = leavesToNextStage != null || stage.next == null

/** The leaves Kongi still needs to grow, in few words; screen readers hear into what. */
@Composable
private fun Growth(stage: KongiStage, leavesToNextStage: Int?) {
    val next = stage.next
    val text = if (leavesToNextStage == null) {
        stringResource(R.string.wear_pet_grown)
    } else {
        pluralStringResource(
            R.plurals.wear_pet_leaves_to_grow,
            leavesToNextStage,
            leavesToNextStage,
        )
    }
    val description = when {
        leavesToNextStage == null -> stringResource(R.string.wear_pet_grown_description)

        // A stage only the phone's newer app knows.
        next == null -> text

        else -> pluralStringResource(
            R.plurals.wear_pet_leaves_to_grow_description,
            leavesToNextStage,
            leavesToNextStage,
            kongiStageName(next),
        )
    }
    Line(text = text, modifier = Modifier.semantics { contentDescription = description })
}

@Composable
private fun Name(name: String) {
    Text(
        text = name,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WearPetTokens.TextHorizontalPadding),
        style = WearAppTheme.typography.titleSmall,
        color = WearAppTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
}

/** A line of text less important than the name. */
@Composable
private fun Line(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WearPetTokens.TextHorizontalPadding),
        style = WearAppTheme.typography.bodyMedium,
        color = WearAppTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/** Today's progress as a line and a bar under it, or only a line when today asks for nothing. */
@Composable
private fun Progress(progress: WatchProgressUi?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WearPetTokens.TextHorizontalPadding)
            .padding(top = WearPetTokens.SectionSpacing),
        verticalArrangement = Arrangement.spacedBy(WearPetTokens.BarSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = progress?.text?.asString()
                ?: stringResource(WatchTodayR.string.watch_today_progress_empty),
            style = WearAppTheme.typography.bodySmall,
            color = WearAppTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        val fraction = progress?.fraction
        if (fraction != null) {
            WearProgressBar(
                progress = fraction,
                modifier = Modifier.width(WearPetTokens.ProgressBarWidth),
            )
        }
    }
}

/**
 * A message in the middle of the screen. It does not scroll: the longest message still fits at the
 * largest font size, which the screenshot tests check.
 */
@Composable
private fun Message(text: String, modifier: Modifier = Modifier) {
    ScreenScaffold(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = WearPetTokens.TextHorizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = WearAppTheme.typography.bodyMedium,
                color = WearAppTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@get:StringRes
private val KongiMood.lineRes: Int
    get() = when (this) {
        KongiMood.Sparkling -> R.string.wear_pet_mood_sparkling
        KongiMood.Cheerful -> R.string.wear_pet_mood_cheerful
        KongiMood.Calm -> R.string.wear_pet_mood_calm
        KongiMood.Gloomy -> R.string.wear_pet_mood_gloomy
        KongiMood.Asleep -> R.string.wear_pet_mood_asleep
    }

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearPetScreenReadyPreview() {
    WearAppTheme {
        WearPetScreen(
            state = WearPetState(
                content = WearPetContent.READY,
                name = "콩이",
                stage = KongiStage.Baby,
                mood = KongiMood.Cheerful,
                leavesToNextStage = 12,
                progress = WatchProgressUi(UiText.DynamicString("3개 중 1개 지켰어요"), 1 / 3f),
            ),
        )
    }
}

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearPetScreenOutdatedPreview() {
    WearAppTheme {
        WearPetScreen(
            state = WearPetState(
                content = WearPetContent.OUTDATED,
                name = "콩이",
                stage = KongiStage.Baby,
            ),
        )
    }
}

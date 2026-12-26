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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import androidx.wear.tooling.preview.devices.WearDevices
import com.debugyu.kongi.core.designsystemwear.component.WearProgressBar
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.pet.Kongi
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import com.debugyu.kongi.ui.pet.R as PetR
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

private object WearPetTokens {
    /** Six device pixels per art pixel on a 2x watch: Kongi is 96 dp, half again its list size. */
    val KongiArtPixel = 3.dp

    /** Two UI pixels between lines, as on the today list. */
    val ItemSpacing = 4.dp

    /** Keeps lines of text clear of the round edge. */
    val TextHorizontalPadding = 24.dp

    /** As wide as Kongi above it. */
    val ProgressBarWidth = 96.dp
}

/** Kongi's screen on the watch, wired to its ViewModel. */
@Composable
internal fun WearPetRoot(viewModel: WearPetViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WearPetScreen(state = state)
}

/**
 * Kongi large with its name, how far today has come as a line and a bar, and a line on how Kongi
 * feels. The progress comes first because it fits on the first screen under Kongi, whose face
 * already shows the mood. Until today's list is here, a short message says what is missing,
 * under Kongi when the watch already knows it.
 */
@Composable
internal fun WearPetScreen(state: WearPetState, modifier: Modifier = Modifier) {
    val title = state.name ?: stringResource(PetR.string.pet_kongi_default_name)
    val screenModifier = modifier.semantics { paneTitle = title }
    when (state.content) {
        WearPetContent.LOADING -> ScreenScaffold(modifier = screenModifier) {}

        WearPetContent.READY -> KongiDetails(state, screenModifier)

        WearPetContent.NOT_RECEIVED -> Message(
            text = stringResource(R.string.wear_pet_not_received),
            modifier = screenModifier,
        )

        WearPetContent.NOT_ADOPTED -> Message(
            text = stringResource(R.string.wear_pet_not_adopted),
            modifier = screenModifier,
        )

        WearPetContent.OUTDATED -> Message(
            text = stringResource(R.string.wear_pet_outdated),
            modifier = screenModifier,
        ) {
            val name = state.name
            if (name != null) {
                KongiSprite(state)
                Name(name)
            }
        }
    }
}

/**
 * A list, so that the largest font still reaches every line by scrolling. Items keep their size
 * past the curved edge instead of shrinking with Wear's list transformation, which would blur
 * Kongi and the pixel font.
 */
@Composable
private fun KongiDetails(state: WearPetState, modifier: Modifier = Modifier) {
    val columnState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = columnState, modifier = modifier) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(WearPetTokens.ItemSpacing),
        ) {
            item(key = "kongi") { KongiSprite(state) }
            item(key = "name") {
                Name(state.name ?: stringResource(PetR.string.pet_kongi_default_name))
            }
            item(key = "progress") { Progress(state.progress) }
            item(key = "mood") { MoodLine(state.mood) }
        }
    }
}

@Composable
private fun KongiSprite(state: WearPetState) {
    Kongi(
        stage = state.stage,
        mood = state.mood,
        artPixelSize = WearPetTokens.KongiArtPixel,
        onDark = true,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally),
    )
}

@Composable
private fun Name(name: String) {
    Text(
        text = name,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WearPetTokens.TextHorizontalPadding),
        style = WearAppTheme.typography.titleMedium,
        color = WearAppTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun MoodLine(mood: KongiMood) {
    Text(
        text = stringResource(mood.lineRes),
        modifier = Modifier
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
            .padding(horizontal = WearPetTokens.TextHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(WearPetTokens.ItemSpacing),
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
 * A message in the middle of the screen, under [above] if given. It does not scroll: the longest
 * message still fits under Kongi and its name at the largest font size, which the screenshot
 * tests check.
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
                .padding(horizontal = WearPetTokens.TextHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(
                WearPetTokens.ItemSpacing,
                Alignment.CenterVertically,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            above()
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

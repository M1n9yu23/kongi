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

package com.debugyu.kongi.feature.kongiroom.impl.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelProgressBar
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.kongiroom.impl.R
import com.debugyu.kongi.feature.kongiroom.impl.model.KongiGrowthUi
import com.debugyu.kongi.ui.pet.Kongi
import com.debugyu.kongi.ui.pet.kongiStageName

/**
 * Kongi at the size of the room, with its stage's name and how it feels under it, then the bamboo
 * leaves it has eaten and how many more it needs for the next stage, with a bar between the two.
 *
 * Screen readers hear the stage and the mood as one item and the leaves as another: the picture
 * says nothing the text does not, and the bar says what the line under it says in words.
 */
@Composable
internal fun KongiPortrait(
    stage: KongiStage,
    mood: KongiMood,
    growth: KongiGrowthUi,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
    ) {
        Column(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
        ) {
            Kongi(
                stage = stage,
                mood = mood,
                artPixelSize = KongiPortraitTokens.KongiArtPixelSize,
                onDark = scheme.background.luminance() < KongiPortraitTokens.HALF_LUMINANCE,
                contentDescription = null,
            )
            Text(
                text = kongiStageName(stage),
                color = scheme.onSurface,
                style = AppTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(mood.lineRes),
                color = scheme.onSurfaceVariant,
                style = AppTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
        GrowthLines(growth)
    }
}

@Composable
private fun GrowthLines(growth: KongiGrowthUi) {
    val scheme = AppTheme.colorScheme
    val next = growth.nextStage
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = if (growth.bambooLeaves == 0) {
                stringResource(R.string.kongi_room_bamboo_leaves_none)
            } else {
                pluralStringResource(
                    R.plurals.kongi_room_bamboo_leaves,
                    growth.bambooLeaves,
                    growth.bambooLeaves,
                )
            },
            color = scheme.onSurface,
            style = AppTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (next != null) {
            PixelProgressBar(
                progress = next.progress,
                modifier = Modifier
                    .width(KongiPortraitTokens.ProgressBarWidth)
                    .clearAndSetSemantics {},
            )
        }
        Text(
            text = if (next == null) {
                stringResource(R.string.kongi_room_fully_grown)
            } else {
                pluralStringResource(
                    R.plurals.kongi_room_next_stage,
                    next.bambooLeavesLeft,
                    next.bambooLeavesLeft,
                    kongiStageName(next.stage),
                )
            },
            color = scheme.onSurfaceVariant,
            style = AppTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}

@get:StringRes
private val KongiMood.lineRes: Int
    get() = when (this) {
        KongiMood.Sparkling -> R.string.kongi_room_mood_sparkling
        KongiMood.Cheerful -> R.string.kongi_room_mood_cheerful
        KongiMood.Calm -> R.string.kongi_room_mood_calm
        KongiMood.Gloomy -> R.string.kongi_room_mood_gloomy
        KongiMood.Asleep -> R.string.kongi_room_mood_asleep
    }

private object KongiPortraitTokens {
    /** One and a half times the today screen's Kongi: the room is where Kongi is looked at. */
    val KongiArtPixelSize = 6.dp

    /** The width of the today screen's progress bar, so the two read as the same kind of bar. */
    val ProgressBarWidth = 160.dp

    /** The luminance under which a background counts as dark. */
    const val HALF_LUMINANCE = 0.5f
}

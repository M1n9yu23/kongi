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

package com.debugyu.kongi.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.pet.Kongi
import com.debugyu.kongi.ui.pet.kongiDescription

/**
 * Kongi large, with buttons to step through its stages and moods and to feed it, and then every
 * stage and mood small, one row per stage, all breathing at once.
 */
@Composable
internal fun KongiSection(modifier: Modifier = Modifier) {
    var stage by rememberSaveable { mutableStateOf(KongiStage.Little) }
    var mood by rememberSaveable { mutableStateOf(KongiMood.Cheerful) }
    var feedings by rememberSaveable { mutableIntStateOf(0) }
    val gap = AppTheme.spacing.itemGap
    val onDark = AppTheme.colorScheme.background.luminance() < KongiTokens.HALF_LUMINANCE
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        Text(
            text = stringResource(R.string.catalog_kongi_title),
            style = AppTheme.typography.titleMedium,
        )
        Kongi(
            stage = stage,
            mood = mood,
            artPixelSize = KongiTokens.LargeArtPixel,
            onDark = onDark,
            feedings = feedings,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Text(
            text = kongiDescription(stage, mood),
            style = AppTheme.typography.bodyMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            SecondaryActionButton(
                text = stringResource(R.string.catalog_kongi_next_stage),
                onClick = { stage = stage.next() },
            )
            SecondaryActionButton(
                text = stringResource(R.string.catalog_kongi_next_mood),
                onClick = { mood = mood.next() },
            )
            PrimaryActionButton(
                text = stringResource(R.string.catalog_kongi_feed),
                onClick = { feedings++ },
            )
        }
        KongiStage.entries.forEach { rowStage ->
            FlowRow(horizontalArrangement = Arrangement.spacedBy(gap)) {
                KongiMood.entries.forEach { rowMood ->
                    Kongi(
                        stage = rowStage,
                        mood = rowMood,
                        artPixelSize = KongiTokens.SmallArtPixel,
                        onDark = onDark,
                    )
                }
            }
        }
    }
}

private fun KongiStage.next(): KongiStage =
    KongiStage.entries[(ordinal + 1) % KongiStage.entries.size]

private fun KongiMood.next(): KongiMood = KongiMood.entries[(ordinal + 1) % KongiMood.entries.size]

private object KongiTokens {
    /** The size planned for the today screen. */
    val LargeArtPixel = 4.dp
    val SmallArtPixel = 1.5.dp

    /** The luminance under which a background counts as dark. */
    const val HALF_LUMINANCE = 0.5f
}

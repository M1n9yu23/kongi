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

package com.debugyu.kongi.feature.today.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelProgressBar
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.R
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import com.debugyu.kongi.ui.pet.Kongi
import com.debugyu.kongi.ui.pet.R as PetR

/**
 * Kongi at the top of the today screen, its name under it, then how far today has come as a line
 * and a bar, when a habit is due. Kongi catches a bamboo leaf each time [feedings] goes up.
 * Kongi and its name together are one pressable area that calls [onClick] to open Kongi's room.
 */
@Composable
internal fun TodayKongi(
    name: String?,
    stage: KongiStage,
    mood: KongiMood,
    feedings: Int,
    progress: TodayProgressUi?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        PressableSurface(
            onClick = onClick,
            clickLabel = stringResource(R.string.today_open_kongi_room),
            modifier = Modifier.testTag(TodayKongiTags.BTN_KONGI),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
            ) {
                Kongi(
                    stage = stage,
                    mood = mood,
                    artPixelSize = TodayKongiTokens.KongiArtPixelSize,
                    feedings = feedings,
                )
                Text(
                    text = name ?: stringResource(PetR.string.pet_kongi_default_name),
                    color = scheme.onSurface,
                    style = AppTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (progress != null) {
            Text(
                text = progress.text.asString(),
                color = scheme.onSurfaceVariant,
                style = AppTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            PixelProgressBar(
                progress = progress.fraction,
                modifier = Modifier.width(TodayKongiTokens.ProgressBarWidth),
            )
        }
    }
}

/** Tags tests find Kongi by. */
internal object TodayKongiTags {
    const val BTN_KONGI = "btn_today_kongi"
}

private object TodayKongiTokens {
    /** The size onboarding shows Kongi at, so Kongi does not jump when onboarding ends. */
    val KongiArtPixelSize = 4.dp

    /** About as wide as the grass Kongi sits on. */
    val ProgressBarWidth = 160.dp
}

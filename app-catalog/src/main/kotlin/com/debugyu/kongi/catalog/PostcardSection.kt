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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.ui.postcard.PostcardPicture

/**
 * The picture of a postcard, large, with buttons to step through every place, season and stage of
 * Kongi. The far places look the same in every season.
 */
@Composable
internal fun PostcardSection(modifier: Modifier = Modifier) {
    var place by rememberSaveable { mutableStateOf(PostcardPlace.BambooGrove) }
    var season by rememberSaveable { mutableStateOf(Season.Spring) }
    var stage by rememberSaveable { mutableStateOf(KongiStage.Little) }
    val gap = AppTheme.spacing.itemGap
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        Text(
            text = stringResource(R.string.catalog_postcard_title),
            style = AppTheme.typography.titleMedium,
        )
        PostcardPicture(
            place = place,
            season = season,
            stage = stage,
            artPixelSize = PostcardTokens.ArtPixel,
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            NextButton(R.string.catalog_postcard_next_place) {
                place = PostcardPlace.entries.after(place)
            }
            NextButton(R.string.catalog_postcard_next_season) {
                season = Season.entries.after(season)
            }
            NextButton(R.string.catalog_kongi_next_stage) {
                stage = KongiStage.entries.after(stage)
            }
        }
    }
}

private object PostcardTokens {
    val ArtPixel = 4.dp
}

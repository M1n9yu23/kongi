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

package com.debugyu.kongi.ui.postcard

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season

/**
 * The picture on the front of a postcard: Kongi at [stage], sitting in [place] as it looks in
 * [season]. A place that is only visited in one season looks the same whatever [season] is.
 *
 * It is 84 by 112 art pixels, has no text in it and stands still. Its colours do not follow the
 * theme: a photograph taken by day stays bright at night. Art pixels are [artPixelSize] rounded down
 * to whole device pixels, and smaller where the picture would not fit, as in [PixelSprite].
 *
 * Decorative, and skipped by accessibility services, when [contentDescription] is null.
 */
@Composable
fun PostcardPicture(
    place: PostcardPlace,
    season: Season,
    stage: KongiStage,
    artPixelSize: Dp,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    PixelSprite(
        sheet = remember(place, season, stage) {
            SpriteSheet.of(
                frames = listOf(sceneOf(place, season).draw(stage)),
                palette = PostcardColors.palette,
            )
        },
        artPixelSize = artPixelSize,
        contentDescription = contentDescription,
        modifier = modifier,
    )
}

/** Returns what [place] looks like in [season]. */
internal fun sceneOf(place: PostcardPlace, season: Season): PostcardScene = when (place) {
    PostcardPlace.BambooGrove -> when (season) {
        Season.Spring -> BambooGroveScenes.Spring
        Season.Summer -> BambooGroveScenes.Summer
        Season.Autumn -> BambooGroveScenes.Autumn
        Season.Winter -> BambooGroveScenes.Winter
    }

    PostcardPlace.RiceFields -> when (season) {
        Season.Spring -> RiceFieldScenes.Spring
        Season.Summer -> RiceFieldScenes.Summer
        Season.Autumn -> RiceFieldScenes.Autumn
        Season.Winter -> RiceFieldScenes.Winter
    }

    PostcardPlace.CountryStation -> when (season) {
        Season.Spring -> CountryStationScenes.Spring
        Season.Summer -> CountryStationScenes.Summer
        Season.Autumn -> CountryStationScenes.Autumn
        Season.Winter -> CountryStationScenes.Winter
    }

    PostcardPlace.Lakeside -> when (season) {
        Season.Spring -> LakesideScenes.Spring
        Season.Summer -> LakesideScenes.Summer
        Season.Autumn -> LakesideScenes.Autumn
        Season.Winter -> LakesideScenes.Winter
    }

    PostcardPlace.CherryRiver -> FarPlaceScenes.CherryRiver

    PostcardPlace.SummerSea -> FarPlaceScenes.SummerSea

    PostcardPlace.MapleMountain -> FarPlaceScenes.MapleMountain

    PostcardPlace.SnowyVillage -> FarPlaceScenes.SnowyVillage
}

@Preview
@Composable
private fun PostcardPicturePreview() {
    Row {
        PostcardPicture(
            place = PostcardPlace.SummerSea,
            season = Season.Summer,
            stage = KongiStage.Little,
            artPixelSize = 2.dp,
            contentDescription = null,
        )
        PostcardPicture(
            place = PostcardPlace.Lakeside,
            season = Season.Winter,
            stage = KongiStage.Grown,
            artPixelSize = 2.dp,
            contentDescription = null,
        )
    }
}

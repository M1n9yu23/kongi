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

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season

/** The name of this place, written so that it can stand in the middle of a sentence. */
@get:StringRes
val PostcardPlace.nameRes: Int
    get() = when (this) {
        PostcardPlace.BambooGrove -> R.string.postcard_bamboo_grove
        PostcardPlace.RiceFields -> R.string.postcard_rice_fields
        PostcardPlace.CountryStation -> R.string.postcard_country_station
        PostcardPlace.Lakeside -> R.string.postcard_lakeside
        PostcardPlace.CherryRiver -> R.string.postcard_cherry_river
        PostcardPlace.SummerSea -> R.string.postcard_summer_sea
        PostcardPlace.MapleMountain -> R.string.postcard_maple_mountain
        PostcardPlace.SnowyVillage -> R.string.postcard_snowy_village
    }

/**
 * What Kongi writes about its day out: what the picture on the front shows of this place in [season].
 * A place that is only visited in one season has one sentence.
 */
@StringRes
fun PostcardPlace.sceneRes(season: Season): Int = when (this) {
    PostcardPlace.BambooGrove -> when (season) {
        Season.Spring -> R.string.postcard_scene_bamboo_grove_spring
        Season.Summer -> R.string.postcard_scene_bamboo_grove_summer
        Season.Autumn -> R.string.postcard_scene_bamboo_grove_autumn
        Season.Winter -> R.string.postcard_scene_bamboo_grove_winter
    }

    PostcardPlace.RiceFields -> when (season) {
        Season.Spring -> R.string.postcard_scene_rice_fields_spring
        Season.Summer -> R.string.postcard_scene_rice_fields_summer
        Season.Autumn -> R.string.postcard_scene_rice_fields_autumn
        Season.Winter -> R.string.postcard_scene_rice_fields_winter
    }

    PostcardPlace.CountryStation -> when (season) {
        Season.Spring -> R.string.postcard_scene_country_station_spring
        Season.Summer -> R.string.postcard_scene_country_station_summer
        Season.Autumn -> R.string.postcard_scene_country_station_autumn
        Season.Winter -> R.string.postcard_scene_country_station_winter
    }

    PostcardPlace.Lakeside -> when (season) {
        Season.Spring -> R.string.postcard_scene_lakeside_spring
        Season.Summer -> R.string.postcard_scene_lakeside_summer
        Season.Autumn -> R.string.postcard_scene_lakeside_autumn
        Season.Winter -> R.string.postcard_scene_lakeside_winter
    }

    PostcardPlace.CherryRiver -> R.string.postcard_scene_cherry_river

    PostcardPlace.SummerSea -> R.string.postcard_scene_summer_sea

    PostcardPlace.MapleMountain -> R.string.postcard_scene_maple_mountain

    PostcardPlace.SnowyVillage -> R.string.postcard_scene_snowy_village
}

/** What a screen reader says for the picture from [place] in [season]: the place and what it shows. */
@Composable
fun postcardDescription(place: PostcardPlace, season: Season): String = stringResource(
    R.string.postcard_picture,
    stringResource(place.nameRes),
    stringResource(place.sceneRes(season)),
)

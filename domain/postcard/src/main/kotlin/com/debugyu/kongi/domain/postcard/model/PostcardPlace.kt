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

package com.debugyu.kongi.domain.postcard.model

import com.debugyu.kongi.domain.house.model.YardBackdrop

/**
 * Somewhere Kongi sends a postcard from. The constant's name is stored on the device, so a released
 * constant is never renamed.
 *
 * @property season the only season Kongi goes there in, or null for a place it visits all year,
 *   which looks different in each season.
 * @property backdrop the yard backdrop a postcard from there opens, or null when it brings none.
 */
enum class PostcardPlace(
    val distance: TravelDistance,
    val season: Season? = null,
    val backdrop: YardBackdrop? = null,
) {
    /** The bamboo grove around the house. */
    BambooGrove(TravelDistance.Near),

    /** The rice fields down the lane. */
    RiceFields(TravelDistance.Near),

    /** A small railway station in the country. */
    CountryStation(TravelDistance.Halfway),

    /** A tent on the shore of a lake. */
    Lakeside(TravelDistance.Halfway),

    /** A river bank under cherry trees. */
    CherryRiver(TravelDistance.Far, Season.Spring, YardBackdrop.CherryRiver),

    /** A beach with a lighthouse in sight. */
    SummerSea(TravelDistance.Far, Season.Summer, YardBackdrop.SummerSea),

    /** A mountain in autumn colours. */
    MapleMountain(TravelDistance.Far, Season.Autumn, YardBackdrop.MapleMountain),

    /** A mountain village under snow. */
    SnowyVillage(TravelDistance.Far, Season.Winter, YardBackdrop.SnowyVillage),
}

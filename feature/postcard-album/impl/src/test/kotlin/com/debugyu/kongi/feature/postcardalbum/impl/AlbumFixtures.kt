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

package com.debugyu.kongi.feature.postcardalbum.impl

import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.feature.postcardalbum.impl.model.byMonth
import java.time.LocalDate

/** An album over the turn of a year. */
internal object AlbumFixtures {

    /** Eight weeks, the latest first and not read yet. */
    val POSTCARDS = listOf(
        postcard(LocalDate.of(2026, 1, 12), PostcardPlace.SnowyVillage, isRead = false),
        postcard(LocalDate.of(2026, 1, 5), PostcardPlace.BambooGrove),
        postcard(LocalDate.of(2025, 12, 29), PostcardPlace.Lakeside),
        postcard(LocalDate.of(2025, 12, 22), PostcardPlace.SnowyVillage),
        postcard(LocalDate.of(2025, 12, 15), PostcardPlace.CountryStation, KongiStage.Baby),
        postcard(LocalDate.of(2025, 12, 1), PostcardPlace.BambooGrove, KongiStage.Baby),
        postcard(LocalDate.of(2025, 11, 24), PostcardPlace.MapleMountain, KongiStage.Newborn),
        postcard(LocalDate.of(2025, 11, 17), PostcardPlace.Lakeside, KongiStage.Newborn),
    )

    val STATE = PostcardAlbumState(
        today = LocalDate.of(2026, 1, 19),
        content = PostcardAlbumContent.READY,
        months = POSTCARDS.byMonth(),
    )

    private fun postcard(
        firstDay: LocalDate,
        place: PostcardPlace,
        stage: KongiStage = KongiStage.Little,
        isRead: Boolean = true,
    ) = Postcard(
        firstDay = firstDay,
        place = place,
        stage = stage,
        keptHabits = emptyList(),
        isRead = isRead,
    )
}

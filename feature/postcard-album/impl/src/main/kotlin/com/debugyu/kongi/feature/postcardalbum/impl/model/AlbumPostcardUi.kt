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

package com.debugyu.kongi.feature.postcardalbum.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import java.time.LocalDate
import java.time.YearMonth

/** The front of the postcard about the week from [firstDay] on. */
@Immutable
internal data class AlbumPostcardUi(
    val firstDay: LocalDate,
    val place: PostcardPlace,
    val season: Season,
    val stage: KongiStage,
    val isUnread: Boolean,
)

/** Puts the postcards, the latest first, under the month their week started in. */
internal fun List<Postcard>.byMonth(): List<AlbumMonthUi> = groupBy { YearMonth.from(it.firstDay) }
    .map { (month, postcards) -> AlbumMonthUi(month, postcards.map { it.toAlbumUi() }) }

private fun Postcard.toAlbumUi(): AlbumPostcardUi = AlbumPostcardUi(
    firstDay = firstDay,
    place = place,
    season = season,
    stage = stage,
    isUnread = !isRead,
)

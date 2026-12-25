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

package com.debugyu.kongi.feature.postcard.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import java.time.LocalDate

/**
 * What the postcard screen shows.
 *
 * [postcards] are the ones that had not been read when the screen opened or, when it was opened from
 * the album, all there were; the latest week first. Reading them does not take them away.
 * [openedAt] is the first day of the one picked in the album, and null for new ones. [turnedOver] is
 * the first day of the one that shows its back, or null while all of them show their picture.
 * [kongiName] is null when no name is stored, and the screen then uses the default name. [today]
 * decides whether a date needs its year. [outgoing] is a picture waiting for the sheet to send it.
 */
@Immutable
internal data class PostcardState(
    val today: LocalDate,
    val content: PostcardContent = PostcardContent.LOADING,
    val kongiName: String? = null,
    val postcards: List<PostcardUi> = emptyList(),
    val openedAt: LocalDate? = null,
    val turnedOver: LocalDate? = null,
    val outgoing: OutgoingPicture? = null,
    val userMessage: UiText? = null,
) {
    /** Whether these are postcards that just arrived, and not ones from the album. */
    val isArrival: Boolean get() = openedAt == null
}

/** The front of a postcard from [place], ready to be sent, at [uri]. */
@Immutable
internal data class OutgoingPicture(val uri: String, val place: PostcardPlace)

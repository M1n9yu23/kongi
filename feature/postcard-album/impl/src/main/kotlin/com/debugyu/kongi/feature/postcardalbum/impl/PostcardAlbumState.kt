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

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.feature.postcardalbum.impl.model.AlbumMonthUi
import java.time.LocalDate

/**
 * What the album shows: the [months] with a postcard, the latest first. A month of another year than
 * [today]'s has its year with it.
 */
@Immutable
internal data class PostcardAlbumState(
    val today: LocalDate,
    val content: PostcardAlbumContent = PostcardAlbumContent.LOADING,
    val months: List<AlbumMonthUi> = emptyList(),
) {
    /** How many postcards there are. */
    val count: Int = months.sumOf { it.postcards.size }
}

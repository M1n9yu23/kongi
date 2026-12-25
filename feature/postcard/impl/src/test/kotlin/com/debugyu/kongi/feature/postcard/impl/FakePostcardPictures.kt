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

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import kotlinx.coroutines.CompletableDeferred
import java.time.LocalDate

/** [PostcardPictures] that keeps which postcards it was asked for, or fails with [failure]. */
internal class FakePostcardPictures : PostcardPictures {

    val saved = mutableListOf<LocalDate>()
    val written = mutableListOf<Pair<LocalDate, String>>()
    var failure: DataError.Local? = null

    /** Holds every request up until it is completed. */
    var gate: CompletableDeferred<Unit>? = null

    override val canSaveToGallery: Boolean = true

    override suspend fun saveWallpaper(postcard: PostcardUi): EmptyOutcome<DataError.Local> =
        answer { saved += postcard.firstDay }

    override suspend fun writeWallpaper(
        postcard: PostcardUi,
        uri: String,
    ): EmptyOutcome<DataError.Local> = answer { written += postcard.firstDay to uri }

    override suspend fun prepareToSend(postcard: PostcardUi): Outcome<String, DataError.Local> =
        answer { SENT_URI }

    private suspend fun <T> answer(result: () -> T): Outcome<T, DataError.Local> {
        gate?.await()
        return failure?.let { Outcome.Failure(it) } ?: Outcome.Success(result())
    }

    companion object {
        const val SENT_URI = "content://sent/1"
    }
}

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

/**
 * The picture on a postcard, outside the app. Only ever its front: the back has the names of the
 * user's habits on it.
 */
internal interface PostcardPictures {

    /** Whether a wallpaper goes to the gallery by itself; if not, the user picks a file for it. */
    val canSaveToGallery: Boolean

    /** Keeps the picture of [postcard] in the gallery, as large as this device's screen. */
    suspend fun saveWallpaper(postcard: PostcardUi): EmptyOutcome<DataError.Local>

    /** Writes the same picture to the file the user picked, at [uri]. */
    suspend fun writeWallpaper(postcard: PostcardUi, uri: String): EmptyOutcome<DataError.Local>

    /** Returns the uri of the front of [postcard], ready to be sent. */
    suspend fun prepareToSend(postcard: PostcardUi): Outcome<String, DataError.Local>
}

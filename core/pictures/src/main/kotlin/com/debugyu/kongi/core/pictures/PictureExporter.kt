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

package com.debugyu.kongi.core.pictures

import android.graphics.Bitmap
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome

/**
 * Takes pictures the app drew out of it, as PNG files. Everything runs off the caller's thread.
 *
 * A name tells what is in the picture and nothing about the user: other apps see it. The same name
 * always means the same picture.
 */
interface PictureExporter {

    /**
     * Whether [saveToGallery] works on this device. Android 9 and lower would ask for access to all
     * of the user's files, so there the user picks a place for the file, which then goes to [writeTo].
     */
    val canSaveToGallery: Boolean

    /**
     * Keeps [picture] in the app's album of the gallery. One with the same [name] that is still there
     * is not saved again. Nothing half written is left behind on a failure.
     */
    suspend fun saveToGallery(picture: Bitmap, name: String): EmptyOutcome<DataError.Local>

    /** Writes [picture] to the document at [uri], which the user just created for it. */
    suspend fun writeTo(uri: String, picture: Bitmap): EmptyOutcome<DataError.Local>

    /**
     * Returns the uri of [picture] for [sharePicture]. The file lies in the cache, where the system
     * clears it away when it needs the room.
     */
    suspend fun prepareToShare(picture: Bitmap, name: String): Outcome<String, DataError.Local>
}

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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Point
import android.hardware.display.DisplayManager
import android.view.Display
import androidx.core.content.getSystemService
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.DefaultDispatcher
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.pictures.PictureExporter
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import com.debugyu.kongi.ui.postcard.postcardFrontBitmap
import com.debugyu.kongi.ui.postcard.postcardWallpaper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** [PostcardPictures] drawn anew each time, and handed to [PictureExporter]. */
internal class DrawnPostcardPictures @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val exporter: PictureExporter,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : PostcardPictures {

    override val canSaveToGallery: Boolean get() = exporter.canSaveToGallery

    override suspend fun saveWallpaper(postcard: PostcardUi): EmptyOutcome<DataError.Local> {
        val picture = wallpaper(postcard)
        val name = "${postcard.pictureName}-${picture.width}x${picture.height}"
        return exporter.saveToGallery(picture, name)
    }

    override suspend fun writeWallpaper(
        postcard: PostcardUi,
        uri: String,
    ): EmptyOutcome<DataError.Local> = exporter.writeTo(uri, wallpaper(postcard))

    override suspend fun prepareToSend(postcard: PostcardUi): Outcome<String, DataError.Local> {
        val front = withContext(defaultDispatcher) {
            postcardFrontBitmap(postcard.place, postcard.season, postcard.stage)
        }
        return exporter.prepareToShare(front, postcard.pictureName)
    }

    private suspend fun wallpaper(postcard: PostcardUi): Bitmap = withContext(defaultDispatcher) {
        val screen = screenSize()
        postcardWallpaper(
            place = postcard.place,
            season = postcard.season,
            stage = postcard.stage,
            width = minOf(screen.x, screen.y),
            height = maxOf(screen.x, screen.y),
        )
    }

    /**
     * The whole screen, bars and all, in the resolution it is set to. The size of the window would be
     * half of it in split screen, and the display's mode does not know a resolution set lower.
     */
    @Suppress("DEPRECATION")
    private fun screenSize(): Point = Point().also { size ->
        checkNotNull(context.getSystemService<DisplayManager>())
            .getDisplay(Display.DEFAULT_DISPLAY)
            .getRealSize(size)
    }

    /** What is in the picture, and nothing about the week it was sent. */
    private val PostcardUi.pictureName: String get() = "kongi-$place-$season-$stage"
}

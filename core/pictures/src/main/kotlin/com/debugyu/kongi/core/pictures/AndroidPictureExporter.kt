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

import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.system.ErrnoException
import android.system.OsConstants
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.IoDispatcher
import com.debugyu.kongi.core.domain.Outcome
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.io.OutputStream
import javax.inject.Inject

/** [PictureExporter] over MediaStore and [PictureFileProvider]. */
internal class AndroidPictureExporter @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PictureExporter {

    private val resolver: ContentResolver get() = context.contentResolver

    override val canSaveToGallery: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    override suspend fun saveToGallery(
        picture: Bitmap,
        name: String,
    ): EmptyOutcome<DataError.Local> = export {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            throw IOException("The gallery needs a permission on this version")
        }
        val fileName = name + EXTENSION
        if (isInGallery(fileName)) {
            Timber.d("같은 그림이 이미 갤러리에 있어서 다시 저장하지 않았어요")
        } else {
            addToGallery(picture, fileName)
        }
    }

    override suspend fun writeTo(uri: String, picture: Bitmap): EmptyOutcome<DataError.Local> =
        export { resolver.open(uri.toUri()).use { picture.writeTo(it) } }

    override suspend fun prepareToShare(
        picture: Bitmap,
        name: String,
    ): Outcome<String, DataError.Local> = export {
        val folder = File(context.cacheDir, PictureFileProvider.FOLDER).apply { mkdirs() }
        val file = File(folder, name + EXTENSION)
        file.outputStream().use { picture.writeTo(it) }
        PictureFileProvider.uriFor(context, file).toString()
    }

    /** Only pictures this installation saved itself are found, which needs no permission. */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun isInGallery(fileName: String): Boolean = resolver.query(
        Gallery,
        arrayOf(MediaStore.Images.Media._ID),
        "${MediaStore.Images.Media.DISPLAY_NAME} = ? AND " +
            "${MediaStore.Images.Media.RELATIVE_PATH} = ?",
        arrayOf(fileName, "$ALBUM/"),
        null,
    )?.use { it.count > 0 } ?: false

    /** Pending until it is written, so that no other app sees half a picture. */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun addToGallery(picture: Bitmap, fileName: String) {
        val uri = resolver.insert(
            Gallery,
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, PNG)
                put(MediaStore.Images.Media.RELATIVE_PATH, ALBUM)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            },
        ) ?: throw IOException("The gallery took no new picture")
        var isDone = false
        try {
            resolver.open(uri).use { picture.writeTo(it) }
            val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            isDone = true
        } finally {
            if (!isDone) resolver.delete(uri, null, null)
        }
    }

    private fun ContentResolver.open(uri: Uri): OutputStream =
        openOutputStream(uri, "wt") ?: throw IOException("The picture could not be opened")

    private fun Bitmap.writeTo(stream: OutputStream) {
        // PNG loses nothing, and ignores the quality.
        if (!compress(Bitmap.CompressFormat.PNG, 100, stream)) {
            throw IOException("The picture could not be written")
        }
    }

    // MediaStore and the providers behind a document throw whatever they like.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun <T> export(block: () -> T): Outcome<T, DataError.Local> =
        withContext(ioDispatcher) {
            try {
                Outcome.Success(block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isDiskFull(e)) {
                    Timber.e(e, "저장 공간이 부족해서 그림을 내보내지 못했어요")
                    Outcome.Failure(DataError.Local.DISK_FULL)
                } else {
                    Timber.e(e, "그림을 내보내지 못했어요")
                    Outcome.Failure(DataError.Local.UNKNOWN)
                }
            }
        }

    /** Compressing swallows the reason a write failed, so the room that is left decides too. */
    // Only picks the message, and asks for no room: what the system could clear away does not matter.
    @SuppressLint("UsableSpace")
    private fun isDiskFull(e: Exception): Boolean = generateSequence<Throwable>(e) { it.cause }
        .any { it is ErrnoException && it.errno == OsConstants.ENOSPC } ||
        context.cacheDir.usableSpace < LEAST_ROOM

    private companion object {
        const val PNG = "image/png"
        const val EXTENSION = ".png"

        /** A folder in the user's pictures, which gallery apps show as an album of that name. */
        val ALBUM = "${Environment.DIRECTORY_PICTURES}/Kongi"

        val Gallery: Uri
            @RequiresApi(Build.VERSION_CODES.Q)
            get() = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

        /** More than any picture of the app takes. */
        const val LEAST_ROOM = 1L * 1024 * 1024
    }
}

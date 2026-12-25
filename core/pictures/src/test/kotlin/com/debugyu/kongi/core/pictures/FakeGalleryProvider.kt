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

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import java.io.File
import java.io.FileNotFoundException

/** The part of MediaStore a gallery picture needs: rows, and a file for each. */
internal class FakeGalleryProvider : ContentProvider() {

    val rows = sortedMapOf<Long, ContentValues>()

    /** Makes every picture impossible to open, after its row was made. */
    var refusesFiles = false

    fun file(id: Long): File = File(checkNotNull(context).filesDir, "gallery-$id")

    override fun onCreate(): Boolean = true

    override fun insert(uri: Uri, values: ContentValues?): Uri {
        val id = (rows.keys.maxOrNull() ?: 0L) + 1
        rows[id] = ContentValues(values)
        return ContentUris.withAppendedId(uri, id)
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int {
        rows.getValue(ContentUris.parseId(uri)).putAll(values)
        return 1
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        if (rows.remove(ContentUris.parseId(uri)) != null) 1 else 0

    /** MediaStore ends the path of a folder with a slash, whatever it was given. */
    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val (name, path) = checkNotNull(selectionArgs)
        return MatrixCursor(arrayOf(MediaStore.Images.Media._ID)).apply {
            rows.filterValues {
                it.getAsString(MediaStore.Images.Media.DISPLAY_NAME) == name &&
                    it.getAsString(MediaStore.Images.Media.RELATIVE_PATH) + "/" == path
            }.keys.forEach { addRow(arrayOf(it)) }
        }
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (refusesFiles) throw FileNotFoundException()
        return ParcelFileDescriptor.open(
            file(ContentUris.parseId(uri)),
            ParcelFileDescriptor.parseMode(mode),
        )
    }

    override fun getType(uri: Uri): String = "image/png"
}

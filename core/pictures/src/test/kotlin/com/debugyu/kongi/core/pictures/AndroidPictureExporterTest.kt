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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.provider.MediaStore
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.getOrNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [AndroidPictureExporterTest.SDK])
internal class AndroidPictureExporterTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val gallery =
        Robolectric.buildContentProvider(FakeGalleryProvider::class.java)
            .create(MediaStore.AUTHORITY)
            .get()

    private val TestScope.exporter
        get() = AndroidPictureExporter(context, UnconfinedTestDispatcher(testScheduler))

    private val picture = Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).apply {
        eraseColor(Color.GREEN)
        setPixel(3, 5, Color.RED)
    }

    @Test
    fun saveToGallery_newPicture_isInTheAlbumAndNoLongerPending() = runTest {
        val outcome = exporter.saveToGallery(picture, "kongi-Lakeside")

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        val (id, row) = gallery.rows.entries.single()
        assertThat(row.getAsString(MediaStore.Images.Media.DISPLAY_NAME))
            .isEqualTo("kongi-Lakeside.png")
        assertThat(row.getAsString(MediaStore.Images.Media.RELATIVE_PATH))
            .isEqualTo("Pictures/Kongi")
        assertThat(row.getAsInteger(MediaStore.Images.Media.IS_PENDING)).isEqualTo(0)
        val saved = BitmapFactory.decodeFile(gallery.file(id).path)
        assertThat(saved.sameAs(picture)).isTrue()
    }

    @Test
    fun saveToGallery_sameNameAgain_keepsOnePicture() = runTest {
        exporter.saveToGallery(picture, "kongi-Lakeside")
        val outcome = exporter.saveToGallery(picture, "kongi-Lakeside")
        exporter.saveToGallery(picture, "kongi-SummerSea")

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(
            gallery.rows.values.map { it.getAsString(MediaStore.Images.Media.DISPLAY_NAME) },
        ).containsExactly("kongi-Lakeside.png", "kongi-SummerSea.png")
    }

    @Test
    fun saveToGallery_cannotBeWritten_leavesNothingBehind() = runTest {
        gallery.refusesFiles = true

        val outcome = exporter.saveToGallery(picture, "kongi-Lakeside")

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.UNKNOWN))
        assertThat(gallery.rows).isEmpty()
    }

    @Test
    @Config(sdk = [28])
    fun saveToGallery_android9_isNotOffered() = runTest {
        assertThat(exporter.canSaveToGallery).isFalse()
        assertThat(exporter.saveToGallery(picture, "kongi")).isInstanceOf<Outcome.Failure<*>>()
        assertThat(gallery.rows).isEmpty()
    }

    @Test
    fun writeTo_documentThatIsGone_fails() = runTest {
        gallery.refusesFiles = true

        assertThat(exporter.writeTo("content://media/document/1", picture))
            .isEqualTo(Outcome.Failure(DataError.Local.UNKNOWN))
    }

    @Test
    fun writeTo_document_writesThePicture() = runTest {
        assertThat(exporter.writeTo("content://media/document/7", picture))
            .isEqualTo(Outcome.Success(Unit))

        assertThat(BitmapFactory.decodeFile(gallery.file(7).path).sameAs(picture)).isTrue()
    }

    /** FileProvider compares paths by their slashes, so it finds no file at all on Windows. */
    @Test
    fun prepareToShare_lendsTheFileInTheCache() = runTest {
        assumeTrue(File.separatorChar == '/')

        val uri = exporter.prepareToShare(picture, "kongi-Lakeside").getOrNull()

        assertThat(uri).isEqualTo(
            "content://${context.packageName}.pictures/pictures/kongi-Lakeside.png",
        )
        val lent = context.contentResolver.openInputStream(checkNotNull(uri).toUri())
            .use(BitmapFactory::decodeStream)
        assertThat(lent.sameAs(picture)).isTrue()
    }

    companion object {
        const val SDK = 35
    }
}

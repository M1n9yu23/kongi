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

package com.debugyu.kongi.core.licenses

import android.content.Context
import androidx.annotation.RawRes
import com.debugyu.kongi.core.domain.IoDispatcher
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.debugyu.kongi.core.pixelart.R as PixelArtR
import com.mikepenz.aboutlibraries.util.withContext as fromAppResources

/**
 * Reads the notices bundled with the app: the dependency list the AboutLibraries Gradle plugin
 * writes into the app's `res/raw/aboutlibraries.json` at build time, plus the pixel font, which
 * is a file in the app rather than a dependency the plugin can see.
 *
 * Reading the file and its license texts, about a hundred kilobytes, runs on the IO dispatcher.
 */
internal class BundledOpenSourceNotices @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : OpenSourceNotices {

    override suspend fun load(): List<OpenSourceNotice> = withContext(ioDispatcher) {
        // The library returns an empty list instead of failing when the file is missing.
        val libraries = Libs.Builder().fromAppResources(context).build().libraries
        check(libraries.isNotEmpty()) { "The bundled dependency list is missing or empty" }
        (libraries.map { it.toNotice() } + galmuri())
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }

    private fun galmuri() = OpenSourceNotice(
        id = GALMURI_ID,
        name = GALMURI_NAME,
        version = GALMURI_VERSION,
        licenses = listOf(
            OpenSourceLicense(
                name = OFL_NAME,
                text = readRaw(PixelArtR.raw.galmuri_license),
                url = OFL_URL,
            ),
        ),
    )

    private fun readRaw(@RawRes id: Int): String =
        context.resources.openRawResource(id).bufferedReader().use { it.readText() }

    private companion object {
        const val GALMURI_ID = "quiple:galmuri"
        const val GALMURI_NAME = "Galmuri11"

        /** The release the font files in `core:pixelart` were taken from. */
        const val GALMURI_VERSION = "2.40.4"
        const val OFL_NAME = "SIL Open Font License 1.1"
        const val OFL_URL = "https://openfontlicense.org"
    }
}

private fun Library.toNotice() = OpenSourceNotice(
    id = uniqueId,
    name = name,
    version = artifactVersion,
    licenses = licenses
        .sortedBy { it.name }
        .map { OpenSourceLicense(name = it.name, text = it.licenseContent, url = it.url) },
)

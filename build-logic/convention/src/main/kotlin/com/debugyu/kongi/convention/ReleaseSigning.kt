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

package com.debugyu.kongi.convention

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.GradleException
import org.gradle.api.Project
import java.util.Properties

private const val SIGNING_DIR = "signing"
private const val KEYSTORE_PROPERTIES = "keystore.properties"

/**
 * Signs the release build type with the upload key that signing/keystore.properties describes.
 *
 * The file holds storeFile (a path relative to signing/), storePassword, keyAlias and keyPassword.
 * It and the keystore stay out of the repository. Without the file the release build is left
 * unsigned, so a fresh clone and CI still configure and build; Play only accepts a signed bundle.
 * A file that misses a key fails configuration with the key's name, so a typo never yields an
 * unsigned release by accident.
 *
 * The phone and watch apps share one applicationId and therefore one Play listing, which accepts
 * bundles signed with a single upload key; both apps read the same file.
 */
internal fun Project.configureReleaseSigning(extension: ApplicationExtension) {
    val signingDir = rootProject.layout.projectDirectory.dir(SIGNING_DIR)
    val text = providers.fileContents(signingDir.file(KEYSTORE_PROPERTIES)).asText.orNull ?: return
    val properties = Properties().apply { load(text.reader()) }
    fun required(key: String): String = properties.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: throw GradleException("$SIGNING_DIR/$KEYSTORE_PROPERTIES has no value for $key")

    with(extension) {
        val upload = signingConfigs.create("upload") {
            storeFile = signingDir.file(required("storeFile")).asFile
            storePassword = required("storePassword")
            keyAlias = required("keyAlias")
            keyPassword = required("keyPassword")
        }
        buildTypes.getByName("release").signingConfig = upload
    }
}

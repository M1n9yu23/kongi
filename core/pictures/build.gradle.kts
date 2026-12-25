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

plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.hilt)
}

android {
    // The tests lend a picture through the provider in the manifest.
    testOptions.unitTests.isIncludeAndroidResources = true
}

// The one owner of MediaStore and of the FileProvider: a picture the app drew is kept in the gallery
// or lent to the app the user sends it with. Asks for no permission.
dependencies {
    // PictureExporter returns Outcome.
    api(projects.core.domain)
    implementation(libs.androidx.core.ktx)
    implementation(libs.timber)

    testImplementation(libs.robolectric)
    testImplementation(libs.junit4)
    testImplementation(libs.androidx.test.core)
    testRuntimeOnly(libs.junit.vintage.engine)
}

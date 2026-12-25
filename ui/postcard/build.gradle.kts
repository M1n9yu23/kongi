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
    alias(libs.plugins.convention.android.library.compose)
    alias(libs.plugins.convention.screenshot)
}

// The front of Kongi's postcards and the words for what is on it, for the screen that brings one and
// for the album, and the same pictures as bitmaps to keep or to send.
dependencies {
    // PostcardPicture() takes a Modifier, and the place and season the postcard domain defines.
    api(libs.androidx.compose.ui)
    api(projects.domain.postcard)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.core.ktx)
    implementation(projects.core.pixelart)
    // Kongi is in every picture, as it looked at the time.
    implementation(projects.ui.pet)

    testImplementation(libs.androidx.compose.foundation)
}

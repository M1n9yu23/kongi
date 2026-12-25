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
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.convention.screenshot)
}

dependencies {
    implementation(projects.feature.postcard.api)
    // Keeps the picture in the gallery and lends it to other apps.
    implementation(projects.core.pictures)
    implementation(projects.core.pixelart)
    implementation(projects.domain.habit)
    implementation(projects.domain.pet)
    implementation(projects.domain.postcard)
    implementation(projects.ui.habit)
    implementation(projects.ui.pet)
    implementation(projects.ui.postcard)
    // Asks for a file to keep the picture in, on Android 9 and lower.
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.pet.testing)
    testImplementation(projects.domain.postcard.testing)
}

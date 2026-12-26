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

// Kongi as it is drawn on the phone and on the watch. No Material 3 here, so that the watch app
// can use it without the phone's components on its classpath.
dependencies {
    // Kongi() takes a Modifier and a Dp, and the stage and mood the pet domain defines.
    api(libs.androidx.compose.ui)
    api(projects.domain.pet)
    // toKongiAct() picks what Kongi does along from a habit's icon.
    api(projects.domain.habit)
    // KongiPicture gives Kongi as a PixelGrid.
    api(projects.core.pixelart)
    // LeafCount() is text beside a picture.
    implementation(libs.androidx.compose.foundation)
    // The screenshot tests lay frames out in rows.
    testImplementation(libs.androidx.compose.foundation.layout)
}

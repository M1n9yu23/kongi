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

// Kongi's house as a picture: the art, the light it is seen in and the composable that shows it.
// Kongi itself is drawn by ui:pet and placed on top by the screen.
dependencies {
    // YardScene() takes a Modifier and the yard the house domain defines.
    api(libs.androidx.compose.ui)
    api(projects.domain.house)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(projects.core.pixelart)
}

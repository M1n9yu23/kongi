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
    alias(libs.plugins.convention.screenshot)
}

// The watch's tile: Kongi in its room and how far today has come, one swipe from the watch face. A
// tile is not a destination other screens open, so there is no api module: only the watch app
// depends on this one, to merge its service into the manifest.
dependencies {
    implementation(projects.core.designsystemWear)
    implementation(projects.core.domain)
    implementation(projects.core.presentation)
    implementation(projects.domain.watchToday)
    implementation(projects.ui.house)
    implementation(projects.ui.pet)
    implementation(projects.ui.watchToday)
    implementation(libs.androidx.wear.protolayout)
    implementation(libs.androidx.wear.tiles)
    // TileService answers with ListenableFuture; CallbackToFutureAdapter bridges a coroutine.
    implementation(libs.androidx.concurrent.futures)
    implementation(libs.timber)
    implementation(libs.androidx.wear.tiles.tooling.preview)
    implementation(libs.androidx.wear.tooling.preview)
    debugImplementation(libs.androidx.wear.tiles.tooling)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.watchToday.testing)
    // Inflates the layout into views, as the watch does, for the screenshot tests.
    testImplementation(libs.androidx.wear.tiles.renderer)
}

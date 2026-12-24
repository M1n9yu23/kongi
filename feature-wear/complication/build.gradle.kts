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

// The watch face complication: how many of today's habits are done, as a ring and a count. Like
// the tile, it is not a destination, so there is no api module; only the watch app depends on it.
dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.presentation)
    implementation(projects.domain.watchToday)
    implementation(projects.ui.watchToday)
    implementation(libs.androidx.wear.watchface.complications.data.source.ktx)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
}

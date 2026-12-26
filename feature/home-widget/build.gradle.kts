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
    alias(libs.plugins.convention.hilt)
    alias(libs.plugins.convention.screenshot)
}

// The phone's home screen widget: Kongi, how far today has come and the habits to tick off. Like
// the watch tile, it is not a destination other screens open, so there is no api module: only the
// phone app depends on this one, to merge its receiver into the manifest.
dependencies {
    // Its colours by role, light and dark; PixelScale comes along through its api.
    implementation(projects.core.designsystem)
    implementation(projects.core.domain)
    // Keeps Korean words whole when the launcher wraps the text.
    implementation(projects.core.presentation)
    implementation(projects.domain.habit)
    implementation(projects.domain.pet)
    implementation(projects.ui.habit)
    implementation(projects.ui.pet)
    implementation(libs.androidx.glance.appwidget)
    // Glance runs each widget session in WorkManager and asks for 2.7.1 at least. Without this,
    // that old version would be the one in the app.
    implementation(libs.androidx.work.runtime)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.habit.testing)
    testImplementation(projects.domain.pet.testing)
}

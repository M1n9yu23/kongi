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

// A habit's pixel icon as the phone and the watch draw it. No Material 3 here, so that the watch
// app can use it without the phone's components on its classpath.
dependencies {
    // HabitIconImage() takes a Modifier and a Dp, and the icon the habit domain defines.
    api(libs.androidx.compose.ui)
    api(projects.domain.habit)
    // HabitError.toUiText() returns a UiText.
    api(projects.core.presentation)
    implementation(projects.core.pixelart)
    // The screenshot tests lay the icons out in rows.
    testImplementation(libs.androidx.compose.foundation.layout)
}

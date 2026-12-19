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
}

// What every screenshot test needs: the capture helpers, and the test libraries they are built on,
// exposed as api so that a module applying the screenshot convention gets them in one dependency.
// Only test source sets depend on this module.
dependencies {
    api(libs.androidx.compose.ui.test.junit4)
    api(libs.junit4)
    api(libs.robolectric)
    api(libs.roborazzi)
    api(libs.roborazzi.accessibility.check)
    api(libs.roborazzi.compose)
    // captureThemed draws on AppTheme's background.
    implementation(projects.core.designsystem)
}

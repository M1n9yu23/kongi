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

dependencies {
    // AppTheme hands out ColorScheme and Typography, and wraps MaterialTheme.
    api(libs.androidx.compose.material3)
    // PixelShapes hands out SteppedCornerShape.
    api(projects.core.pixelart)
    // Dialogs, and screens with a picture under the status bar, set the colour of its icons.
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.core.ktx)
    // ScreenLoading marks how long a screen stands empty in system traces.
    implementation(libs.androidx.tracing)
}

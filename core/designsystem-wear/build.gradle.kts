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

// The watch counterpart of :core:designsystem, on Wear Compose Material 3. The phone's Material 3
// must stay off the watch classpath, so the two design systems share only :core:pixelart.
dependencies {
    // WearAppTheme hands out the Wear ColorScheme and Typography, and wraps its MaterialTheme.
    api(libs.androidx.wear.compose.material3)
    // The curved styles of the typography are CurvedTextStyle.
    api(libs.androidx.wear.compose.foundation)
    // WearAppTheme hands out ArtColors.
    api(projects.core.pixelart)
}

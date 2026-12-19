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

// The one reader of the open source notices bundled with each app: the dependency list the
// AboutLibraries plugin writes into the app's resources, and the pixel font it cannot see.
dependencies {
    implementation(projects.core.domain)
    // The pixel font's license text. The module's Compose libraries come without a version, which
    // the BOM gives here as it does in every Compose module.
    implementation(projects.core.pixelart)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.aboutlibraries.core)
}

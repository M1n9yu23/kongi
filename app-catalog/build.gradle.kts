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
    alias(libs.plugins.convention.android.application.compose)
    alias(libs.plugins.convention.screenshot)
}

// A developer tool for browsing the design system. It is never published, and the phone app does
// not depend on it, so nothing here reaches the release build's size.
android {
    namespace = "com.debugyu.kongi.catalog"
    defaultConfig {
        applicationIdSuffix = ".catalog"
    }
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.pixelart)
    implementation(projects.ui.habit)
    implementation(projects.ui.house)
    implementation(projects.ui.pet)
    implementation(projects.ui.postcard)
}

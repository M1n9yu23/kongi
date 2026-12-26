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
    alias(libs.plugins.convention.wear.feature)
    alias(libs.plugins.convention.screenshot)
}

dependencies {
    implementation(projects.featureWear.licenses.api)
    implementation(projects.featureWear.pet.api)
    implementation(projects.featureWear.today.api)
    implementation(projects.domain.watchToday)
    implementation(projects.ui.habit)
    // Kongi holds still while the battery saver is on, as its house does.
    implementation(projects.ui.house)
    implementation(projects.ui.pet)
    implementation(projects.ui.watchToday)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.watchToday.testing)
}

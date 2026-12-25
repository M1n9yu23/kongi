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
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.convention.screenshot)
}

dependencies {
    implementation(projects.feature.today.api)
    // The empty list's button opens the habit form and the list button every habit.
    implementation(projects.feature.habitEdit.api)
    implementation(projects.feature.habitList.api)
    // The button over the picture arranges the house, and tapping Kongi opens its room.
    implementation(projects.feature.decorate.api)
    implementation(projects.feature.kongiRoom.api)
    // The other button over the picture opens the album, with new postcards on top of it.
    implementation(projects.feature.postcard.api)
    implementation(projects.feature.postcardAlbum.api)
    implementation(projects.feature.settings.api)
    implementation(projects.domain.habit)
    implementation(projects.domain.house)
    implementation(projects.domain.pet)
    implementation(projects.domain.postcard)
    implementation(projects.ui.habit)
    implementation(projects.ui.house)
    implementation(projects.ui.pet)
    // ReportDrawn: tells the system when the first screen is complete, for startup timing.
    implementation(libs.androidx.activity.compose)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.habit.testing)
    testImplementation(projects.domain.house.testing)
    testImplementation(projects.domain.pet.testing)
    testImplementation(projects.domain.postcard.testing)
}

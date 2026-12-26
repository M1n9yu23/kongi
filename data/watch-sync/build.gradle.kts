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

// The phone's end of the watch sync: it publishes today's habits and Kongi for the watch and
// applies the check-ins the watch sends back.
dependencies {
    implementation(projects.core.datalayer)
    implementation(projects.data.watchSync.protocol)
    implementation(projects.domain.habit)
    implementation(projects.domain.house)
    implementation(projects.domain.pet)
    // The watch vibrates only while the phone's setting allows it.
    implementation(projects.domain.settings)
    implementation(libs.timber)

    testImplementation(projects.core.datalayer.testing)
    testImplementation(projects.core.testing)
    testImplementation(projects.domain.habit.testing)
    testImplementation(projects.domain.house.testing)
    testImplementation(projects.domain.pet.testing)
    testImplementation(projects.domain.settings.testing)
}

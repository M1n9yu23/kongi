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
    implementation(projects.feature.habitEdit.api)
    // Deleting a habit also closes its detail screen below the form.
    implementation(projects.feature.habitDetail.api)
    implementation(projects.domain.habit)
    // The form says when the settings turned every reminder off.
    implementation(projects.domain.settings)
    // A reminder asks for the notification permission.
    implementation(projects.core.permissions)
    implementation(projects.ui.habit)
    // Leaving with unsaved changes catches the system back gesture to ask first.
    implementation(libs.androidx.activity.compose)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.habit.testing)
    testImplementation(projects.domain.settings.testing)
}

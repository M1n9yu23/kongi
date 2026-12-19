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
    implementation(projects.feature.settings.api)
    // The open source notices open from the settings.
    implementation(projects.feature.licenses.api)
    // Once the user's data is deleted, the app starts over from onboarding.
    implementation(projects.feature.onboarding.api)
    implementation(projects.core.domain)
    implementation(projects.domain.settings)
    // Reminders ask for the notification permission.
    implementation(projects.core.permissions)
    // Shows whether a watch is in touch and has the app.
    implementation(projects.core.datalayer)
    // Signing in shows the Google account picker; the account shows only while the backup is on.
    implementation(projects.core.credentials)
    implementation(projects.core.remoteconfig)
    implementation(projects.domain.account)
    // The privacy policy opens in a Custom Tab over the app.
    implementation(libs.androidx.browser)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(projects.core.datalayer.testing)
    testImplementation(projects.core.remoteconfig.testing)
    testImplementation(projects.domain.account.testing)
    testImplementation(projects.domain.settings.testing)
}

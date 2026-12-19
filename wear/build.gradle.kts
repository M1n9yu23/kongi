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
    alias(libs.plugins.convention.wear.application)
    alias(libs.plugins.convention.hilt)
    // Bundles the open source notices the licenses screen shows.
    alias(libs.plugins.convention.aboutlibraries)
}

android {
    defaultConfig {
        // Swaps in HiltTestApplication, so device tests run against the real graph.
        testInstrumentationRunner = "com.debugyu.kongi.wear.HiltTestRunner"
    }
}

dependencies {
    implementation(projects.core.datalayer)
    implementation(projects.core.designsystemWear)
    implementation(projects.core.navigation)
    implementation(projects.core.time)
    implementation(projects.data.watchToday)
    implementation(projects.feature.wearComplication)
    implementation(projects.feature.wearLicenses.api)
    implementation(projects.feature.wearLicenses.impl)
    implementation(projects.feature.wearPet.api)
    implementation(projects.feature.wearPet.impl)
    implementation(projects.feature.wearTile)
    implementation(projects.feature.wearToday.api)
    implementation(projects.feature.wearToday.impl)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.wear.compose.navigation3)
    implementation(libs.timber)

    debugImplementation(libs.leakcanary.android)

    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(libs.assertk)
    kspAndroidTest(libs.hilt.compiler)
    kspAndroidTest(libs.kotlin.metadata.jvm)
}

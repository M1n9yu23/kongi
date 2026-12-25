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

import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

plugins {
    alias(libs.plugins.convention.android.application.compose)
    alias(libs.plugins.convention.hilt)
    // Bundles the open source notices the licenses screen shows.
    alias(libs.plugins.convention.aboutlibraries)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    defaultConfig {
        // Swaps in HiltTestApplication, so device tests run against the real graph.
        testInstrumentationRunner = "com.debugyu.kongi.HiltTestRunner"
    }
    buildTypes {
        release {
            // The R8 mapping goes to the Firebase project the build reports to, so crash stack
            // traces read as source names. Without that project's file there is nowhere to send it.
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = file("src/release/google-services.json").exists()
            }
        }
        // The Baseline Profile plugin generates the profile on nonMinifiedRelease and measures
        // startup on benchmarkRelease. Declared here, it no longer copies release into them, so
        // initWith does. They are installed only on test devices, never shipped: the debug key
        // signs them and their mapping files stay on this machine.
        listOf("benchmarkRelease", "nonMinifiedRelease").forEach { name ->
            create(name) {
                initWith(getByName("release"))
                signingConfig = signingConfigs.getByName("debug")
                configure<CrashlyticsExtension> { mappingFileUploadEnabled = false }
            }
        }
        // The profile names classes and methods as the source does; R8 rewrites it for the
        // release build. The plugin turns off isMinifyEnabled here but not the optimization block.
        getByName("nonMinifiedRelease") { optimization { enable = false } }
    }
}

dependencies {
    // Installed before any other startup work, so every Firebase request carries a token.
    implementation(projects.core.appcheck)
    // The release log tree and, through it, Crashlytics.
    implementation(projects.core.crashreporting)
    implementation(projects.core.designsystem)
    implementation(projects.core.domain)
    implementation(projects.core.navigation)
    // The app picks the notification icon.
    implementation(projects.core.notifications)
    implementation(projects.core.remoteconfig)
    // The clock and its ticks; the debug build's clock can be moved from adb.
    implementation(projects.core.time)
    implementation(projects.data.account)
    implementation(projects.data.habit)
    implementation(projects.data.house)
    implementation(projects.data.pet)
    implementation(projects.data.postcard)
    implementation(projects.data.settings)
    implementation(projects.data.watchSync)
    // OnboardingRoute or TodayRoute is the first screen on a fresh start.
    implementation(projects.feature.decorate.api)
    implementation(projects.feature.habitDetail.api)
    implementation(projects.feature.habitEdit.api)
    implementation(projects.feature.habitList.api)
    implementation(projects.feature.kongiRoom.api)
    implementation(projects.feature.licenses.api)
    implementation(projects.feature.onboarding.api)
    implementation(projects.feature.postcard.api)
    implementation(projects.feature.postcardAlbum.api)
    implementation(projects.feature.settings.api)
    implementation(projects.feature.today.api)
    // Each screen's impl contributes its EntryInstaller to the set AppNavigation shows.
    implementation(projects.feature.decorate.impl)
    implementation(projects.feature.habitDetail.impl)
    implementation(projects.feature.habitEdit.impl)
    implementation(projects.feature.habitList.impl)
    // The home screen widget: merges its receiver into the manifest, its updater into startup.
    implementation(projects.feature.homeWidget)
    implementation(projects.feature.kongiRoom.impl)
    implementation(projects.feature.licenses.impl)
    implementation(projects.feature.onboarding.impl)
    implementation(projects.feature.postcard.impl)
    implementation(projects.feature.postcardAlbum.impl)
    implementation(projects.feature.settings.impl)
    implementation(projects.feature.today.impl)
    // Kongi's pictures are drawn at startup, before a screen asks for them.
    implementation(projects.ui.pet)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    // Installs the Baseline Profile on devices where the Play Store does not, such as sideloads.
    implementation(libs.androidx.profileinstaller)
    implementation(libs.timber)

    baselineProfile(projects.baselineprofile)

    debugImplementation(libs.leakcanary.android)
    // The activity the compose rule launches in device tests; debug only, never in a release.
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(projects.domain.habit.testing)
    testImplementation(projects.domain.pet.testing)
    testImplementation(projects.domain.settings.testing)

    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(libs.assertk)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    kspAndroidTest(libs.hilt.compiler)
    kspAndroidTest(libs.kotlin.metadata.jvm)
}

// Firebase reads src/debug/google-services.json (the development project) and
// src/release/google-services.json (the production one). Neither is in the repository, so a clone,
// and CI, build without them: the app then runs with Firebase off and reports nothing.
googleServices {
    missingGoogleServicesStrategy =
        com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy.WARN
}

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

// Drives the release-like build of :app from outside its process: generates the Baseline Profile
// the app ships with, and measures cold startup with and without it.
plugins {
    alias(libs.plugins.convention.android.test)
    alias(libs.plugins.baselineprofile)
}

android {
    targetProjectPath = ":app"
    defaultConfig {
        // The project measures on emulators only. Their timings are slower and noisier than a
        // phone's, so the numbers are compared with each other, never read as a phone's.
        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR"
    }
}

baselineProfile {
    // The emulator already running, rather than a Gradle Managed Device the build would download.
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
}

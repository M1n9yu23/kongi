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
    alias(libs.plugins.convention.jvm.library)
    alias(libs.plugins.convention.hilt)
}

// Today as the watch knows it: the phone's list, mirrored, and the taps the watch sends back.
dependencies {
    // Public signatures name Outcome, AppClock and Flow, and the habit, house and Kongi value types.
    api(projects.core.domain)
    api(projects.domain.habit)
    api(projects.domain.house)
    api(projects.domain.pet)
    api(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.watchToday.testing)
}

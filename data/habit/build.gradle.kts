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
    alias(libs.plugins.convention.room)
}

dependencies {
    api(projects.domain.habit)
    // The reminders follow the settings' reminder switch.
    implementation(projects.domain.settings)
    // The cloud backup syncs with the signed-in account.
    implementation(projects.domain.account)
    // The one Firestore instance, with the cache policy every backup shares.
    implementation(projects.core.firestore)
    implementation(projects.core.database)
    implementation(projects.core.notifications)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(projects.domain.habit.testing)
    testImplementation(projects.domain.settings.testing)

    androidTestImplementation(projects.core.testing)
    androidTestImplementation(projects.domain.account.testing)
    androidTestImplementation(projects.domain.habit.testing)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.assertk)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.turbine)
}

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

// The one owner of the Wearable Data Layer: the phone and the watch share data items through it,
// and its listener service wakes the app when a paired device changes one.
dependencies {
    // DataLayerItems returns Outcome; DataItemListener runs suspend work.
    api(projects.core.domain)
    implementation(libs.horologist.datalayer)
    // The phone's view of its watches and the install prompt; unused in the watch app.
    implementation(libs.horologist.datalayer.phone)
    implementation(libs.play.services.wearable)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.timber)
}

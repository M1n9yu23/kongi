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
}

dependencies {
    // The qualifiers are annotated with javax.inject.Qualifier. Nothing here is processed, so the
    // module takes the annotation artifact rather than the hilt convention plugin, and keeps it
    // off its consumers' compile classpath.
    implementation(libs.hilt.core)
    // ClockTicks hands out a Flow.
    api(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}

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

package com.debugyu.kongi.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project

/**
 * Sets compileSdk to the catalog's major and minor API level.
 *
 * The minor level matters: AndroidX artifacts built against a minor SDK release record it in their
 * AAR metadata, and a compileSdk of the bare major level fails the AAR metadata check.
 */
internal fun Project.configureCompileSdk(extension: CommonExtension) {
    val major = catalogVersionInt("projectCompileSdkVersion")
    val minor = catalogVersionInt("projectCompileSdkMinorVersion")
    extension.compileSdk {
        version = release(major) { minorApiLevel = minor }
    }
}

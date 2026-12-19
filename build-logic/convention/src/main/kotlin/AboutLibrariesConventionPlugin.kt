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

import com.mikepenz.aboutlibraries.plugin.AboutLibrariesExtension
import com.mikepenz.aboutlibraries.plugin.StrictMode
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * For each app that ships its own binary, :app and :wear: writes every dependency of the build and
 * its license text into the app's `res/raw/aboutlibraries.json`, which `:core:licenses` reads for
 * the open source notices screen. License texts are fetched from SPDX while building.
 *
 * Both apps check against one list of allowed licenses, so a dependency only the watch brings is
 * reviewed the same way as the phone's.
 */
class AboutLibrariesConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.mikepenz.aboutlibraries.plugin.android")

            extensions.configure<AboutLibrariesExtension> {
                license {
                    // A dependency under any other license fails the build until it is reviewed
                    // and added.
                    strictMode.set(StrictMode.FAIL)
                    // ASDKL: the Google Play services client libraries the watch sync talks to the
                    // Data Layer through. The Play Integrity and Play Core terms: libraries
                    // Firebase Authentication brings. Google's terms allow shipping each of them
                    // inside an app under any license. The Go License: re2j, which Firestore
                    // brings, under the BSD-3-Clause text word for word.
                    allowedLicenses.addAll(
                        "Apache-2.0",
                        "MIT",
                        "BSD-2-Clause",
                        "BSD-3-Clause",
                        "ASDKL",
                        "PCSDKToS",
                        "Play Integrity API Terms of Service",
                        "Go License",
                    )
                }
            }
        }
    }
}

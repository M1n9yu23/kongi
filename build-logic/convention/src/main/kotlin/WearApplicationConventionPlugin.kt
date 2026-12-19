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

import com.android.build.api.dsl.ApplicationExtension
import com.debugyu.kongi.convention.catalogVersionInt
import com.debugyu.kongi.convention.configureComposeCompiler
import com.debugyu.kongi.convention.hasDeviceTests
import com.debugyu.kongi.convention.libs
import com.debugyu.kongi.convention.pathToPackageName
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * For the Wear OS app :wear.
 *
 * It shares the phone app's applicationId and SDK levels except minSdk, which is the Wear OS 3
 * floor. Its Kotlin code lives in its own namespace so the two apps never define the same class.
 *
 * Google Play needs a unique versionCode for every bundle uploaded under one applicationId, so the
 * watch adds a fixed offset to the phone's code. Bumping the catalog's code once moves both apps,
 * and the watch build always ranks higher on a device that could match either.
 *
 * Phone Material 3 is left out on purpose: its components look like Wear ones by name but
 * are not built for round screens, and having both on the classpath invites the wrong import.
 */
class WearApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(AndroidApplicationConventionPlugin::class.java)
            configureComposeCompiler()

            extensions.configure<ApplicationExtension> {
                namespace = pathToPackageName()
                defaultConfig {
                    minSdk = catalogVersionInt("projectWearMinSdkVersion")
                    versionCode = catalogVersionInt("projectVersionCode") +
                        catalogVersionInt("projectWearVersionCodeOffset")
                }
                buildFeatures { compose = true }
            }

            val bom = libs.findLibrary("androidx-compose-bom").get()
            dependencies {
                "implementation"(platform(bom))
                if (hasDeviceTests) "androidTestImplementation"(platform(bom))
                "implementation"(libs.findLibrary("androidx-activity-compose").get())
                "implementation"(libs.findLibrary("androidx-compose-ui").get())
                "implementation"(libs.findLibrary("androidx-wear-compose-foundation").get())
                "implementation"(libs.findLibrary("androidx-wear-compose-material3").get())
                "implementation"(libs.findLibrary("androidx-wear-tooling-preview").get())
                "debugImplementation"(libs.findLibrary("androidx-compose-ui-tooling").get())
                "debugImplementation"(libs.findLibrary("androidx-compose-ui-test-manifest").get())
            }
        }
    }
}

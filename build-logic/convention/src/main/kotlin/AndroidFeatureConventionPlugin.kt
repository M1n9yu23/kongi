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

import com.debugyu.kongi.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * For feature:<screen>:impl. It adds only the UI kernel every screen uses; the routes, domains and
 * ui:<domain> modules a screen names are declared by the module itself.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(AndroidLibraryComposeConventionPlugin::class.java)
            pluginManager.apply(HiltConventionPlugin::class.java)

            dependencies {
                // EntryInstaller and Navigator are in every impl's public surface; navigation3-ui
                // (NavKey, EntryProviderScope, scene metadata) arrives through this api edge.
                "api"(project(":core:navigation"))
                "implementation"(project(":core:presentation"))
                "implementation"(project(":core:designsystem"))
                "implementation"(libs.findLibrary("androidx-compose-material3").get())

                "implementation"(
                    libs.findLibrary("androidx-hilt-lifecycle-viewmodel-compose").get(),
                )
                "implementation"(libs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
                "implementation"(libs.findLibrary("androidx-lifecycle-runtime-compose").get())
            }
        }
    }
}

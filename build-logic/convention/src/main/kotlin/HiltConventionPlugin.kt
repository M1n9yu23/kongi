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
 * Applied by every module that declares @Inject classes or Hilt modules.
 *
 * The Hilt compiler runs through KSP in each such module. A JVM module gets hilt-core only, because
 * the Hilt Gradle plugin works on Android modules alone; Android modules also get the Hilt plugin.
 *
 * Dagger depends on a kotlin-metadata-jvm that reads metadata at most one Kotlin version ahead of
 * its own. Adding the artifact at the project's Kotlin version to the processor path lets Gradle
 * pick the newer one, otherwise Hilt fails with "Provided Metadata instance has version X".
 */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")
            dependencies {
                "ksp"(libs.findLibrary("hilt-compiler").get())
                "ksp"(libs.findLibrary("kotlin-metadata-jvm").get())
            }

            pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
                dependencies { "implementation"(libs.findLibrary("hilt-core").get()) }
            }
            pluginManager.withPlugin("com.android.base") {
                pluginManager.apply("com.google.dagger.hilt.android")
                dependencies { "implementation"(libs.findLibrary("hilt-android").get()) }
            }
        }
    }
}

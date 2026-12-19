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

import com.android.build.api.dsl.CommonExtension
import com.debugyu.kongi.convention.libs
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Roborazzi screenshot tests in a Compose module's local tests, applied after the module's Android
 * convention plugin.
 *
 * Baselines are written to `src/test/screenshots` so that they are committed and
 * `verifyRoborazziDebug` can compare against them on any machine. The images a failed comparison
 * leaves behind go to `build/outputs/roborazzi-compare`, so that they never sit next to the
 * baselines. Robolectric runs on JUnit 4, so the vintage engine runs those tests next to the
 * Jupiter ones; without it they are silently skipped.
 */
class ScreenshotConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("io.github.takahirom.roborazzi")

            extensions.configure<CommonExtension> {
                // Robolectric needs the merged resources: themes, strings, the pixel font.
                testOptions.unitTests.isIncludeAndroidResources = true
            }
            extensions.configure<RoborazziExtension> {
                outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
                compare.outputDir.set(layout.buildDirectory.dir("outputs/roborazzi-compare"))
            }

            dependencies {
                "testImplementation"(project(":core:designsystem:testing"))
                "testRuntimeOnly"(libs.findLibrary("junit-vintage-engine").get())
                // Declares the activity that createComposeRule() hosts content in.
                "debugImplementation"(libs.findLibrary("androidx-compose-ui-test-manifest").get())
            }
        }
    }
}

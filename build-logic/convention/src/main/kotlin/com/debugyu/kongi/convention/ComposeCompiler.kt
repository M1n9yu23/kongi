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

import org.gradle.api.Project
import org.gradle.api.tasks.PathSensitivity
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

private const val COMPOSE_REPORTS_PROPERTY = "kongi.composeReports"

/**
 * Applies the Compose compiler plugin to a module that renders Compose UI, with the stability
 * configuration in `build-logic/compose-stability.conf`.
 *
 * The Kotlin Gradle plugin passes that file to the compiler without making it an input of the
 * compile task, so an edit to it would leave every compilation up to date and the classes built
 * with the old list. It is registered as an input here so an edit recompiles each module.
 *
 * Passing `-Pkongi.composeReports=true` writes the compiler's stability reports and metrics to
 * `build/compose-reports` and `build/compose-metrics` of each module. The reports are not task
 * outputs, so a compilation restored from the build cache or skipped as up to date would write
 * nothing: with the property set, Kotlin compilation always runs. That is why it is off by default.
 */
internal fun Project.configureComposeCompiler() {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    val stabilityConfiguration =
        isolated.rootProject.projectDirectory.file("build-logic/compose-stability.conf")
    extensions.configure<ComposeCompilerGradlePluginExtension> {
        stabilityConfigurationFiles.add(stabilityConfiguration)
    }
    tasks.withType<KotlinCompile>().configureEach {
        inputs.file(stabilityConfiguration)
            .withPropertyName("composeStabilityConfiguration")
            .withPathSensitivity(PathSensitivity.NONE)
    }

    val reportsRequested = providers.gradleProperty(COMPOSE_REPORTS_PROPERTY)
        .map(String::toBoolean)
        .getOrElse(false)
    if (!reportsRequested) return

    extensions.configure<ComposeCompilerGradlePluginExtension> {
        reportsDestination.set(layout.buildDirectory.dir("compose-reports"))
        metricsDestination.set(layout.buildDirectory.dir("compose-metrics"))
    }
    tasks.withType<KotlinCompile>().configureEach {
        outputs.doNotCacheIf("Compose reports are written outside the task outputs") { true }
        outputs.upToDateWhen { false }
    }
}

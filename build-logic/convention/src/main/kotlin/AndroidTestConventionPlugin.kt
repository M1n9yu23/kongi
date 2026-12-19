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

import com.android.build.api.dsl.TestExtension
import com.debugyu.kongi.convention.catalogVersionInt
import com.debugyu.kongi.convention.configureCompileSdk
import com.debugyu.kongi.convention.configureKotlinJvmTarget
import com.debugyu.kongi.convention.pathToPackageName
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * A test-only module whose tests drive another module's app from outside its process, such as the
 * Baseline Profile generator and the startup benchmarks. The module names its app with
 * `targetProjectPath`; it shares the app's SDK levels so it installs on the same devices.
 */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.test")

            extensions.configure<TestExtension> {
                namespace = pathToPackageName()
                configureCompileSdk(this)
                defaultConfig {
                    minSdk = catalogVersionInt("projectMinSdkVersion")
                    targetSdk = catalogVersionInt("projectTargetSdkVersion")
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
            }
            configureKotlinJvmTarget()
        }
    }
}

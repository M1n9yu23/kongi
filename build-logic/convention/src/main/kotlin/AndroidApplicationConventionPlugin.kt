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
import com.debugyu.kongi.convention.ROOT_PACKAGE
import com.debugyu.kongi.convention.catalogVersion
import com.debugyu.kongi.convention.catalogVersionInt
import com.debugyu.kongi.convention.configureCompileSdk
import com.debugyu.kongi.convention.configureInstrumentedTests
import com.debugyu.kongi.convention.configureKotlinJvmTarget
import com.debugyu.kongi.convention.configureReleaseSigning
import com.debugyu.kongi.convention.configureUnitTests
import com.debugyu.kongi.convention.libs
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * The base for every installable app (phone and watch).
 *
 * Release builds use the AGP 9.3+ optimization block, which runs R8 code and resource optimization
 * together and reads keep rules from src/<variant>/keepRules. They are signed with the upload key
 * when signing/keystore.properties exists (see configureReleaseSigning).
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

            extensions.configure<ApplicationExtension> {
                namespace = ROOT_PACKAGE
                configureCompileSdk(this)
                defaultConfig {
                    applicationId = catalogVersion("projectApplicationId")
                    minSdk = catalogVersionInt("projectMinSdkVersion")
                    targetSdk = catalogVersionInt("projectTargetSdkVersion")
                    versionCode = catalogVersionInt("projectVersionCode")
                    versionName = catalogVersion("projectVersionName")
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                // Off by default since AGP 8.0.
                buildFeatures { buildConfig = true }
                androidResources {
                    // Lists the app under the system's per-app language setting (Android 13+).
                    // Each app module needs res/resources.properties naming the default locale.
                    generateLocaleConfig = true
                    // Drops library translations into other languages. Android picks the
                    // configuration's locale from the languages the APK's resources come in, so
                    // with only these left a device in another language resolves to English for
                    // dates and plural rules too, not just for the app's own strings.
                    localeFilters += APP_LOCALES
                }
                buildTypes {
                    getByName("release") {
                        optimization { enable = true }
                    }
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
                packaging {
                    resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
                }
                configureReleaseSigning(this)
            }
            configureKotlinJvmTarget()
            configureUnitTests()
            configureInstrumentedTests()

            dependencies {
                "implementation"(libs.findLibrary("kotlinx-coroutines-core").get())
                "implementation"(libs.findLibrary("kotlinx-serialization-json").get())
            }
        }
    }

    private companion object {
        /** The languages the app's own strings come in: values/ (English) and values-ko/. */
        val APP_LOCALES = setOf("en", "ko")
    }
}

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
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

internal const val ROOT_PACKAGE = "com.debugyu.kongi"

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/** Project configuration lives in the catalog so no module hardcodes an SDK level. */
internal fun Project.catalogVersion(alias: String): String =
    libs.findVersion(alias).get().requiredVersion

internal fun Project.catalogVersionInt(alias: String): Int = catalogVersion(alias).toInt()

/**
 * `:feature:habit-edit:impl` -> `com.debugyu.kongi.feature.habitedit.impl`: a dashed segment is one word.
 *
 * The watch's modules keep the packages they had inside `feature`: `:feature-wear:tile` ->
 * `com.debugyu.kongi.feature.weartile`. The watch remembers a placed tile or complication by its
 * service's class name, so a new package would drop the ones people already use.
 */
internal fun Project.pathToPackageName(): String = ROOT_PACKAGE +
    path
        .replace(":feature-wear:", ":feature:wear-")
        .replace(":", ".")
        .replace("-", "")
        .lowercase()

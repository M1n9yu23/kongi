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

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "kongi"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":app-catalog")
include(":baselineprofile")
include(":core:appcheck")
include(":core:crashreporting")
include(":core:crashreporting:testing")
include(":core:credentials")
include(":core:database")
include(":core:datalayer")
include(":core:datalayer:testing")
include(":core:designsystem")
include(":core:designsystem:testing")
include(":core:designsystem-wear")
include(":core:domain")
include(":core:firestore")
include(":core:licenses")
include(":core:navigation")
include(":core:notifications")
include(":core:permissions")
include(":core:pictures")
include(":core:pixelart")
include(":core:presentation")
include(":core:remoteconfig")
include(":core:remoteconfig:testing")
include(":core:testing")
include(":core:time")
include(":data:account")
include(":data:habit")
include(":data:house")
include(":data:pet")
include(":data:postcard")
include(":data:settings")
include(":data:watch-sync")
include(":data:watch-sync:protocol")
include(":data:watch-today")
include(":domain:account")
include(":domain:account:testing")
include(":domain:habit")
include(":domain:habit:testing")
include(":domain:house")
include(":domain:house:testing")
include(":domain:pet")
include(":domain:pet:testing")
include(":domain:postcard")
include(":domain:postcard:testing")
include(":domain:settings")
include(":domain:settings:testing")
include(":domain:watch-today")
include(":domain:watch-today:testing")
include(":feature:decorate:api")
include(":feature:decorate:impl")
include(":feature:habit-detail:api")
include(":feature:habit-detail:impl")
include(":feature:habit-edit:api")
include(":feature:habit-edit:impl")
include(":feature:habit-list:api")
include(":feature:habit-list:impl")
include(":feature:home-widget")
include(":feature:kongi-room:api")
include(":feature:kongi-room:impl")
include(":feature:licenses:api")
include(":feature:licenses:impl")
include(":feature:onboarding:api")
include(":feature:onboarding:impl")
include(":feature:postcard:api")
include(":feature:postcard:impl")
include(":feature:postcard-album:api")
include(":feature:postcard-album:impl")
include(":feature:settings:api")
include(":feature:settings:impl")
include(":feature:today:api")
include(":feature:today:impl")
include(":feature-wear:complication")
include(":feature-wear:licenses:api")
include(":feature-wear:licenses:impl")
include(":feature-wear:pet:api")
include(":feature-wear:pet:impl")
include(":feature-wear:tile")
include(":feature-wear:today:api")
include(":feature-wear:today:impl")
include(":ui:habit")
include(":ui:house")
include(":ui:pet")
include(":ui:postcard")
include(":ui:watch-today")
include(":wear")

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

package com.debugyu.kongi.core.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.tasks.await
import timber.log.Timber

/**
 * Values from Firebase Remote Config.
 *
 * No in-app defaults are registered with Firebase: [FeatureFlag.defaultValue] is the only default,
 * applied by [asFlagValue].
 */
internal class FirebaseRemoteValues(private val remoteConfig: FirebaseRemoteConfig) : RemoteValues {

    override suspend fun load() {
        remoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds = MINIMUM_FETCH_INTERVAL.inWholeSeconds
            },
        ).await()
        remoteConfig.ensureInitialized().await()
    }

    override suspend fun fetchAndActivate(): Boolean = remoteConfig.fetchAndActivate().await()

    override fun valueOf(flag: FeatureFlag): Boolean =
        remoteConfig.getValue(flag.key).asFlagValue(flag)
}

/** No values but the defaults: the build has no Firebase configuration, so Firebase never started. */
internal object InAppDefaults : RemoteValues {

    override suspend fun load() {
        Timber.i("Firebase 설정이 없는 빌드라 기능 플래그는 앱 안 기본값만 써요")
    }

    override suspend fun fetchAndActivate(): Boolean = false

    override fun valueOf(flag: FeatureFlag): Boolean = flag.defaultValue
}

/**
 * This value as the state of [flag]: the fetched value when there is one and it reads as a
 * boolean, otherwise the flag's default, so a typo in the console turns no feature off.
 */
internal fun FirebaseRemoteConfigValue.asFlagValue(flag: FeatureFlag): Boolean {
    if (source != FirebaseRemoteConfig.VALUE_SOURCE_REMOTE) return flag.defaultValue
    return try {
        asBoolean()
    } catch (_: IllegalArgumentException) {
        Timber.w("원격 기능 플래그 값이 참/거짓이 아니라 기본값을 써요 (%s)", flag.name)
        flag.defaultValue
    }
}

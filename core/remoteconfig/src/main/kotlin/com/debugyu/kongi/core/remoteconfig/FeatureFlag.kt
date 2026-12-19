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

/**
 * A feature that can be turned off from the Firebase console without a release.
 *
 * Each flag reads the Remote Config parameter named [key]. Until a value for it has been fetched,
 * and whenever the fetched value is not `true` or `false`, the flag holds [defaultValue], so the
 * app behaves the same without a network connection or a Firebase configuration file.
 *
 * Only switches for whole features belong here. Values that shape what the user has already
 * earned, such as the bamboo leaves each growth stage needs, stay constants in the app: changing
 * them remotely would move the user's progress under them.
 */
enum class FeatureFlag(internal val key: String, val defaultValue: Boolean) {

    /**
     * Whether signing in and backing up to the cloud are offered and syncing runs. Turned off if
     * the Firestore traffic would outgrow the free quota.
     */
    CLOUD_BACKUP(key = "cloud_backup_enabled", defaultValue = true),
}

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

package com.debugyu.kongi.core.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * The manifest permissions behind this one on the running API level. An empty list means it is
 * not asked for at runtime here: notifications below Android 13.
 */
internal fun Permission.toManifestPermissions(): List<String> = when (this) {
    Permission.NOTIFICATIONS ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }
}

/**
 * Whether the user turned this off in the system settings even though it is granted, or on an API
 * level that never asks. Notifications can be switched off for the app as a whole.
 */
internal fun Permission.isSwitchedOff(context: Context): Boolean = when (this) {
    Permission.NOTIFICATIONS -> !NotificationManagerCompat.from(context).areNotificationsEnabled()
}

/** The system settings page where the user can turn this permission on. */
internal fun Permission.settingsIntent(context: Context): Intent = when (this) {
    Permission.NOTIFICATIONS ->
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
}

/** The app's page in the system settings, for a device without the permission's own page. */
internal fun appDetailsIntent(context: Context): Intent = Intent(
    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
    Uri.fromParts("package", context.packageName, null),
)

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

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.AlarmManagerCompat
import androidx.core.content.getSystemService

/**
 * Whether the app may set alarms that go off at an exact moment, and the way to the system
 * settings where the user decides. Unlike a [Permission] there is no dialog to ask with. Get one
 * with [rememberExactAlarmAccess] in a screen's Root.
 */
class ExactAlarmAccess internal constructor(private val context: Context) {

    /** True below Android 12, which always allows them. The settings may change it any time. */
    fun isAllowed(): Boolean =
        AlarmManagerCompat.canScheduleExactAlarms(checkNotNull(context.getSystemService()))

    /** Opens the app's "Alarms & reminders" settings page. Only ever called from a user's tap. */
    @SuppressLint("InlinedApi") // An older device has no such page and falls through to the app's.
    fun openSettings() {
        val page = Intent(
            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            Uri.fromParts("package", context.packageName, null),
        )
        try {
            context.startActivity(page)
        } catch (_: ActivityNotFoundException) {
            context.startActivity(appDetailsIntent(context))
        }
    }
}

/** Returns the [ExactAlarmAccess] of the app. Call it in a screen's Root. */
@Composable
fun rememberExactAlarmAccess(): ExactAlarmAccess {
    val context = LocalContext.current
    return remember(context) { ExactAlarmAccess(context) }
}

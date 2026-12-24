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

package com.debugyu.kongi

import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.containsNone
import assertk.assertions.isEmpty
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Libraries add permissions to the merged manifest without saying so, and each one the app holds
 * is listed on its store page and has to be accounted for in the Data Safety form. Every
 * permission the installed app requests must be one of those listed here, so a new one fails this
 * test until someone decides whether the app needs it.
 */
@RunWith(AndroidJUnit4::class)
internal class AppPermissionsTest {

    private val requested: List<String> = InstrumentationRegistry.getInstrumentation().targetContext
        .let { context ->
            context.packageManager
                .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
                .requestedPermissions
                .orEmpty()
                .toList()
        }

    @Test
    fun requestedPermissions_areAllExpected() {
        assertThat(requested - EXPECTED - DEBUG_ONLY).isEmpty()
    }

    @Test
    fun requestedPermissions_leaveOutBiometrics() {
        assertThat(requested).containsNone(
            "android.permission.USE_BIOMETRIC",
            "android.permission.USE_FINGERPRINT",
        )
    }

    private companion object {
        /** What the release build requests, and why. */
        val EXPECTED = setOf(
            // Reminders.
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.RECEIVE_BOOT_COMPLETED",
            // Reminders at their exact minute, once the user allows it in the system settings.
            "android.permission.SCHEDULE_EXACT_ALARM",
            // Backup and sign-in.
            "android.permission.INTERNET",
            "android.permission.ACCESS_NETWORK_STATE",
            // The reCAPTCHA client inside Firebase Auth.
            "com.google.android.providers.gsf.permission.READ_GSERVICES",
            // WorkManager, which Glance runs widget updates on.
            "android.permission.WAKE_LOCK",
            "android.permission.FOREGROUND_SERVICE",
            // AndroidX's guard for receivers registered at run time; only this app can hold it.
            "com.debugyu.kongi.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )

        /** LeakCanary writes heap dumps; it is a debug dependency and never ships. */
        val DEBUG_ONLY = setOf(
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
        )
    }
}

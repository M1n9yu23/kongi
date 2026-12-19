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

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.content.ContextCompat

/**
 * Asks for one [Permission] from a screen, tells where it stands, and opens the system settings
 * where the user can change it. Get one with [rememberPermissionRequester] in a screen's Root.
 *
 * The answer to [launch] arrives in the callback given there, also when the activity was
 * recreated while the system dialog was up.
 */
class PermissionRequester internal constructor(
    private val activity: ComponentActivity,
    private val permission: Permission,
    private val manifestPermissions: List<String>,
    private val launcher: ActivityResultLauncher<Array<String>>,
    private val onNotAsked: (PermissionState) -> Unit,
) {

    /**
     * Shows the system dialog. When the permission is not asked for at runtime on this API level
     * the answer comes at once, without a dialog: granted, unless the user switched it off.
     */
    fun launch() {
        if (manifestPermissions.isEmpty()) {
            onNotAsked(currentState())
        } else {
            launcher.launch(manifestPermissions.toTypedArray())
        }
    }

    /** Where the permission stands without asking; see [PermissionState.NOT_DETERMINED]. */
    fun currentState(): PermissionState = resolveQueriedState(
        granted = manifestPermissions.all { activity.isGranted(it) },
        showRationale = manifestPermissions.any {
            activity.shouldShowRequestPermissionRationale(it)
        },
        switchedOff = permission.isSwitchedOff(activity),
    )

    /** Opens the system settings page for the permission. Only ever called from a user's tap. */
    fun openSettings() {
        try {
            activity.startActivity(permission.settingsIntent(activity))
        } catch (_: ActivityNotFoundException) {
            activity.startActivity(appDetailsIntent(activity))
        }
    }
}

/**
 * Returns a [PermissionRequester] for [permission] whose answers go to [onResult]. Call it in a
 * screen's Root, never in a Screen: it needs the activity, which previews do not have.
 */
@Composable
fun rememberPermissionRequester(
    permission: Permission,
    onResult: (PermissionState) -> Unit,
): PermissionRequester {
    val activity = LocalActivity.current as? ComponentActivity
        ?: error("rememberPermissionRequester needs a ComponentActivity")
    val manifestPermissions = remember(permission) { permission.toManifestPermissions() }
    val currentOnResult by rememberUpdatedState(onResult)

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        currentOnResult(
            if (results.isEmpty()) {
                // Dismissed without an answer: the dialog will come again.
                PermissionState.DENIED
            } else {
                resolveStateAfterRequest(
                    granted = results.values.all { it },
                    showRationale = manifestPermissions.any {
                        activity.shouldShowRequestPermissionRationale(it)
                    },
                    switchedOff = permission.isSwitchedOff(activity),
                )
            },
        )
    }

    return remember(activity, permission, launcher) {
        PermissionRequester(activity, permission, manifestPermissions, launcher) { state ->
            currentOnResult(state)
        }
    }
}

private fun Context.isGranted(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

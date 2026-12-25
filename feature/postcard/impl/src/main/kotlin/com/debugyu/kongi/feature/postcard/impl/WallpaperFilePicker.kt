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

package com.debugyu.kongi.feature.postcard.impl

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import java.time.LocalDate

/**
 * Returns what asks the user where to put the wallpaper of a postcard, by the first day of its week,
 * and then calls [onPick] with that day and the uri of the new file. Closing the picker calls
 * nothing. A device without one calls [onUnavailable].
 */
@Composable
internal fun rememberWallpaperFilePicker(
    onPick: (LocalDate, String) -> Unit,
    onUnavailable: (LocalDate) -> Unit,
): (LocalDate) -> Unit {
    // The system may stop the app while the picker is open.
    var askedFor by rememberSaveable { mutableStateOf<Long?>(null) }
    val currentOnPick by rememberUpdatedState(onPick)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/png"),
    ) { uri ->
        val day = askedFor
        if (uri != null && day != null) {
            currentOnPick(LocalDate.ofEpochDay(day), uri.toString())
        }
        askedFor = null
    }
    return { firstDay ->
        askedFor = firstDay.toEpochDay()
        try {
            launcher.launch("kongi.png")
        } catch (_: ActivityNotFoundException) {
            onUnavailable(firstDay)
        }
    }
}

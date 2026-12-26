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

package com.debugyu.kongi.ui.house

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext

/**
 * Returns whether to save power, kept up to date while in the composition: the system's battery
 * saver is on, or the screen is off or dimmed. A watch keeps the app on its dimmed screen after the
 * wrist is lowered, and would go on drawing every frame of an animation there.
 *
 * Compose follows the animation speed setting on its own, but none of these. The scenes hold still
 * meanwhile, and so should whatever stands in them.
 */
@Composable
fun rememberPowerSaving(): State<Boolean> {
    val context = LocalContext.current
    return produceState(initialValue = false, context) {
        val power = context.getSystemService(PowerManager::class.java)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                value = power.isSavingPower
            }
        }
        context.registerReceiver(
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED).apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
            },
        )
        value = power.isSavingPower
        awaitDispose { context.unregisterReceiver(receiver) }
    }
}

private val PowerManager.isSavingPower: Boolean
    get() = isPowerSaveMode || !isInteractive

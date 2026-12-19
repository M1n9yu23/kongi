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

package com.debugyu.kongi.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import timber.log.Timber

/** Hands an alarm that [AndroidReminderAlarms] set to the [ReminderAlarmListener]. */
internal class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = AndroidReminderAlarms.idOf(intent)
        if (id == null) {
            Timber.w("리마인더 알람이 아닌 방송을 받았어요")
            return
        }
        Timber.i("리마인더 알람이 울렸어요 (id=%d)", id)
        runForListener(context, "리마인더 알람") { onAlarm(id) }
    }
}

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

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.time.Instant
import javax.inject.Inject

/**
 * Sets [ReminderAlarms] as wall-clock alarms that wake the device, each within a ten minute window
 * after its time.
 *
 * A window is the most precise alarm Android allows without the exact alarm permission, which the
 * user has to grant by hand on Android 14 and later. It does not go off while the device dozes;
 * picking the device up ends the doze, and the reminder comes then.
 */
internal class AndroidReminderAlarms @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ReminderAlarms {

    private val alarmManager: AlarmManager = checkNotNull(context.getSystemService())

    override fun set(id: Long, at: Instant) {
        try {
            alarmManager.setWindow(
                AlarmManager.RTC_WAKEUP,
                at.toEpochMilli(),
                WINDOW_MILLIS,
                checkNotNull(pendingIntent(id, PendingIntent.FLAG_UPDATE_CURRENT)),
            )
        } catch (e: SecurityException) {
            // Android refuses more than 500 alarms per app. The next start sets them again.
            Timber.e(e, "리마인더 알람을 맞추지 못했어요 (id=%d)", id)
        }
    }

    override fun cancel(id: Long) {
        val existing = pendingIntent(id, PendingIntent.FLAG_NO_CREATE) ?: return
        alarmManager.cancel(existing)
        existing.cancel()
    }

    /**
     * The broadcast the alarm named [id] sends. The id goes into the intent's data, so that each
     * id has its own PendingIntent: extras do not tell PendingIntents apart.
     */
    private fun pendingIntent(id: Long, flag: Int): PendingIntent? = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, ReminderAlarmReceiver::class.java).setData(reminderUri(id)),
        flag or PendingIntent.FLAG_IMMUTABLE,
    )

    internal companion object {
        private const val SCHEME = "kongi-reminder"

        /** How long after its time an alarm may go off, the shortest window Android allows. */
        private const val WINDOW_MILLIS = 10 * 60 * 1_000L

        fun reminderUri(id: Long) = "$SCHEME:$id".toUri()

        /** The id an alarm's intent was made with, or null for any other intent. */
        fun idOf(intent: Intent): Long? =
            intent.data?.takeIf { it.scheme == SCHEME }?.schemeSpecificPart?.toLongOrNull()
    }
}

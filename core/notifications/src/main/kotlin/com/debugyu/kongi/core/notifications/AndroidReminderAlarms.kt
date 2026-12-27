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
import androidx.core.app.AlarmManagerCompat
import androidx.core.content.edit
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

/**
 * Sets [ReminderAlarms] as wall-clock alarms that wake the device.
 *
 * An approximate alarm goes off within a ten minute window after its time, the most precise alarm
 * Android allows without the exact alarm permission. It does not go off while the device dozes;
 * picking the device up ends the doze, and the reminder comes then.
 *
 * An exact alarm has an approximate one behind it, starting a minute later. When the user takes
 * the permission back, Android removes the app's exact alarms and stops the app without telling
 * it, so only the alarm behind it still brings the reminder. Usually the exact alarm goes off
 * first, and setting or cancelling its id then replaces or removes both.
 */
internal class AndroidReminderAlarms @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ReminderAlarms {

    private val alarmManager: AlarmManager = checkNotNull(context.getSystemService())

    /** AlarmManager does not tell an app which alarms it has, so their times are kept here. */
    private val times by lazy { context.getSharedPreferences(TIMES_FILE, Context.MODE_PRIVATE) }

    override fun set(id: Long, at: Instant, exact: Boolean) {
        val isExact = exact && setExact(id, at)
        if (!isExact) cancel(id, Precision.EXACT)
        setWindow(id, if (isExact) at + BACKUP_DELAY else at)
        times.edit { putLong(id.toString(), at.toEpochMilli()) }
    }

    override fun cancel(id: Long) {
        Precision.entries.forEach { cancel(id, it) }
        times.edit { remove(id.toString()) }
    }

    override fun timeOf(id: Long): Instant? {
        val key = id.toString()
        return if (key in times) Instant.ofEpochMilli(times.getLong(key, 0)) else null
    }

    /** Sets the exact alarm and returns true, or returns false when Android does not allow it. */
    private fun setExact(id: Long, at: Instant): Boolean {
        if (!AlarmManagerCompat.canScheduleExactAlarms(alarmManager)) return false
        return try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                at.toEpochMilli(),
                broadcast(id, Precision.EXACT),
            )
            true
        } catch (e: SecurityException) {
            Timber.w(e, "정확한 알람을 맞추지 못해서 10분 안에 울리게 맞춰요 (id=%d)", id)
            false
        }
    }

    private fun setWindow(id: Long, at: Instant) {
        try {
            alarmManager.setWindow(
                AlarmManager.RTC_WAKEUP,
                at.toEpochMilli(),
                WINDOW_MILLIS,
                broadcast(id, Precision.WINDOW),
            )
        } catch (e: SecurityException) {
            // Android refuses more than 500 alarms per app. The next start sets them again.
            Timber.e(e, "리마인더 알람을 맞추지 못했어요 (id=%d)", id)
        }
    }

    private fun cancel(id: Long, precision: Precision) {
        val existing = pendingIntent(id, precision, PendingIntent.FLAG_NO_CREATE) ?: return
        alarmManager.cancel(existing)
        existing.cancel()
    }

    private fun broadcast(id: Long, precision: Precision): PendingIntent =
        checkNotNull(pendingIntent(id, precision, PendingIntent.FLAG_UPDATE_CURRENT))

    /**
     * The broadcast the alarm named [id] sends. The id goes into the intent's data, so that each
     * id has its own PendingIntent: extras do not tell PendingIntents apart. The request code
     * keeps an exact alarm apart from the approximate one behind it.
     */
    private fun pendingIntent(id: Long, precision: Precision, flag: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            precision.requestCode,
            Intent(context, ReminderAlarmReceiver::class.java).setData(reminderUri(id)),
            flag or PendingIntent.FLAG_IMMUTABLE,
        )

    private enum class Precision(val requestCode: Int) {
        /** Keeps the request code of version 0.1.0, whose alarms an update then replaces. */
        WINDOW(requestCode = 0),
        EXACT(requestCode = 1),
    }

    internal companion object {
        private const val SCHEME = "kongi-reminder"
        private const val TIMES_FILE = "reminder_alarms"

        /** How long after its time an alarm may go off, the shortest window Android allows. */
        private const val WINDOW_MILLIS = 10 * 60 * 1_000L

        /** Leaves the exact alarm time to be handled, so that one reminder does not come twice. */
        private val BACKUP_DELAY: Duration = Duration.ofMinutes(1)

        fun reminderUri(id: Long) = "$SCHEME:$id".toUri()

        /** The id an alarm's intent was made with, or null for any other intent. */
        fun idOf(intent: Intent): Long? =
            intent.data?.takeIf { it.scheme == SCHEME }?.schemeSpecificPart?.toLongOrNull()
    }
}

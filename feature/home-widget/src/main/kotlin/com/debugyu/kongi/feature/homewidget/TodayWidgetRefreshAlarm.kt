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

package com.debugyu.kongi.feature.homewidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.getSystemService
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.domain.pet.model.kongiClockChangeAfter
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.time.Duration
import javax.inject.Inject

/**
 * Asks for the today widget to be drawn again at the next time the clock alone changes it:
 * midnight, when the habits move to the next day, and Kongi's bedtime and wake-up time.
 *
 * While the app runs, [TodayWidgetUpdater] already redraws on the hour; the alarm covers the time
 * the app is not running. It does not wake the device: a widget nobody looks at needs no redraw,
 * and the alarm goes off as soon as the device wakes up.
 */
internal class TodayWidgetRefreshAlarm @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val clock: AppClock,
) {

    private val alarmManager: AlarmManager = checkNotNull(context.getSystemService())

    /** Replaces any alarm set before with one for the next change after now. */
    fun setNext() {
        val now = clock.localNow()
        // Counted on the elapsed time since boot, not the wall clock: the alarm then goes off as
        // long after now as the app's clock says, even when that clock is moved in a debug build.
        val delay = Duration.between(now, kongiClockChangeAfter(now)) + MARGIN
        // A plain set() lets the system hold the alarm back by up to an hour, which would leave
        // Kongi awake well past bedtime. The shortest window that needs no exact-alarm permission
        // keeps the redraw within minutes of the change.
        alarmManager.setWindow(
            AlarmManager.ELAPSED_REALTIME,
            SystemClock.elapsedRealtime() + delay.toMillis(),
            WINDOW.toMillis(),
            pendingIntent(),
        )
        Timber.d("%d분 뒤에 위젯을 다시 그리도록 알람을 맞췄어요", delay.toMinutes())
    }

    /** Cancels the alarm, once no widget is left on the home screen. */
    fun cancel() {
        alarmManager.cancel(pendingIntent())
    }

    /**
     * The update broadcast a widget host sends, for every today widget on the home screen now. A
     * widget added later sets the alarm again when it is first drawn, so the list stays complete.
     */
    private fun pendingIntent(): PendingIntent {
        val receiver = ComponentName(context, TodayWidgetReceiver::class.java)
        val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(receiver)
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
            .setComponent(receiver)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        /** Keeps the redraw on the new side of the change should the wall clock run ahead. */
        val MARGIN: Duration = Duration.ofMinutes(1)

        /** How late the system may deliver the alarm; ten minutes is the least it accepts. */
        val WINDOW: Duration = Duration.ofMinutes(10)
    }
}

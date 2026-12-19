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

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject

/** Shows [ReminderNotifier] reminders in the reminder channel that [ReminderChannelInitializer] makes. */
internal class AndroidReminderNotifier @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val icon: NotificationIcon,
) : ReminderNotifier {

    private val manager = NotificationManagerCompat.from(context)

    override fun canNotify(): Boolean = manager.areNotificationsEnabled()

    // canNotify() is checked first; posting without the permission would only be dropped.
    @SuppressLint("MissingPermission")
    override fun show(id: Long, title: String) {
        if (!canNotify()) {
            Timber.i("알림이 꺼져 있어서 리마인더를 보내지 않았어요 (id=%d)", id)
            return
        }
        val text = context.getString(R.string.notifications_reminder_text)
        val publicVersion = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(icon.resId)
            .setContentTitle(context.getString(R.string.notifications_reminder_public_title))
            .build()
        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(icon.resId)
            .setContentTitle(title)
            .setContentText(text)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setContentIntent(openApp())
            .setAutoCancel(true)
            .build()
        manager.notify(TAG, id.hashCode(), notification)
    }

    override fun dismiss(id: Long) {
        manager.cancel(TAG, id.hashCode())
    }

    /** Opens the app the way its launcher icon does, bringing a running task to the front. */
    private fun openApp(): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            ?: return null
        return PendingIntent.getActivity(
            context,
            0,
            launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val TAG = "reminder"
    }
}

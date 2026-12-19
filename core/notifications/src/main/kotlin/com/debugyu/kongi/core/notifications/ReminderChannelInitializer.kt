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

import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import com.debugyu.kongi.core.domain.AppInitializer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** The notification channel every reminder is posted in. */
internal const val REMINDER_CHANNEL_ID = "reminders"

/**
 * Makes the reminder channel at every start, before any reminder can be posted. Making a channel
 * that exists keeps the user's choices for it and only renames it, so a changed language reaches
 * the system settings too.
 */
internal class ReminderChannelInitializer @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AppInitializer {

    override fun initialize() {
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(
                REMINDER_CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_DEFAULT,
            )
                .setName(context.getString(R.string.notifications_channel_reminders))
                .setDescription(
                    context.getString(R.string.notifications_channel_reminders_description),
                )
                .build(),
        )
    }
}

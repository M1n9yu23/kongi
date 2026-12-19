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

/**
 * Shows reminders in the notification shade, one per id.
 *
 * Every reminder opens the app when tapped. On the lock screen it shows only that a reminder came,
 * since its [title] is the user's own words.
 */
interface ReminderNotifier {

    /**
     * Whether a reminder shown now would appear. False while the user has not allowed the app's
     * notifications or has turned them off in the system settings.
     */
    fun canNotify(): Boolean

    /** Shows a reminder titled [title], replacing the one with [id] if it is still showing. */
    fun show(id: Long, title: String)

    /** Removes the reminder with [id] from the shade, if it is showing. */
    fun dismiss(id: Long)
}

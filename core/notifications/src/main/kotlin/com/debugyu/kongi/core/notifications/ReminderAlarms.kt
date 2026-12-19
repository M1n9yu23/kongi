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

import java.time.Instant

/**
 * Wakes the app at a set time so it can show a reminder, through [ReminderAlarmListener.onAlarm].
 *
 * Each alarm is named by an id the caller picks, and an id has at most one alarm. Alarms are
 * approximate: one goes off within a few minutes after its time, and while the device sleeps
 * undisturbed it may wait until the device next wakes. In return the app needs no permission to
 * set them. A reboot clears them all; the listener hears about it in
 * [ReminderAlarmListener.onAlarmsReset].
 */
interface ReminderAlarms {

    /** Sets the alarm named [id] to go off at [at], replacing any alarm it had. */
    fun set(id: Long, at: Instant)

    /** Removes the alarm named [id], if it has one. */
    fun cancel(id: Long)
}

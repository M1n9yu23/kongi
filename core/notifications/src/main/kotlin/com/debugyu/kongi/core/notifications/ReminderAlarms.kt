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
 * Each alarm is named by an id the caller picks, and an id has at most one alarm. An alarm is
 * approximate unless asked to be exact: it goes off within about ten minutes after its time, and
 * while the device sleeps undisturbed it may wait until the device next wakes. In return it needs
 * no permission. A reboot clears every alarm; the listener hears about it in
 * [ReminderAlarmListener.onAlarmsReset].
 */
interface ReminderAlarms {

    /**
     * Sets the alarm named [id] to go off at [at], replacing any alarm it had.
     *
     * An [exact] alarm goes off at that moment, even while the device sleeps. It needs the user to
     * allow exact alarms in the system settings; while they do not, or once they take it back, the
     * alarm is approximate like any other.
     */
    fun set(id: Long, at: Instant, exact: Boolean)

    /** Removes the alarm named [id], if it has one. */
    fun cancel(id: Long)

    /**
     * Returns the time the alarm named [id] was last set for, or null when it was never set or was
     * cancelled.
     *
     * The time outlives the alarm: it stays after the alarm goes off, and after a reboot or a
     * forced stop clears it. A caller that sets the following alarm whenever one goes off can
     * therefore tell from a time already past that the alarm has not come yet.
     */
    fun timeOf(id: Long): Instant?
}

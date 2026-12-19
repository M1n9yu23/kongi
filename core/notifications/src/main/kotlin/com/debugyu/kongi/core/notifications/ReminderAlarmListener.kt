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
 * What the app does when its alarms need it. The module that sets [ReminderAlarms] binds this.
 *
 * Both calls run in the application scope while a broadcast holds the process awake, so each must
 * finish within a few seconds.
 */
interface ReminderAlarmListener {

    /** The alarm named [id] went off. It does not repeat: set the next one from here. */
    suspend fun onAlarm(id: Long)

    /**
     * Every alarm may be gone or due at the wrong moment: the device restarted, its clock or time
     * zone changed, or the app was updated. Set them all again.
     */
    suspend fun onAlarmsReset()
}

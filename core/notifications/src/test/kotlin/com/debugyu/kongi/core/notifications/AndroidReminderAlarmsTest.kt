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
import android.content.Context
import android.content.Intent
import androidx.core.content.getSystemService
import androidx.test.core.app.ApplicationProvider
import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.single
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [AndroidReminderAlarmsTest.SDK])
internal class AndroidReminderAlarmsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val alarmManager = shadowOf(context.getSystemService<AlarmManager>())
    private val alarms = AndroidReminderAlarms(context)

    private val eight = Instant.parse("2026-12-14T08:00:00Z")

    @Test
    fun set_schedulesWakingWindowAtTheTime() {
        alarms.set(1, eight)

        val alarm = alarmManager.scheduledAlarms.single()
        assertThat(alarm.type).isEqualTo(AlarmManager.RTC_WAKEUP)
        assertThat(alarm.triggerAtMs).isEqualTo(eight.toEpochMilli())
        assertThat(alarm.windowLengthMs).isEqualTo(TEN_MINUTES)
    }

    @Test
    fun set_sameIdTwice_keepsOnlyTheLatest() {
        alarms.set(1, eight)
        alarms.set(1, eight.plusSeconds(60))

        assertThat(alarmManager.scheduledAlarms.map { it.triggerAtMs })
            .containsExactlyInAnyOrder(eight.plusSeconds(60).toEpochMilli())
    }

    @Test
    fun set_differentIds_keepsOnePerId() {
        alarms.set(1, eight)
        alarms.set(2, eight)

        assertThat(alarmManager.scheduledAlarms.map { AndroidReminderAlarms.idOf(it.intent()) })
            .containsExactlyInAnyOrder(1L, 2L)
    }

    @Test
    fun cancel_removesOnlyThatId() {
        alarms.set(1, eight)
        alarms.set(2, eight)

        alarms.cancel(1)

        assertThat(alarmManager.scheduledAlarms.map { AndroidReminderAlarms.idOf(it.intent()) })
            .containsExactlyInAnyOrder(2L)
    }

    @Test
    fun cancel_withoutAlarm_doesNothing() {
        alarms.cancel(1)

        assertThat(alarmManager.scheduledAlarms).isEmpty()
    }

    @Test
    fun idOf_otherIntent_isNull() {
        assertThat(AndroidReminderAlarms.idOf(Intent(Intent.ACTION_BOOT_COMPLETED))).isNull()
    }

    private fun org.robolectric.shadows.ShadowAlarmManager.ScheduledAlarm.intent(): Intent =
        shadowOf(operation).savedIntent

    internal companion object {
        const val SDK = 35
        const val TEN_MINUTES = 10 * 60 * 1_000L
    }
}

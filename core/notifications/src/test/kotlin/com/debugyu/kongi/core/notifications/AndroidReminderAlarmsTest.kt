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
import assertk.assertions.isTrue
import assertk.assertions.single
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager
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
        alarms.set(1, eight, exact = false)

        val alarm = alarmManager.scheduledAlarms.single()
        assertThat(alarm.type).isEqualTo(AlarmManager.RTC_WAKEUP)
        assertThat(alarm.triggerAtMs).isEqualTo(eight.toEpochMilli())
        assertThat(alarm.windowLengthMs).isEqualTo(TEN_MINUTES)
    }

    @Test
    fun set_sameIdTwice_keepsOnlyTheLatest() {
        alarms.set(1, eight, exact = false)
        alarms.set(1, eight.plusSeconds(60), exact = false)

        assertThat(alarmManager.scheduledAlarms.map { it.triggerAtMs })
            .containsExactlyInAnyOrder(eight.plusSeconds(60).toEpochMilli())
    }

    @Test
    fun set_differentIds_keepsOnePerId() {
        alarms.set(1, eight, exact = false)
        alarms.set(2, eight, exact = false)

        assertThat(alarmManager.scheduledAlarms.map { AndroidReminderAlarms.idOf(it.intent()) })
            .containsExactlyInAnyOrder(1L, 2L)
    }

    @Test
    fun cancel_removesOnlyThatId() {
        alarms.set(1, eight, exact = false)
        alarms.set(2, eight, exact = false)

        alarms.cancel(1)

        assertThat(alarmManager.scheduledAlarms.map { AndroidReminderAlarms.idOf(it.intent()) })
            .containsExactlyInAnyOrder(2L)
    }

    @Test
    fun setExact_allowed_isExactWithAWindowAMinuteBehind() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)

        alarms.set(1, eight, exact = true)

        assertThat(alarmManager.scheduledAlarms.map { it.triggerAtMs to it.windowLengthMs })
            .containsExactlyInAnyOrder(
                eight.toEpochMilli() to 0L,
                eight.plusSeconds(60).toEpochMilli() to TEN_MINUTES,
            )
        assertThat(alarmManager.scheduledAlarms.single { it.windowLengthMs == 0L }.isAllowWhileIdle)
            .isTrue()
    }

    @Test
    fun setExact_notAllowed_isAWindowAtTheTime() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)

        alarms.set(1, eight, exact = true)

        assertThat(alarmManager.scheduledAlarms.map { it.triggerAtMs to it.windowLengthMs })
            .containsExactlyInAnyOrder(eight.toEpochMilli() to TEN_MINUTES)
    }

    @Test
    fun set_noLongerExact_removesTheExactAlarm() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        alarms.set(1, eight, exact = true)

        alarms.set(1, eight, exact = false)

        assertThat(alarmManager.scheduledAlarms.map { it.triggerAtMs to it.windowLengthMs })
            .containsExactlyInAnyOrder(eight.toEpochMilli() to TEN_MINUTES)
    }

    @Test
    fun cancel_exact_removesTheWindowBehindItToo() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        alarms.set(1, eight, exact = true)

        alarms.cancel(1)

        assertThat(alarmManager.scheduledAlarms).isEmpty()
    }

    @Test
    fun cancel_withoutAlarm_doesNothing() {
        alarms.cancel(1)

        assertThat(alarmManager.scheduledAlarms).isEmpty()
    }

    @Test
    fun timeOf_isTheReminderTimeEvenInANewProcess() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        alarms.set(1, eight, exact = true)

        assertThat(AndroidReminderAlarms(context).timeOf(1)).isEqualTo(eight)
        assertThat(alarms.timeOf(2)).isNull()
    }

    @Test
    fun timeOf_cancelled_isNull() {
        alarms.set(1, eight, exact = false)

        alarms.cancel(1)

        assertThat(alarms.timeOf(1)).isNull()
    }

    @Test
    fun idOf_otherIntent_isNull() {
        assertThat(AndroidReminderAlarms.idOf(Intent(Intent.ACTION_BOOT_COMPLETED))).isNull()
    }

    private fun ShadowAlarmManager.ScheduledAlarm.intent(): Intent = shadowOf(operation).savedIntent

    internal companion object {
        const val SDK = 35
        const val TEN_MINUTES = 10 * 60 * 1_000L
    }
}

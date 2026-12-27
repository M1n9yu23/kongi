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

package com.debugyu.kongi.data.habit

import assertk.assertThat
import assertk.assertions.containsOnly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.notifications.ReminderAlarms
import com.debugyu.kongi.core.notifications.ReminderNotifier
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

internal class HabitRemindersTest {

    private val seoul = ZoneId.of("Asia/Seoul")

    /** Thursday 2026-12-10, 07:00 in Seoul. */
    private val clock = FakeAppClock(Instant.parse("2026-12-09T22:00:00Z"), seoul)
    private val today = LocalDate.of(2026, 12, 10)
    private val alarms = FakeReminderAlarms()
    private val notifier = FakeReminderNotifier()
    private val settings = FakeSettingsRepository()

    private val water = habit(1, reminderTimes = listOf(LocalTime.of(8, 0)))
    private val read = habit(2, reminderTimes = listOf(LocalTime.of(21, 30)))
    private val noReminder = habit(3, reminderTimes = emptyList())

    private fun habit(id: Long, reminderTimes: List<LocalTime>, archived: Boolean = false) = Habit(
        id = HabitId(id),
        name = "Habit $id",
        icon = HabitIcon.BAMBOO,
        schedule = Schedule.Daily,
        dailyTarget = 1,
        reminderTimes = reminderTimes,
        archived = archived,
        createdOn = today.minusDays(30),
    )

    private fun seoulInstant(date: LocalDate, hour: Int, minute: Int = 0): Instant =
        date.atTime(hour, minute).atZone(seoul).toInstant()

    /**
     * The reminders under test, whose initializer follows the switch in the test's background
     * scope. Tests that start it run on an unconfined dispatcher, so each change of the switch is
     * followed before the next line, and a failure that escapes fails the test.
     */
    private fun TestScope.reminders(
        habits: HabitRepository = FakeHabitRepository(listOf(water, read, noReminder)),
    ) = HabitReminders(habits, settings, alarms, notifier, clock, backgroundScope)

    @Test
    fun initialize_remindersOn_setsEveryHabitsNextReminder() = runTest(UnconfinedTestDispatcher()) {
        reminders().initialize()

        assertThat(alarms.set).isEqualTo(
            mapOf(1L to seoulInstant(today, 8), 2L to seoulInstant(today, 21, 30)),
        )
    }

    @Test
    fun initialize_remindersOff_setsNothing() = runTest(UnconfinedTestDispatcher()) {
        settings.settings.value = AppSettings(remindersEnabled = false)

        reminders().initialize()

        assertThat(alarms.set).isEmpty()
    }

    @Test
    fun initialize_betweenAReminderTimeAndItsAlarm_keepsThatReminder() =
        runTest(UnconfinedTestDispatcher()) {
            alarms.set[1L] = seoulInstant(today, 8)
            clock.instant = seoulInstant(today, 8, minute = 3)

            reminders().initialize()

            assertThat(alarms.set.getValue(1L)).isEqualTo(seoulInstant(today, 8))
        }

    @Test
    fun initialize_afterTheReminderCame_doesNotRepeatIt() = runTest(UnconfinedTestDispatcher()) {
        clock.instant = seoulInstant(today, 8, minute = 3)
        reminders().onAlarm(1)

        reminders().initialize()

        assertThat(alarms.set.getValue(1L)).isEqualTo(seoulInstant(today.plusDays(1), 8))
    }

    @Test
    fun initialize_yesterdaysReminderNeverCame_setsTheNext() = runTest(UnconfinedTestDispatcher()) {
        alarms.set[1L] = seoulInstant(today.minusDays(1), 8)
        clock.instant = seoulInstant(today, 9)

        reminders().initialize()

        assertThat(alarms.set.getValue(1L)).isEqualTo(seoulInstant(today.plusDays(1), 8))
    }

    @Test
    fun switchingOff_removesEveryAlarmAndShownReminder() = runTest(UnconfinedTestDispatcher()) {
        reminders().initialize()
        notifier.shown[1L] = "Habit 1"

        settings.setRemindersEnabled(false)

        assertThat(alarms.set).isEmpty()
        assertThat(notifier.shown).isEmpty()
    }

    @Test
    fun switchingBackOn_setsEveryAlarmAgain() = runTest(UnconfinedTestDispatcher()) {
        reminders().initialize()
        settings.setRemindersEnabled(false)

        settings.setRemindersEnabled(true)

        assertThat(alarms.set.keys).containsOnly(1L, 2L)
    }

    @Test
    fun initialize_unreadableHabits_doesNotCrash() = runTest(UnconfinedTestDispatcher()) {
        val broken = object : HabitRepository by FakeHabitRepository() {
            override fun observeHabits(): Flow<List<Habit>> =
                flow { throw IllegalStateException("habit.db cannot open") }
        }

        reminders(habits = broken).initialize()

        assertThat(alarms.set).isEmpty()
    }

    @Test
    fun schedule_setsTheNextReminder() = runTest {
        reminders().schedule(read)

        assertThat(alarms.set).isEqualTo(mapOf(2L to seoulInstant(today, 21, 30)))
    }

    @Test
    fun schedule_whileAReminderWaits_keepsItOnlyIfStillAskedFor() = runTest {
        alarms.set[1L] = seoulInstant(today, 8)
        clock.instant = seoulInstant(today, 8, minute = 3)

        reminders().schedule(water.copy(name = "Water"))
        assertThat(alarms.set.getValue(1L)).isEqualTo(seoulInstant(today, 8))

        reminders().schedule(water.copy(reminderTimes = listOf(LocalTime.of(9, 0))))
        assertThat(alarms.set.getValue(1L)).isEqualTo(seoulInstant(today, 9))
    }

    @Test
    fun schedule_archived_removesTheAlarm() = runTest {
        val reminders = reminders()
        reminders.schedule(water)

        reminders.schedule(water.copy(archived = true))

        assertThat(alarms.set).isEmpty()
    }

    @Test
    fun schedule_remindersOff_setsNothing() = runTest {
        settings.settings.value = AppSettings(remindersEnabled = false)

        reminders().schedule(water)

        assertThat(alarms.set).isEmpty()
    }

    @Test
    fun cancel_removesTheAlarmAndTheShownReminder() = runTest {
        val reminders = reminders()
        reminders.schedule(water)
        notifier.shown[1L] = "Habit 1"

        reminders.cancel(water.id)

        assertThat(alarms.set).isEmpty()
        assertThat(notifier.shown).isEmpty()
    }

    @Test
    fun onAlarm_dueAndNotFilled_showsAndSetsTomorrows() = runTest {
        clock.instant = seoulInstant(today, 8)

        reminders().onAlarm(1)

        assertThat(notifier.shown).isEqualTo(mapOf(1L to "Habit 1"))
        assertThat(alarms.set).isEqualTo(mapOf(1L to seoulInstant(today.plusDays(1), 8)))
    }

    @Test
    fun onAlarm_anotherTimeStillAheadToday_setsThatOne() = runTest {
        clock.instant = seoulInstant(today, 8)
        val twice = water.copy(reminderTimes = listOf(LocalTime.of(8, 0), LocalTime.of(12, 1)))

        reminders(habits = FakeHabitRepository(listOf(twice))).onAlarm(1)

        assertThat(notifier.shown.keys).containsOnly(1L)
        assertThat(alarms.set).isEqualTo(mapOf(1L to seoulInstant(today, 12, 1)))
    }

    @Test
    fun exactReminders_turnedOnAndOff_setsEveryAlarmAgain() = runTest(UnconfinedTestDispatcher()) {
        reminders().initialize()
        assertThat(alarms.exact).isEmpty()

        settings.setExactReminders(true)
        assertThat(alarms.exact).containsOnly(1L, 2L)

        settings.setExactReminders(false)
        assertThat(alarms.exact).isEmpty()
    }

    @Test
    fun exactReminders_applyToSavedHabitsAndFollowingAlarms() = runTest {
        settings.settings.value = AppSettings(exactReminders = true)
        val reminders = reminders()

        reminders.schedule(read)
        reminders.onAlarm(1)

        assertThat(alarms.exact).containsOnly(1L, 2L)
    }

    @Test
    fun onAlarm_alreadyFilledToday_staysQuietButSetsTomorrows() = runTest {
        clock.instant = seoulInstant(today, 8)
        val habits = FakeHabitRepository(
            listOf(water),
            listOf(CheckIn(water.id, today, count = 1, target = 1)),
        )

        reminders(habits = habits).onAlarm(1)

        assertThat(notifier.shown).isEmpty()
        assertThat(alarms.set.keys).containsOnly(1L)
    }

    @Test
    fun onAlarm_partlyDone_stillShows() = runTest {
        clock.instant = seoulInstant(today, 8)
        val habits = FakeHabitRepository(
            listOf(water.copy(dailyTarget = 3)),
            listOf(CheckIn(water.id, today, count = 1, target = 3)),
        )

        reminders(habits = habits).onAlarm(1)

        assertThat(notifier.shown.keys).containsOnly(1L)
    }

    @Test
    fun onAlarm_notDueToday_staysQuietAndSetsTheNextDueDay() = runTest {
        // A Monday-only habit whose alarm went off on Thursday, say after its days were edited.
        clock.instant = seoulInstant(today, 8)
        val monday = water.copy(schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY)))

        reminders(habits = FakeHabitRepository(listOf(monday))).onAlarm(1)

        assertThat(notifier.shown).isEmpty()
        assertThat(alarms.set).isEqualTo(mapOf(1L to seoulInstant(today.plusDays(4), 8)))
    }

    @Test
    fun onAlarm_deletedHabit_doesNothing() = runTest {
        reminders(habits = FakeHabitRepository(emptyList())).onAlarm(1)

        assertThat(notifier.shown).isEmpty()
        assertThat(alarms.set).isEmpty()
    }

    @Test
    fun onAlarm_remindersOff_doesNothing() = runTest {
        settings.settings.value = AppSettings(remindersEnabled = false)

        reminders().onAlarm(1)

        assertThat(notifier.shown).isEmpty()
        assertThat(alarms.set).isEmpty()
    }

    @Test
    fun onAlarmsReset_afterTimeZoneChange_setsTheSameLocalTimeInTheNewZone() = runTest {
        val reminders = reminders()
        reminders.schedule(water)
        val newYork = ZoneId.of("America/New_York")
        clock.zone = newYork
        clock.instant = today.atTime(6, 0).atZone(newYork).toInstant()

        reminders.onAlarmsReset()

        assertThat(
            alarms.set.getValue(1L),
        ).isEqualTo(today.atTime(8, 0).atZone(newYork).toInstant())
    }

    @Test
    fun onAlarmsReset_remindersOff_setsNothing() = runTest {
        settings.settings.update { it.copy(remindersEnabled = false) }

        reminders().onAlarmsReset()

        assertThat(alarms.set).isEmpty()
    }

    private class FakeReminderAlarms : ReminderAlarms {
        val set = mutableMapOf<Long, Instant>()
        val exact = mutableSetOf<Long>()

        override fun set(id: Long, at: Instant, exact: Boolean) {
            set[id] = at
            if (exact) this.exact += id else this.exact -= id
        }

        override fun cancel(id: Long) {
            set.remove(id)
            exact.remove(id)
        }

        override fun timeOf(id: Long): Instant? = set[id]
    }

    private class FakeReminderNotifier : ReminderNotifier {
        val shown = mutableMapOf<Long, String>()

        override fun canNotify(): Boolean = true

        override fun show(id: Long, title: String) {
            shown[id] = title
        }

        override fun dismiss(id: Long) {
            shown.remove(id)
        }
    }

    /** The week began on Sunday 2026-12-06. */
    @Test
    fun onAlarm_timesPerWeek_staysQuietOnceTheWeekIsDone() = runTest {
        clock.instant = seoulInstant(today, 8)
        val twice = water.copy(schedule = Schedule.TimesPerWeek(2))
        val lastWeek = CheckIn(water.id, today.minusDays(5), count = 1, target = 1)
        val days = listOf(today.minusDays(4), today.minusDays(1)).map { lastWeek.copy(date = it) }

        reminders(FakeHabitRepository(listOf(twice), days.take(1) + lastWeek)).onAlarm(1)
        assertThat(notifier.shown.keys).containsOnly(1L)
        notifier.shown.clear()

        reminders(FakeHabitRepository(listOf(twice), days)).onAlarm(1)
        assertThat(notifier.shown).isEmpty()
        assertThat(alarms.set).isEqualTo(mapOf(1L to seoulInstant(today.plusDays(1), 8)))
    }
}

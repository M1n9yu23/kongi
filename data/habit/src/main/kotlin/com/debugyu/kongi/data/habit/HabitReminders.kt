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

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.notifications.ReminderAlarmListener
import com.debugyu.kongi.core.notifications.ReminderAlarms
import com.debugyu.kongi.core.notifications.ReminderNotifier
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.filledDaysByHabit
import com.debugyu.kongi.domain.habit.model.startOfWeek
import com.debugyu.kongi.domain.habit.repository.HabitReminderScheduler
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Delivers every habit's reminders: one alarm per habit at the next of its reminder times, which
 * shows the reminder and sets the following one. A habit's newer reminder replaces an older one
 * still showing.
 *
 * Each alarm is named by the habit's id. It goes off only once, so the next one is worked out again
 * from the stored habit when it does, and a habit edited, archived or deleted meanwhile gets the
 * reminder it has now. A reminder is skipped on a day the habit is already filled, and in a week
 * that already has all the days a habit done some times a week asks for.
 *
 * The settings' reminder switch and the choice of exact reminders are followed for as long as the
 * process lives, from their first values at start: with reminders on, which is also every start,
 * every alarm is set again from the stored habits; switched off, every alarm is removed and every
 * reminder showing is taken away.
 * That start also brings back alarms lost while the app was stopped. Alarms are set even while
 * notifications are not allowed, so allowing them later needs nothing else.
 *
 * An alarm may go off minutes after its time, and anything can start the app in between: the user,
 * the watch, a widget. Setting alarms again therefore keeps a reminder of today that is past its
 * time but has not come, rather than moving on to the next one.
 */
@Singleton
internal class HabitReminders @Inject constructor(
    private val habits: HabitRepository,
    private val settings: SettingsRepository,
    private val alarms: ReminderAlarms,
    private val notifier: ReminderNotifier,
    private val clock: AppClock,
    @param:ApplicationScope private val scope: CoroutineScope,
) : HabitReminderScheduler,
    ReminderAlarmListener,
    AppInitializer {

    /** Keeps a full reschedule from setting a habit's alarm from data older than a save's. */
    private val mutex = Mutex()

    override fun initialize() {
        scope.launch {
            settings.observeSettings()
                .distinctUntilChangedBy { it.remindersEnabled to it.exactReminders }
                .collect { settings ->
                    logFailure { if (settings.remindersEnabled) setAll() else cancelAll() }
                }
        }
    }

    override suspend fun schedule(habit: Habit) = mutex.withLock {
        val settings = currentSettings()
        if (settings.remindersEnabled) {
            setWaitingOrNext(habit, settings.exactReminders)
        } else {
            alarms.cancel(habit.id.value)
        }
    }

    override suspend fun cancel(habitId: HabitId) = mutex.withLock {
        alarms.cancel(habitId.value)
        notifier.dismiss(habitId.value)
    }

    override suspend fun onAlarm(id: Long) = mutex.withLock {
        val habit = habits.observeHabit(HabitId(id)).first()
        val settings = currentSettings()
        when {
            habit == null -> Timber.i("지운 습관의 알람이라 넘어가요 (habitId=%d)", id)

            !settings.remindersEnabled -> Timber.i("리마인더가 꺼져 있어 넘어가요 (habitId=%d)", id)

            else -> {
                if (isOwedToday(habit)) {
                    notifier.show(id, habit.name)
                    Timber.i("리마인더를 보냈어요 (habitId=%d)", id)
                }
                setNext(habit, settings.exactReminders)
            }
        }
    }

    override suspend fun onAlarmsReset() {
        if (currentSettings().remindersEnabled) setAll()
    }

    private suspend fun setAll() = mutex.withLock {
        val all = habits.observeHabits().first()
        val exact = currentSettings().exactReminders
        all.forEach { setWaitingOrNext(it, exact) }
        Timber.i("리마인더 알람을 모두 다시 맞췄어요 (습관 %d개)", all.size)
    }

    private suspend fun cancelAll() = mutex.withLock {
        habits.observeHabits().first().forEach { habit ->
            alarms.cancel(habit.id.value)
            notifier.dismiss(habit.id.value)
        }
        Timber.i("리마인더를 모두 껐어요")
    }

    private fun setWaitingOrNext(habit: Habit, exact: Boolean) {
        val waiting = waitingReminder(habit)
        if (waiting == null) setNext(habit, exact) else alarms.set(habit.id.value, waiting, exact)
    }

    /**
     * Returns the time of the habit's reminder that is due today but has not come yet, or null when
     * there is none or the habit no longer asks for it. [onAlarm] always sets a later alarm, so an
     * alarm still set for a time in the past has not gone off.
     */
    private fun waitingReminder(habit: Habit): Instant? {
        val alarm = alarms.timeOf(habit.id.value) ?: return null
        val time = alarm.atZone(clock.zone()).toLocalDateTime()
        val now = clock.localNow()
        val isPastToday = time.toLocalDate() == now.toLocalDate() && !time.isAfter(now)
        val isAskedFor = habit.nextReminderAfter(time.minusNanos(1)) == time
        return alarm.takeIf { isPastToday && isAskedFor }
    }

    private fun setNext(habit: Habit, exact: Boolean) {
        val next = habit.nextReminderAfter(clock.localNow())
        if (next == null) {
            alarms.cancel(habit.id.value)
        } else {
            alarms.set(habit.id.value, next.atZone(clock.zone()).toInstant(), exact)
        }
    }

    /**
     * Whether the habit is due today with the day and its week not yet filled, so a reminder helps.
     */
    private suspend fun isOwedToday(habit: Habit): Boolean {
        val today = clock.today()
        if (habit.reminderTimes.isEmpty() || !habit.isDueOn(today)) return false
        val firstDayOfWeek = clock.firstDayOfWeek()
        val filledDays = habits.observeCheckIns(today.startOfWeek(firstDayOfWeek), today).first()
            .filledDaysByHabit()[habit.id]
            .orEmpty()
        val isWeekDone = habit.weekProgressOn(today, filledDays, firstDayOfWeek)?.isDone == true
        return today !in filledDays && !isWeekDone
    }

    private suspend fun currentSettings(): AppSettings = settings.observeSettings().first()

    /**
     * Logs a failure, such as `habit.db` refusing to open, instead of letting it reach the
     * application scope, where it would crash the app on every start. The next change of the
     * switch, alarm or start tries again.
     */
    private suspend fun logFailure(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "리마인더 알람을 맞추지 못했어요")
        }
    }
}

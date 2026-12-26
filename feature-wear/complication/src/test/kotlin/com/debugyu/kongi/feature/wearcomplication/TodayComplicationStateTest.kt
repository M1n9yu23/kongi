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

package com.debugyu.kongi.feature.wearcomplication

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchDayTimeline
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchHour
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.model.WatchWeek
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

internal class TodayComplicationStateTest {

    @Test
    fun notReceived_hasNoCount() {
        assertThat(WatchDay.NotReceived.toTodayComplicationState())
            .isEqualTo(TodayComplicationState.NotReceived)
    }

    @Test
    fun currentWithoutKongi_isNotAdopted() {
        val day = WatchDay.Current(WatchToday(TODAY, kongi = null, habits = listOf(habit(1, 0, 1))))

        assertThat(day.toTodayComplicationState()).isEqualTo(TodayComplicationState.NotAdopted)
    }

    @Test
    fun outdated_hasNoCount() {
        val day = WatchDay.Outdated(kongi = KONGI, watchDate = TODAY.plusDays(1))

        assertThat(day.toTodayComplicationState()).isEqualTo(TodayComplicationState.Outdated)
    }

    @Test
    fun currentWithNothingDue_isNothingDue() {
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits = emptyList()))

        assertThat(day.toTodayComplicationState()).isEqualTo(TodayComplicationState.NothingDue)
    }

    @Test
    fun current_countsFilledHabitsNotCompletions() {
        // Three completions in all, but only the first habit has reached its target.
        val habits = listOf(habit(1, count = 1, target = 1), habit(2, count = 2, target = 3))
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits))

        val state = day.toTodayComplicationState()

        assertThat(state).isInstanceOf<TodayComplicationState.Progress>().given { progress ->
            assertThat(progress.filled).isEqualTo(1)
            assertThat(progress.due).isEqualTo(2)
        }
    }

    @Test
    fun current_countsOnlyTheHabitsTodayAsksFor() {
        val habits = listOf(habit(1, count = 1, target = 1), habit(2, 0, 1).copy(week = FREE))
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits))

        val state = day.toTodayComplicationState()

        assertThat(state).isInstanceOf<TodayComplicationState.Progress>().given { progress ->
            assertThat(progress.filled).isEqualTo(1)
            assertThat(progress.due).isEqualTo(1)
        }
    }

    @Test
    fun currentWithOnlyHabitsThatCanWait_isFree() {
        val habits = listOf(habit(1, count = 0, target = 1).copy(week = FREE))
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits))

        assertThat(day.toTodayComplicationState()).isEqualTo(TodayComplicationState.Free)
    }

    @Test
    fun timeline_countToday_turnsOutdatedAtMidnightAndNotAtBedtime() {
        val today = WatchToday(TODAY, KONGI, listOf(habit(1, 0, 1)))
        val asleep = today.copy(kongi = KONGI.copy(mood = KongiMood.Asleep))
        val timeline = timeline(
            WatchDay.Current(today),
            WatchDay.Current(asleep),
            WatchDay.Outdated(KONGI, TODAY.plusDays(1)),
        )

        val changes = timeline.changes { it.day.toTodayComplicationState() }

        assertThat(changes.map { it.start }).containsExactly(START, timeline.hours.last().start)
        assertThat(changes.last().value).isEqualTo(TodayComplicationState.Outdated)
    }

    @Test
    fun timeline_alreadyOutdated_hasNothingNewAtMidnight() {
        val timeline = timeline(
            WatchDay.Outdated(KONGI, TODAY),
            WatchDay.Outdated(KONGI, TODAY.plusDays(1)),
        )

        assertThat(timeline.changes { it.day.toTodayComplicationState() }).hasSize(1)
    }

    /** One day after another, an hour apart. */
    private fun timeline(vararg days: WatchDay) = WatchDayTimeline(
        days.mapIndexed { index, day ->
            WatchHour(
                start = START.plus(Duration.ofHours(index.toLong())),
                dateTime = TODAY.atTime(LocalTime.NOON).plusHours(index.toLong()),
                day = day,
            )
        },
    )

    private fun habit(id: Long, count: Int, target: Int) = WatchHabit(
        id = HabitId(id),
        name = "Habit $id",
        icon = HabitIcon.BAMBOO,
        count = count,
        target = target,
    )

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 13)
        val START: Instant = Instant.parse("2026-12-13T03:00:00Z")
        val KONGI = WatchKongi(name = "Kongi", stage = KongiStage.Baby, mood = KongiMood.Calm)
        val FREE = WatchWeek(filledBefore = 1, target = 3, isNeeded = false)
    }
}

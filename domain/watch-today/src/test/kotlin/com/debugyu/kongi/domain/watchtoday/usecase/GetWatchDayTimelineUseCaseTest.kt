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

package com.debugyu.kongi.domain.watchtoday.usecase

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.TimedChange
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchDayTimeline
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.repository.FakeWatchTodayRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal class GetWatchDayTimelineUseCaseTest {

    private val today = LocalDate.of(2026, 12, 13)
    private val tomorrow = today.plusDays(1)

    // Noon in Seoul; the next midnight there is 15:00 UTC.
    private val clock = FakeAppClock(Instant.parse("2026-12-13T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val midnight = Instant.parse("2026-12-13T15:00:00Z")
    private val kongi = WatchKongi(name = "콩이", stage = KongiStage.Baby, mood = KongiMood.Calm)
    private val sleeping = kongi.copy(mood = KongiMood.Asleep)
    private val list = WatchToday(
        date = today,
        kongi = kongi,
        habits = listOf(
            WatchHabit(HabitId(1), "물 마시기", HabitIcon.WATER, count = 0, target = 1),
        ),
    )
    private val repository = FakeWatchTodayRepository()
    private val getTimeline = GetWatchDayTimelineUseCase(
        repository,
        clock,
    )

    @Test
    fun invoke_listForToday_sleepsAtBedtimeAndIsOutdatedFromMidnight() = runTest {
        repository.today.value = list

        val timeline = getTimeline()

        assertThat(timeline.changes { it.day }).containsExactly(
            TimedChange(clock.instant, WatchDay.Current(list)),
            TimedChange(
                Instant.parse("2026-12-13T14:00:00Z"),
                WatchDay.Current(list.copy(kongi = sleeping)),
            ),
            TimedChange(midnight, WatchDay.Outdated(kongi = sleeping, watchDate = tomorrow)),
        )
        assertThat(timeline.hours.last().start).isEqualTo(midnight)
    }

    @Test
    fun invoke_betweenHours_hasNowThenEveryFullHour() = runTest {
        // 21:30 in Seoul.
        clock.instant = Instant.parse("2026-12-13T12:30:00Z")

        assertThat(getTimeline().hours.map { it.dateTime.toString() }).containsExactly(
            "2026-12-13T21:30",
            "2026-12-13T22:00",
            "2026-12-13T23:00",
            "2026-12-14T00:00",
        )
    }

    @Test
    fun invoke_beforeWakeUp_wakesInTheMoodTheOlderPhoneSent() = runTest {
        // 05:00 in Seoul.
        clock.instant = Instant.parse("2026-12-12T20:00:00Z")
        repository.today.value = list.copy(kongi = kongi.copy(mood = KongiMood.Cheerful))

        val moods = getTimeline().changes { (it.day as? WatchDay.Current)?.today?.kongi?.mood }

        assertThat(moods.take(2)).containsExactly(
            TimedChange(clock.instant, KongiMood.Asleep),
            TimedChange(Instant.parse("2026-12-12T21:00:00Z"), KongiMood.Cheerful),
        )
    }

    @Test
    fun invoke_listForTomorrow_countsFromMidnight() = runTest {
        // The phone is in a time zone where the next day has begun.
        repository.today.value = list.copy(date = tomorrow)

        val timeline = getTimeline()

        assertThat(timeline.hours.first().day)
            .isEqualTo(WatchDay.Outdated(kongi = kongi, watchDate = today))
        assertThat(timeline.nextDay)
            .isEqualTo(WatchDay.Current(list.copy(date = tomorrow, kongi = sleeping)))
    }

    @Test
    fun invoke_noKongiYet_isOutdatedWithoutKongiFromMidnight() = runTest {
        repository.today.value = list.copy(kongi = null)

        assertThat(getTimeline().nextDay)
            .isEqualTo(WatchDay.Outdated(kongi = null, watchDate = tomorrow))
    }

    @Test
    fun invoke_listFromYesterday_staysOutdatedAndAsksForToday() = runTest {
        repository.today.value = list.copy(date = today.minusDays(1))

        val timeline = getTimeline()

        assertThat(
            timeline.hours.first().day,
        ).isEqualTo(WatchDay.Outdated(kongi = kongi, watchDate = today))
        assertThat(timeline.nextDay)
            .isEqualTo(WatchDay.Outdated(kongi = sleeping, watchDate = tomorrow))
        assertThat(repository.refreshRequests).isEqualTo(1)
    }

    @Test
    fun invoke_nothingFromPhone_staysNotReceived() = runTest {
        val timeline = getTimeline()

        assertThat(timeline.hours.first().day).isEqualTo(WatchDay.NotReceived)
        assertThat(timeline.nextDay).isEqualTo(WatchDay.NotReceived)
    }

    @Test
    fun invoke_springForwardSkipsMidnight_nextDayStartsAtFirstValidTime() = runTest {
        // Santiago moves its clocks from 00:00 to 01:00 on 2026-09-06, so that day starts at 01:00.
        clock.zone = ZoneId.of("America/Santiago")
        clock.instant = Instant.parse("2026-09-05T15:00:00Z")

        assertThat(
            getTimeline().hours.last().start,
        ).isEqualTo(Instant.parse("2026-09-06T04:00:00Z"))
    }

    @Test
    fun invoke_clocksGoBack_hasTheRepeatedHourTwice() = runTest {
        // New York moves its clocks from 02:00 back to 01:00 on 2026-11-01.
        clock.zone = ZoneId.of("America/New_York")
        clock.instant = Instant.parse("2026-11-01T04:00:00Z")

        val hours = getTimeline().hours

        assertThat(hours.map { it.dateTime.hour }.take(4)).containsExactly(0, 1, 1, 2)
        assertThat(hours.map { it.start }).isEqualTo(hours.map { it.start }.distinct().sorted())
    }

    private val WatchDayTimeline.nextDay: WatchDay get() = hours.last().day
}

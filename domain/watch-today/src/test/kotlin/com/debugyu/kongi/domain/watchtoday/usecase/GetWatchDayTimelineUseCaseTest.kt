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
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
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
        ObserveWatchDayUseCase(repository, clock, FakeClockTicks()),
        clock,
    )

    @Test
    fun invoke_listForToday_isOutdatedFromMidnight() = runTest {
        repository.today.value = list

        assertThat(getTimeline()).isEqualTo(
            WatchDayTimeline(
                now = WatchDay.Current(list),
                nextDayStart = midnight,
                nextDay = WatchDay.Outdated(kongi = sleeping, watchDate = tomorrow),
            ),
        )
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

        assertThat(timeline.now).isEqualTo(WatchDay.Outdated(kongi = kongi, watchDate = today))
        assertThat(timeline.nextDay)
            .isEqualTo(WatchDay.Outdated(kongi = sleeping, watchDate = tomorrow))
        assertThat(repository.refreshRequests).isEqualTo(1)
    }

    @Test
    fun invoke_nothingFromPhone_staysNotReceived() = runTest {
        val timeline = getTimeline()

        assertThat(timeline.now).isEqualTo(WatchDay.NotReceived)
        assertThat(timeline.nextDay).isEqualTo(WatchDay.NotReceived)
    }

    @Test
    fun invoke_springForwardSkipsMidnight_nextDayStartsAtFirstValidTime() = runTest {
        // Santiago moves its clocks from 00:00 to 01:00 on 2026-09-06, so that day starts at 01:00.
        clock.zone = ZoneId.of("America/Santiago")
        clock.instant = Instant.parse("2026-09-05T15:00:00Z")

        assertThat(getTimeline().nextDayStart).isEqualTo(Instant.parse("2026-09-06T04:00:00Z"))
    }
}

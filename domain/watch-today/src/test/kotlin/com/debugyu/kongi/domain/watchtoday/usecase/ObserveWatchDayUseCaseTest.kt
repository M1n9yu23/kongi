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

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.repository.FakeWatchTodayRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal class ObserveWatchDayUseCaseTest {

    private val today = LocalDate.of(2026, 12, 13)

    // Noon in Seoul.
    private val clock = FakeAppClock(Instant.parse("2026-12-13T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val ticks = FakeClockTicks()
    private val kongi = WatchKongi(name = "콩이", stage = KongiStage.Baby, mood = KongiMood.Calm)
    private val water =
        WatchHabit(HabitId(1), "물 마시기", HabitIcon.WATER, count = 0, target = 1)
    private val list = WatchToday(
        date = today,
        kongi = kongi,
        habits = listOf(water),
    )
    private val repository = FakeWatchTodayRepository()
    private val observeWatchDay = ObserveWatchDayUseCase(repository, clock, ticks)

    @Test
    fun invoke_nothingFromPhone_emitsNotReceived() = runTest {
        observeWatchDay().test {
            assertThat(awaitItem()).isEqualTo(WatchDay.NotReceived)
        }
    }

    @Test
    fun invoke_listForWatchsToday_emitsCurrent() = runTest {
        repository.today.value = list

        observeWatchDay().test {
            assertThat(awaitItem()).isEqualTo(WatchDay.Current(list))
        }
        assertThat(repository.refreshRequests).isEqualTo(0)
    }

    @Test
    fun invoke_listFromYesterday_emitsOutdatedAndAsksForToday() = runTest {
        repository.today.value = list.copy(date = today.minusDays(1))

        observeWatchDay().test {
            assertThat(awaitItem()).isEqualTo(WatchDay.Outdated(kongi = kongi, watchDate = today))
        }
        assertThat(repository.refreshRequests).isEqualTo(1)
    }

    @Test
    fun invoke_watchPassesMidnight_listBecomesOutdated() = runTest {
        repository.today.value = list

        observeWatchDay().test {
            assertThat(awaitItem()).isEqualTo(WatchDay.Current(list))

            clock.instant = Instant.parse("2026-12-13T15:00:00Z")
            ticks.tick()

            val tomorrow = today.plusDays(1)
            assertThat(awaitItem()).isEqualTo(
                WatchDay.Outdated(
                    kongi = kongi.copy(mood = KongiMood.Asleep),
                    watchDate = tomorrow,
                ),
            )
            assertThat(repository.refreshRequests).isEqualTo(1)
        }
    }

    @Test
    fun invoke_phoneAnswersWithToday_listComesBack() = runTest {
        repository.today.value = list.copy(date = today.minusDays(1))

        observeWatchDay().test {
            assertThat(awaitItem()).isEqualTo(WatchDay.Outdated(kongi = kongi, watchDate = today))

            repository.today.value = list

            assertThat(awaitItem()).isEqualTo(WatchDay.Current(list))
        }
    }

    @Test
    fun invoke_tickWithinTheSameDay_emitsNothingNew() = runTest {
        repository.today.value = list

        observeWatchDay().test {
            awaitItem()

            clock.instant = Instant.parse("2026-12-13T04:00:00Z")
            ticks.tick()

            expectNoEvents()
        }
    }

    @Test
    fun invoke_watchPassesBedtimeAndWakeUp_followsItsOwnClock() = runTest {
        // Published at noon, and nothing since: the phone's app is not running.
        repository.today.value = list

        observeWatchDay().test {
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Calm)

            clock.instant = Instant.parse("2026-12-13T14:00:00Z")
            ticks.tick()
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Asleep)

            // Midnight: the list is another day's, and Kongi sleeps on.
            clock.instant = Instant.parse("2026-12-13T15:00:00Z")
            ticks.tick()
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Asleep)

            clock.instant = Instant.parse("2026-12-13T21:00:00Z")
            ticks.tick()
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Calm)
        }
    }

    @Test
    fun invoke_tapsBeforeThePhoneAnswers_changeTheMoodAtOnce() = runTest {
        repository.today.value = list.copy(
            kongi = kongi.copy(
                mood = KongiMood.Gloomy,
                recentDays = KongiCare(due = 4, filled = 1),
            ),
            habits = listOf(water, water.copy(id = HabitId(2))),
        )

        observeWatchDay().test {
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Gloomy)

            repository.checkIn(HabitId(1), today)
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Calm)

            repository.checkIn(HabitId(2), today)
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Sparkling)

            repository.undoCheckIn(HabitId(2), today)
            assertThat(awaitItem().mood).isEqualTo(KongiMood.Calm)
        }
    }

    private val WatchDay.mood: KongiMood?
        get() = when (this) {
            is WatchDay.Current -> this.today.kongi?.mood
            is WatchDay.Outdated -> kongi?.mood
            WatchDay.NotReceived -> null
        }
}

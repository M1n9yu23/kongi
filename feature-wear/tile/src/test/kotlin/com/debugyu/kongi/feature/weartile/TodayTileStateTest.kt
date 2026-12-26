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

package com.debugyu.kongi.feature.weartile

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.prop
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.TimedChange
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.repository.FakeWatchTodayRepository
import com.debugyu.kongi.domain.watchtoday.usecase.GetWatchDayTimelineUseCase
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

internal class TodayTileStateTest {

    @Test
    fun notReceived_hasNoKongi() {
        assertThat(
            WatchDay.NotReceived.toTodayTileState(NOON),
        ).isEqualTo(TodayTileState.NotReceived)
    }

    @Test
    fun currentWithoutKongi_isNotAdopted() {
        val day = WatchDay.Current(WatchToday(TODAY, kongi = null, habits = emptyList()))

        assertThat(day.toTodayTileState(NOON)).isEqualTo(TodayTileState.NotAdopted)
    }

    @Test
    fun outdated_keepsKongiInItsRoom() {
        val day = WatchDay.Outdated(kongi = KONGI, watchDate = TODAY.plusDays(1))

        assertThat(day.toTodayTileState(NOON)).isEqualTo(TodayTileState.Outdated(AT_NOON))
    }

    @Test
    fun outdatedWithoutKongi_hasNone() {
        val day = WatchDay.Outdated(kongi = null, watchDate = TODAY.plusDays(1))

        assertThat(day.toTodayTileState(NOON)).isEqualTo(TodayTileState.Outdated(kongi = null))
    }

    @Test
    fun current_showsKongiAndHowFarTodayHasCome() {
        val habits =
            listOf(habit(id = 1, count = 1, target = 1), habit(id = 2, count = 1, target = 2))
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits))

        val state = day.toTodayTileState(NOON)

        assertThat(state).isInstanceOf<TodayTileState.Ready>().given { ready ->
            assertThat(ready.kongi).isEqualTo(AT_NOON)
            assertThat(ready.progress).isNotNull().prop(WatchProgressUi::fraction).isEqualTo(0.5f)
        }
    }

    @Test
    fun currentWithNothingDue_hasNoProgress() {
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits = emptyList()))

        val state = day.toTodayTileState(NOON)

        assertThat(state).isInstanceOf<TodayTileState.Ready>().prop(TodayTileState.Ready::progress)
            .isNull()
    }

    @Test
    fun current_eveningHours_dimTheRoom() {
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits = emptyList()))

        val lights = listOf(6, 9, 17, 20).map { hour ->
            val state = day.toTodayTileState(TODAY.atTime(hour, 0))
            (state as TodayTileState.Ready).kongi.conditions.light
        }

        assertThat(lights)
            .containsExactly(SceneLight.Morning, SceneLight.Day, SceneLight.Dusk, SceneLight.Night)
    }

    @Test
    fun timeline_fromNoon_changesWithTheLightAtBedtimeAndAtMidnight() = runTest {
        val changes = timelineOf(WatchToday(TODAY, KONGI, listOf(habit(1, count = 0, target = 1))))

        assertThat(changes.map { LocalDateTime.ofInstant(it.start, ZONE).toString() })
            .containsExactly(
                "2026-12-13T12:00",
                "2026-12-13T17:00",
                "2026-12-13T20:00",
                "2026-12-13T23:00",
                "2026-12-14T00:00",
            )
        assertThat(changes.last().value).isInstanceOf<TodayTileState.Outdated>()
    }

    /** With the light kept as it is, only bedtime and midnight are left. */
    @Test
    fun timeline_houseKeptInOneTimeOfDay_hasNoChangesOfLight() = runTest {
        val kongi = KONGI.copy(ambience = Ambience.Default.copy(time = HouseTime.Day))
        val changes = timelineOf(WatchToday(TODAY, kongi, habits = emptyList()))

        assertThat(changes.map { LocalDateTime.ofInstant(it.start, ZONE).hour })
            .containsExactly(12, 23, 0)
    }

    @Test
    fun timeline_nothingFromPhone_neverChanges() = runTest {
        assertThat(timelineOf(today = null).map { it.value })
            .containsExactly(TodayTileState.NotReceived)
    }

    private suspend fun timelineOf(today: WatchToday?): List<TimedChange<TodayTileState>> {
        val repository = FakeWatchTodayRepository()
        repository.today.value = today
        val clock = FakeAppClock(NOON.atZone(ZONE).toInstant(), ZONE)
        return GetWatchDayTimelineUseCase(repository, clock)()
            .changes { it.day.toTodayTileState(it.dateTime) }
    }

    private fun habit(id: Long, count: Int, target: Int) = WatchHabit(
        id = HabitId(id),
        name = "Habit $id",
        icon = HabitIcon.BAMBOO,
        count = count,
        target = target,
    )

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 13)
        val NOON: LocalDateTime = TODAY.atTime(12, 0)
        val ZONE: ZoneId = ZoneId.of("Asia/Seoul")
        val KONGI = WatchKongi(name = "Kongi", stage = KongiStage.Baby, mood = KongiMood.Cheerful)
        val AT_NOON = TodayTileKongi(
            stage = KongiStage.Baby,
            mood = KongiMood.Cheerful,
            cabin = Cabin.Default,
            conditions = SceneConditions(SceneLight.Day),
        )
    }
}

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
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.prop
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchDayTimeline
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate

internal class TodayTileStateTest {

    @Test
    fun notReceived_hasNoKongi() {
        assertThat(WatchDay.NotReceived.toTodayTileState()).isEqualTo(TodayTileState.NotReceived)
    }

    @Test
    fun currentWithoutKongi_isNotAdopted() {
        val day = WatchDay.Current(WatchToday(TODAY, kongi = null, habits = emptyList()))

        assertThat(day.toTodayTileState()).isEqualTo(TodayTileState.NotAdopted)
    }

    @Test
    fun outdated_keepsOnlyTheStage() {
        val day = WatchDay.Outdated(kongi = KONGI, watchDate = TODAY.plusDays(1))

        assertThat(day.toTodayTileState()).isEqualTo(TodayTileState.Outdated(KongiStage.Baby))
    }

    @Test
    fun outdatedWithoutKongi_hasNoStage() {
        val day = WatchDay.Outdated(kongi = null, watchDate = TODAY.plusDays(1))

        assertThat(day.toTodayTileState()).isEqualTo(TodayTileState.Outdated(stage = null))
    }

    @Test
    fun current_showsKongiAndHowFarTodayHasCome() {
        val habits =
            listOf(habit(id = 1, count = 1, target = 1), habit(id = 2, count = 1, target = 2))
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits))

        val state = day.toTodayTileState()

        assertThat(state).isInstanceOf<TodayTileState.Ready>().given { ready ->
            assertThat(ready.stage).isEqualTo(KongiStage.Baby)
            assertThat(ready.mood).isEqualTo(KongiMood.Cheerful)
            assertThat(ready.progress).isNotNull().prop(WatchProgressUi::fraction).isEqualTo(0.5f)
        }
    }

    @Test
    fun currentWithNothingDue_hasNoProgress() {
        val day = WatchDay.Current(WatchToday(TODAY, KONGI, habits = emptyList()))

        val state = day.toTodayTileState()

        assertThat(state).isInstanceOf<TodayTileState.Ready>().prop(TodayTileState.Ready::progress)
            .isNull()
    }

    @Test
    fun timeline_readyToday_turnsOutdatedAtMidnight() {
        val today = WatchDay.Current(
            WatchToday(TODAY, KONGI, listOf(habit(1, count = 0, target = 1))),
        )
        val timeline = WatchDayTimeline(
            now = today,
            nextDayStart = MIDNIGHT,
            nextDay = WatchDay.Outdated(KONGI, TODAY.plusDays(1)),
        )

        val tile = timeline.toTodayTileTimeline()

        assertThat(tile.now).isInstanceOf<TodayTileState.Ready>()
        assertThat(tile.nextDayStart).isEqualTo(MIDNIGHT)
        assertThat(tile.nextDay).isEqualTo(TodayTileState.Outdated(KongiStage.Baby))
    }

    @Test
    fun timeline_alreadyOutdated_hasNothingNewAtMidnight() {
        val timeline = WatchDayTimeline(
            now = WatchDay.Outdated(KONGI, TODAY),
            nextDayStart = MIDNIGHT,
            nextDay = WatchDay.Outdated(KONGI, TODAY.plusDays(1)),
        )

        assertThat(timeline.toTodayTileTimeline().nextDay).isNull()
    }

    @Test
    fun timeline_nothingFromPhone_hasNothingNewAtMidnight() {
        val timeline = WatchDayTimeline(WatchDay.NotReceived, MIDNIGHT, WatchDay.NotReceived)

        assertThat(timeline.toTodayTileTimeline().nextDay).isNull()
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
        val MIDNIGHT: Instant = Instant.parse("2026-12-13T15:00:00Z")
        val KONGI = WatchKongi(name = "Kongi", stage = KongiStage.Baby, mood = KongiMood.Cheerful)
    }
}

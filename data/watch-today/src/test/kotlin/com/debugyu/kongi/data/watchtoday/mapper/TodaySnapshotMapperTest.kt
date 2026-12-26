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

package com.debugyu.kongi.data.watchtoday.mapper

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckActions
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestDto
import com.debugyu.kongi.data.watchsync.protocol.dto.HabitWeekDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiDto
import com.debugyu.kongi.data.watchsync.protocol.dto.RecentDaysDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodayHabitDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.jupiter.api.Test

internal class TodaySnapshotMapperTest {

    private val snapshot = TodaySnapshotDto(
        date = "2026-12-13",
        kongi = KongiDto(name = "콩이", stage = "Baby", mood = "Cheerful"),
        habits = listOf(
            TodayHabitDto(id = 1, name = "물 마시기", icon = "WATER", count = 0, target = 1),
        ),
    )

    @Test
    fun toWatchToday_namesFromANewerPhoneApp_fallBackInsteadOfFailing() {
        val newer = snapshot.copy(
            kongi = KongiDto(name = "콩이", stage = "Tree", mood = "Sparkly"),
            habits = listOf(snapshot.habits.single().copy(icon = "ROCKET")),
        )

        val today = newer.toWatchToday(pending = emptyList())

        assertThat(today?.kongi?.stage).isEqualTo(KongiStage.entries.last())
        assertThat(today?.kongi?.mood).isEqualTo(KongiMood.Calm)
        assertThat(today?.habits?.single()?.icon).isEqualTo(HabitIcon.BAMBOO)
    }

    @Test
    fun toWatchToday_tapNotConfirmedYet_countsTodayInTheWeek() {
        val week = HabitWeekDto(filledBefore = 1, target = 2, isNeeded = false)
        val weekly = snapshot.copy(habits = listOf(snapshot.habits.single().copy(week = week)))
        val tap = CheckRequestDto(
            id = "a1",
            habitId = 1,
            date = "2026-12-13",
            action = CheckActions.CHECK,
        )

        val before = weekly.toWatchToday(pending = emptyList())?.habits?.single()
        val after = weekly.toWatchToday(pending = listOf(tap))?.habits?.single()

        assertThat(before?.isExpected).isEqualTo(false)
        assertThat(before?.weekProgress).isEqualTo(WeekProgress(filledDays = 1, target = 2))
        assertThat(after?.isExpected).isEqualTo(true)
        assertThat(after?.weekProgress).isEqualTo(WeekProgress(filledDays = 2, target = 2))
    }

    @Test
    fun toWatchToday_habitFromAnOlderPhone_isExpectedEveryDay() {
        val habit = snapshot.toWatchToday(pending = emptyList())?.habits?.single()

        assertThat(habit?.isExpected).isEqualTo(true)
        assertThat(habit?.weekProgress).isNull()
    }

    @Test
    fun toWatchToday_recentDaysAndHapticsOff_keepsBoth() {
        val told = snapshot.copy(
            kongi = snapshot.kongi?.copy(recentDays = RecentDaysDto(due = 4, filled = 3)),
            hapticsEnabled = false,
        )

        val today = told.toWatchToday(pending = emptyList())

        assertThat(today?.kongi?.recentDays).isEqualTo(KongiCare(due = 4, filled = 3))
        assertThat(today?.hapticsEnabled).isEqualTo(false)
    }

    @Test
    fun toWatchToday_dateThatCannotBeRead_returnsNull() {
        assertThat(snapshot.copy(date = "today").toWatchToday(pending = emptyList())).isNull()
    }
}

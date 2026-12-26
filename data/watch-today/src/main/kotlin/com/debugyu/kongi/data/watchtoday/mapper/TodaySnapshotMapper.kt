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

import com.debugyu.kongi.data.watchsync.protocol.dto.CheckActions
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodayHabitDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.model.WatchWeek
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * The phone's list with [pending] taps counted on top, in the order they were made, or null when
 * its date cannot be read. Taps for another date than the list's are left out: they belong to a
 * day the list does not show.
 */
internal fun TodaySnapshotDto.toWatchToday(pending: List<CheckRequestDto>): WatchToday? {
    val listDate = try {
        LocalDate.parse(date)
    } catch (_: DateTimeParseException) {
        return null
    }
    val taps = pending.filter { it.date == date }
    return WatchToday(
        date = listDate,
        kongi = kongi?.toWatchKongi(),
        habits = habits.map { habit -> habit.toWatchHabit(taps.filter { it.habitId == habit.id }) },
        hapticsEnabled = hapticsEnabled,
    )
}

/**
 * The phone stops at the daily target and at zero, so the taps counted here stop there too: what
 * the watch shows is what the phone will store.
 */
private fun TodayHabitDto.toWatchHabit(taps: List<CheckRequestDto>): WatchHabit {
    val counted = taps.fold(count) { sum, tap ->
        when (tap.action) {
            CheckActions.CHECK -> minOf(sum + 1, target)
            CheckActions.UNDO -> maxOf(sum - 1, 0)
            else -> sum
        }
    }
    return WatchHabit(
        id = HabitId(id),
        name = name,
        // An icon added in a newer phone app shows as the bamboo stalk until the watch app catches up.
        icon = HabitIcon.entries.find { it.name == icon } ?: HabitIcon.BAMBOO,
        count = counted,
        target = target,
        week = week?.let { WatchWeek(it.filledBefore, it.target, it.isNeeded) },
    )
}

private fun KongiDto.toWatchKongi(): WatchKongi = WatchKongi(
    name = name,
    // Stages only grow, so one this app does not know yet is past the last one it does.
    stage = KongiStage.entries.find { it.name == stage } ?: KongiStage.entries.last(),
    mood = KongiMood.entries.find { it.name == mood } ?: KongiMood.Calm,
    recentDays = recentDays?.let { KongiCare(due = it.due, filled = it.filled) },
    leavesToNextStage = leavesToNextStage,
    cabin = home?.toCabin() ?: Cabin.Default,
    ambience = home?.air?.toAmbience() ?: Ambience.Default,
)

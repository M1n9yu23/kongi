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

package com.debugyu.kongi.data.watchsync.mapper

import com.debugyu.kongi.data.watchsync.protocol.dto.HabitWeekDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiDto
import com.debugyu.kongi.data.watchsync.protocol.dto.RecentDaysDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodayHabitDto
import com.debugyu.kongi.domain.habit.model.HabitProgress
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiGrowth
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.Pet

internal fun HabitProgress.toTodayHabitDto(): TodayHabitDto = TodayHabitDto(
    id = habit.id.value,
    name = habit.name,
    icon = habit.icon.name,
    count = count,
    target = habit.dailyTarget,
    week = week?.let { week ->
        HabitWeekDto(
            filledBefore = if (isFilled) week.filledDays - 1 else week.filledDays,
            target = week.target,
            isNeeded = isNeeded,
        )
    },
)

internal fun Pet.toKongiDto(
    growth: KongiGrowth,
    mood: KongiMood,
    recentDays: KongiCare,
    house: House,
): KongiDto = KongiDto(
    name = name,
    stage = growth.stage.name,
    mood = mood.name,
    recentDays = RecentDaysDto(due = recentDays.due, filled = recentDays.filled),
    leavesToNextStage = growth.bambooLeavesToNextStage,
    home = house.toKongiHomeDto(),
)

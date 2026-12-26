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

package com.debugyu.kongi.domain.postcard.model

import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.model.filledDaysByHabit
import com.debugyu.kongi.domain.habit.model.startOfWeek
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Decides which postcards are still to come and where each is from.
 *
 * Every week that is over and has a completion on it brings one, a week long ago too. A week without
 * any is passed over.
 */
internal object PostcardWriter {

    /** The parts a week's scheduled days are divided into to tell how full it was. */
    private const val PARTS = 3

    /** How many of [PARTS] have to be filled for the farthest places. */
    private const val PARTS_FOR_FAR = 2

    /**
     * Returns the postcards missing from [sent] as of [today], oldest first, none of them with a gift
     * yet.
     *
     * The day the week starts on can change with the device's language, so a week can overlap
     * postcards sent earlier. It brings a new one only if it has a completion on a day that none of
     * them is about.
     *
     * @param habits every habit, archived ones included.
     * @param checkIns their completions, in any order. Those since the current week began are ignored.
     */
    fun write(
        habits: List<Habit>,
        checkIns: List<CheckIn>,
        milestones: List<GrowthMilestone>,
        sent: List<Postcard>,
        firstDayOfWeek: DayOfWeek,
        today: LocalDate,
    ): List<Postcard> {
        val thisWeek = today.startOfWeek(firstDayOfWeek)
        val daysSent = sent.flatMapTo(mutableSetOf()) { it.days }
        val firstDays = checkIns
            .filter { it.count > 0 && it.date.isBefore(thisWeek) && it.date !in daysSent }
            .mapTo(sortedSetOf()) { it.date.startOfWeek(firstDayOfWeek) }
        if (firstDays.isEmpty()) return emptyList()

        val daysFilled = checkIns.filledDaysByHabit()
        val lastVisits = sent.groupBy { it.place }
            .mapValuesTo(mutableMapOf()) { (_, postcards) -> postcards.maxOf { it.firstDay } }

        return firstDays.map { firstDay ->
            val week = Week(firstDay, habits, daysFilled)
            val place = placeFor(week.reach, Season.of(week.lastDay), lastVisits)
            lastVisits.merge(place, firstDay) { a, b -> maxOf(a, b) }
            Postcard(
                firstDay = firstDay,
                place = place,
                stage = milestones.filter { !it.reachedOn.isAfter(week.lastDay) }
                    .maxOfOrNull { it.stage } ?: KongiStage.Newborn,
                keptHabits = week.keptHabits,
            )
        }
    }

    /**
     * Returns where Kongi has not been for the longest time, among the places at the distance [reach]
     * or one step nearer. Of those it has never been to, the farthest comes first.
     */
    private fun placeFor(
        reach: TravelDistance,
        season: Season,
        lastVisits: Map<PostcardPlace, LocalDate>,
    ): PostcardPlace = PostcardPlace.entries
        .filter { it.distance.ordinal in reach.ordinal - 1..reach.ordinal }
        .filter { it.season == null || it.season == season }
        .minWith(
            compareBy<PostcardPlace> { lastVisits[it] ?: LocalDate.MIN }
                .thenByDescending { it.distance },
        )

    /** The seven days from [firstDay] on, over all [habits]. */
    private class Week(
        private val firstDay: LocalDate,
        private val habits: List<Habit>,
        private val daysFilled: Map<HabitId, Set<LocalDate>>,
    ) {
        private val days = weekFrom(firstDay)

        val lastDay: LocalDate = days.last()

        val keptHabits: List<KeptHabit> = habits
            .map { habit -> KeptHabit(habit.name, habit.icon, days.count { habit.isFilledOn(it) }) }
            .filter { it.days > 0 }
            .sortedByDescending { it.days }

        /**
         * How far a week this full takes Kongi. When a habit was archived is not stored, so its
         * unfilled days do not count against the week.
         */
        val reach: TravelDistance = run {
            val filled = keptHabits.sumOf { it.days }
            val expected = habits.sumOf { it.expectedDays() }
            when {
                filled == 0 -> TravelDistance.Near
                filled * PARTS >= expected * PARTS_FOR_FAR -> TravelDistance.Far
                filled * PARTS >= expected -> TravelDistance.Halfway
                else -> TravelDistance.Near
            }
        }

        /**
         * The days this week asked of the habit, with every day it was filled on. A habit done some
         * times a week asks for that many, unless it was created after the week began.
         */
        private fun Habit.expectedDays(): Int {
            val schedule = schedule
            if (schedule !is Schedule.TimesPerWeek) {
                return days.count { isFilledOn(it) || isDueOn(it) }
            }
            val filled = days.count { isFilledOn(it) }
            return if (isDueOn(firstDay)) maxOf(filled, schedule.times) else filled
        }

        private fun Habit.isFilledOn(day: LocalDate): Boolean = day in daysFilled[id].orEmpty()
    }
}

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

package com.debugyu.kongi.domain.habit.model

import java.time.LocalDate

/**
 * The completions recorded for one habit on one local date.
 *
 * [date] is the date in the device's time zone at the moment of the check-in and never changes
 * afterwards, even if the user later moves to another zone.
 *
 * @property target the habit's daily target when the day was last written. Keeping it here means
 *   that raising or lowering the target later does not rewrite whether past days were filled.
 */
data class CheckIn(val habitId: HabitId, val date: LocalDate, val count: Int, val target: Int) {

    /** Whether the day reached its target, which is what feeds Kongi and extends a streak. */
    val isFilled: Boolean get() = count >= target

    /** Returns this day with one more completion. A filled day stays at its [target]. */
    fun plusOne(): CheckIn = withCount(count + 1)

    /**
     * Returns this day with one completion taken back, and an empty day as it is. A count above
     * [target] first falls to it, so taking one back always leaves the day unfilled.
     */
    fun minusOne(): CheckIn = withCount(count.coerceAtMost(target) - 1)

    /** Returns this day with [newCount] completions, kept from zero to its [target]. */
    fun withCount(newCount: Int): CheckIn = copy(count = newCount.coerceIn(0, target))

    /**
     * Returns this day recorded against [newTarget], for a target the user changed on the day
     * itself. The count is kept, but never above [newTarget]: completions past a lowered target
     * would show as "3/1" on the today list and the watch.
     */
    fun retargeted(newTarget: Int): CheckIn =
        copy(count = count.coerceAtMost(newTarget), target = newTarget)
}

/**
 * Returns the days each habit was filled on ([CheckIn.isFilled]); a habit without any is left out.
 */
fun List<CheckIn>.filledDaysByHabit(): Map<HabitId, Set<LocalDate>> = filter { it.isFilled }
    .groupBy({ it.habitId }, { it.date })
    .mapValues { (_, dates) -> dates.toSet() }

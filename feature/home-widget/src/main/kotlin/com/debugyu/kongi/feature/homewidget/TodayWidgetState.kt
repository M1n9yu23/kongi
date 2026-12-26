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

package com.debugyu.kongi.feature.homewidget

import com.debugyu.kongi.domain.habit.model.HabitProgress
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/** What the today widget shows. */
internal sealed interface TodayWidgetState {

    /** The app has not been set up: Kongi is adopted in the app, not on the widget. */
    data object NotAdopted : TodayWidgetState

    /** Today's records could not be read; the app says what went wrong. */
    data object Unavailable : TodayWidgetState

    /** Kongi as it feels now and how far today has come; [progress] is null when nothing is due. */
    data class Ready(
        val stage: KongiStage,
        val mood: KongiMood,
        val progress: TodayWidgetProgress?,
    ) : TodayWidgetState
}

/** [filled] of the [due] habits due today have met their daily target. [due] is at least 1. */
internal data class TodayWidgetProgress(val filled: Int, val due: Int) {
    init {
        require(due > 0) { "Progress needs at least one habit due, not $due" }
        require(filled in 0..due) { "$filled habits filled out of $due due" }
    }

    val fraction: Float get() = filled.toFloat() / due
}

/**
 * How far today has come for [habits], counting those today asks for, or null when it asks for
 * none.
 */
internal fun progressOf(habits: List<HabitProgress>): TodayWidgetProgress? {
    val expected = habits.filter { it.isExpected }
    return if (expected.isEmpty()) {
        null
    } else {
        TodayWidgetProgress(expected.count { it.isFilled }, expected.size)
    }
}

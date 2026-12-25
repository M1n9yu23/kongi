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

package com.debugyu.kongi.feature.habitdetail.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.habit.model.CheckIn
import java.time.LocalDate

/**
 * The day picked in a habit's calendar and how far the habit got on it.
 *
 * @property target the target that day is measured against, which an earlier day with completions
 * keeps from when it was recorded.
 */
@Immutable
internal data class HabitDayUi(val date: LocalDate, val count: Int, val target: Int) {
    val isFilled: Boolean get() = count >= target
}

internal fun CheckIn.toDayUi(): HabitDayUi = HabitDayUi(date = date, count = count, target = target)

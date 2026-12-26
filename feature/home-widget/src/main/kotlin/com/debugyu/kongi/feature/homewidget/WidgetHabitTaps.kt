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

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.asEmptyOutcome
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.usecase.CheckInHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.UndoCheckInUseCase
import timber.log.Timber
import java.time.LocalDate
import javax.inject.Inject

/**
 * Carries out a tap on a habit in the widget: one more completion, or one taken back when the row
 * showed the day filled.
 *
 * The tap means what the row showed, not what is stored by now. A second tap that comes before the
 * widget is drawn again therefore ticks the habit off once more, which changes nothing on a filled
 * day, instead of undoing the first.
 *
 * A widget can still show yesterday for a while after midnight. A tap on it is dropped, because
 * nothing on it says which day it would be recorded on; the caller draws the new day instead.
 */
internal class WidgetHabitTaps @Inject constructor(
    private val checkInHabit: CheckInHabitUseCase,
    private val undoCheckIn: UndoCheckInUseCase,
    private val clock: AppClock,
) {

    /** Records the tap on [id] in a row that showed it on [shownOn], [shownFilled] or not. */
    suspend fun onTap(
        id: HabitId,
        shownFilled: Boolean,
        shownOn: LocalDate,
    ): EmptyOutcome<HabitError> {
        if (shownOn != clock.today()) {
            Timber.d("위젯이 지난 날을 보이고 있어 체크하지 않고 다시 그려요")
            return Outcome.Success(Unit)
        }
        val outcome = if (shownFilled) undoCheckIn(id, shownOn) else checkInHabit(id, shownOn)
        return outcome.asEmptyOutcome()
    }
}

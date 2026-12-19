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

package com.debugyu.kongi.domain.watchtoday.repository

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * The watch's copy of the phone's today, and the taps it sends back.
 *
 * A tap is queued on the watch and reaches the phone when the two are in touch, now or after they
 * reconnect. Until the phone confirms it, the tap is counted on top of the phone's list, so the
 * watch shows it at once and keeps showing it while the two are apart.
 */
interface WatchTodayRepository {

    /**
     * Emits the phone's latest list with the unconfirmed taps counted, and again whenever either
     * changes. Emits null while nothing has arrived from the phone. A failed read keeps the last
     * list instead of failing the flow.
     */
    fun observeToday(): Flow<WatchToday?>

    /** Queues one completion of habit [id] on [date], the date of the list the user tapped. */
    suspend fun checkIn(id: HabitId, date: LocalDate): EmptyOutcome<DataError.Local>

    /** Queues taking back one completion of habit [id] on [date]. */
    suspend fun undoCheckIn(id: HabitId, date: LocalDate): EmptyOutcome<DataError.Local>

    /**
     * Asks the phone to publish its today again, because the list is for another day than the
     * watch's. The phone answers when it is in touch, which may be after the two reconnect.
     */
    suspend fun requestRefresh(): EmptyOutcome<DataError.Local>
}

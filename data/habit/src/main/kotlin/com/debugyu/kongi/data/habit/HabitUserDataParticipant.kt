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

package com.debugyu.kongi.data.habit

import com.debugyu.kongi.core.database.storageCall
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.habit.dao.HabitDao
import com.debugyu.kongi.data.habit.sync.HabitCloudSync
import com.debugyu.kongi.domain.account.UserDataParticipant
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitReminderScheduler
import timber.log.Timber
import javax.inject.Inject

/**
 * Deletes the habits, their days, the leaves they earned and the sync's own state from
 * `habit.db`, then cancels each habit's reminder and takes down its notification.
 *
 * It waits for the sync to stop first, so a merge cannot put a habit back. The rows go before the
 * reminders: an alarm that rings in between finds no habit and does nothing.
 */
internal class HabitUserDataParticipant @Inject constructor(
    private val sync: HabitCloudSync,
    private val dao: HabitDao,
    private val reminders: HabitReminderScheduler,
) : UserDataParticipant {

    override suspend fun clearUserData(): EmptyOutcome<DataError.Local> = storageCall("습관") {
        sync.whileStopped {
            val habitIds = dao.getAllHabitIds()
            dao.deleteAll()
            habitIds.forEach { reminders.cancel(HabitId(it)) }
            Timber.i("기기의 습관 %d개를 지웠어요", habitIds.size)
        }
        Outcome.Success(Unit)
    }
}

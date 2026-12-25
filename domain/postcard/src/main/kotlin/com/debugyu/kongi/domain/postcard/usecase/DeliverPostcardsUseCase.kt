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

package com.debugyu.kongi.domain.postcard.usecase

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.flatMap
import com.debugyu.kongi.core.domain.map
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.repository.HouseRepository
import com.debugyu.kongi.domain.pet.repository.PetRepository
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardWriter
import com.debugyu.kongi.domain.postcard.repository.PostcardRepository
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import javax.inject.Inject

/**
 * Brings the postcards of every past week that has none yet, with the backdrops they open. Without
 * any to bring, nothing is written.
 *
 * What was recorded later in a week that already has its postcard does not change it.
 */
class DeliverPostcardsUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val petRepository: PetRepository,
    private val houseRepository: HouseRepository,
    private val postcardRepository: PostcardRepository,
    private val clock: AppClock,
) {

    /**
     * Delivers oldest first and stops at the first that cannot be stored, whose failure it returns.
     * The next call goes on from there.
     */
    suspend operator fun invoke(firstDayOfWeek: DayOfWeek): EmptyOutcome<DataError.Local> {
        val today = clock.today()
        val habits = habitRepository.observeHabits().first()
        val firstRecord = habits.minOfOrNull { it.createdOn } ?: return Outcome.Success(Unit)
        val postcards = PostcardWriter.write(
            habits = habits,
            checkIns = habitRepository.observeCheckIns(from = firstRecord, to = today).first(),
            milestones = petRepository.observeMilestones().first(),
            sent = postcardRepository.observePostcards().first(),
            firstDayOfWeek = firstDayOfWeek,
            today = today,
        )
        for (postcard in postcards) {
            val delivered = withGift(postcard).flatMap { postcardRepository.addPostcard(it) }
            if (delivered is Outcome.Failure) return delivered
        }
        return Outcome.Success(Unit)
    }

    /**
     * Gives the user the backdrop of [postcard] and returns the postcard telling so. The backdrop goes
     * first because the two are stored apart: if the postcard then cannot be stored, the next try
     * brings it again, and being given the same backdrop twice changes nothing.
     */
    private suspend fun withGift(postcard: Postcard): Outcome<Postcard, DataError.Local> {
        val backdrop = postcard.place.backdrop ?: return Outcome.Success(postcard)
        return houseRepository.receiveGift(backdrop).map { gift ->
            postcard.copy(opensBackdrop = gift.isNew, returnedLeaves = gift.returnedLeaves)
        }
    }
}

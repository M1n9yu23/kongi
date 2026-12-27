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

package com.debugyu.kongi.data.house.repository

import com.debugyu.kongi.core.database.storageCall
import com.debugyu.kongi.core.database.writeTransaction
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.house.HouseDatabase
import com.debugyu.kongi.data.house.dao.HouseDao
import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.mapper.toAmbience
import com.debugyu.kongi.data.house.mapper.toCabin
import com.debugyu.kongi.data.house.mapper.toEntity
import com.debugyu.kongi.data.house.mapper.toItemOrNull
import com.debugyu.kongi.data.house.mapper.toOwnedEntity
import com.debugyu.kongi.data.house.mapper.toYard
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.ReceivedGift
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.repository.HouseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

/**
 * [HouseRepository] over `house.db`.
 *
 * Unscoped: all state lives in the database, and Room notifies every flow on it whichever
 * instance wrote.
 */
internal class RoomHouseRepository @Inject constructor(
    private val database: HouseDatabase,
    private val dao: HouseDao,
    private val clock: AppClock,
) : HouseRepository {

    override fun observeHouse(): Flow<House> = combine(
        dao.observeCabin(),
        dao.observeYard(),
        dao.observeAmbience(),
    ) { cabin, yard, ambience ->
        House(
            cabin = cabin?.toCabin() ?: Cabin.Default,
            yard = yard?.toYard() ?: Yard.Default,
            ambience = ambience?.toAmbience() ?: Ambience.Default,
        )
    }.distinctUntilChanged()

    override fun observeOwnedItems(): Flow<Set<HouseItem>> = dao.observeOwnedItems().map { rows ->
        HouseItem.starters + rows.mapNotNull { it.toItemOrNull() }
    }.distinctUntilChanged()

    override fun observeSpentLeafCount(): Flow<Int> =
        dao.observeSpentLeafCount().distinctUntilChanged()

    override suspend fun saveCabin(cabin: Cabin): EmptyOutcome<DataError.Local> =
        storageCall(SUBJECT) {
            database.writeTransaction {
                dao.upsertCabin(cabin.toEntity(changeTimeAfter(dao.getCabin()?.updatedAt)))
            }
            Outcome.Success(Unit)
        }

    override suspend fun saveYard(yard: Yard): EmptyOutcome<DataError.Local> =
        storageCall(SUBJECT) {
            database.writeTransaction {
                dao.upsertYard(yard.toEntity(changeTimeAfter(dao.getYard()?.updatedAt)))
            }
            Outcome.Success(Unit)
        }

    override suspend fun saveAmbience(ambience: Ambience): EmptyOutcome<DataError.Local> =
        storageCall(SUBJECT) {
            database.writeTransaction {
                dao.upsertAmbience(ambience.toEntity(changeTimeAfter(dao.getAmbience()?.updatedAt)))
            }
            Outcome.Success(Unit)
        }

    override suspend fun bringHome(
        item: HouseItem,
        earnedLeaves: Int,
    ): Outcome<Boolean, DataError.Local> = storageCall(SUBJECT) {
        if (item in HouseItem.starters) return@storageCall Outcome.Success(true)
        val row = item.toOwnedEntity()
        val isHome = database.writeTransaction {
            when {
                dao.isOwned(row.kind, row.item) -> true

                earnedLeaves - dao.getSpentLeafCount() < row.leavesSpent -> false

                else -> {
                    dao.insertOwnedItem(row)
                    Timber.i("잎 %d장으로 물건을 들였어요 (%s)", row.leavesSpent, row.item)
                    true
                }
            }
        }
        Outcome.Success(isHome)
    }

    override suspend fun giveSnack(
        snack: Snack,
        earnedLeaves: Int,
    ): Outcome<Boolean, DataError.Local> = storageCall(SUBJECT) {
        val isPaid = database.writeTransaction {
            val isEnough = earnedLeaves - dao.getSpentLeafCount() >= snack.price
            if (isEnough) {
                val id = UUID.randomUUID().toString()
                dao.insertGivenSnack(GivenSnackEntity(id, snack.name, snack.price))
                Timber.i("잎 %d장으로 간식을 줬어요 (%s)", snack.price, snack.name)
            }
            isEnough
        }
        Outcome.Success(isPaid)
    }

    override suspend fun receiveGift(item: HouseItem): Outcome<ReceivedGift, DataError.Local> =
        storageCall(SUBJECT) {
            if (item in HouseItem.starters) {
                return@storageCall Outcome.Success(ReceivedGift(isNew = false, returnedLeaves = 0))
            }
            val row = item.toOwnedEntity().copy(leavesSpent = 0)
            val gift = database.writeTransaction {
                val spent = dao.getLeavesSpentOn(row.kind, row.item)
                if (spent != 0) dao.upsertOwnedItem(row)
                ReceivedGift(isNew = spent == null, returnedLeaves = spent ?: 0)
            }
            Timber.i("물건을 선물로 받았어요 (%s, 돌려받은 잎 %d장)", row.item, gift.returnedLeaves)
            Outcome.Success(gift)
        }

    /**
     * The time of a change to what was last changed at [previous]: now, or a millisecond after
     * [previous] when the clock reads no later, as after taking a change from a device whose clock
     * runs ahead. The later change wins a sync, whatever the clock says.
     */
    private fun changeTimeAfter(previous: Long?): Long {
        val now = clock.now().toEpochMilli()
        return if (previous == null || now > previous) now else previous + 1
    }

    private companion object {
        const val SUBJECT = "집"
    }
}

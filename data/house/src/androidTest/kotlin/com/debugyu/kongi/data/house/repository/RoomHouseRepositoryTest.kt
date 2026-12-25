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

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.house.HouseDatabase
import com.debugyu.kongi.data.house.HouseUserDataParticipant
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.ReceivedGift
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** The repository over a real in-memory `house.db`, held to the [HouseRepository] contract. */
@RunWith(AndroidJUnit4::class)
internal class RoomHouseRepositoryTest {

    private lateinit var database: HouseDatabase
    private lateinit var repository: RoomHouseRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, HouseDatabase::class.java).build()
        repository = RoomHouseRepository(database, database.houseDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun newDatabase_isTheFirstHouseWithOnlyTheStarters() = runTest {
        assertThat(repository.observeHouse().first()).isEqualTo(House.Default)
        assertThat(repository.observeOwnedItems().first()).isEqualTo(HouseItem.starters)
        assertThat(repository.observeSpentLeafCount().first()).isEqualTo(0)
    }

    @Test
    fun save_eachPartTwice_emitsTheLastOfEach() = runTest {
        val cabin = Cabin.Default.copy(
            wallpaper = CabinWallpaper.WoodPanels,
            floor = CabinFloor.DarkFloorboards,
            furniture = listOf(PlacedFurniture(Furniture.Bed, column = 40, row = 9, true)),
        )
        val yard = Yard.Default.copy(fence = YardFence.None)
        val ambience = Ambience(
            effects = setOf(HouseEffect.Rain, HouseEffect.Steam),
            strength = EffectStrength.Strong,
            time = HouseTime.Night,
            changesDaily = true,
        )

        repository.observeHouse().test {
            assertThat(awaitItem()).isEqualTo(House.Default)

            repository.saveCabin(Cabin.Default.copy(furniture = emptyList()))
            assertThat(awaitItem().cabin.furniture).isEqualTo(emptyList())

            repository.saveCabin(cabin)
            assertThat(awaitItem()).isEqualTo(House.Default.copy(cabin = cabin))

            repository.saveYard(yard)
            assertThat(awaitItem()).isEqualTo(House.Default.copy(cabin = cabin, yard = yard))

            repository.saveAmbience(ambience)
            assertThat(awaitItem()).isEqualTo(House(cabin, yard, ambience))
        }
    }

    @Test
    fun bringHome_untilTheLeavesRunOut_stopsAtTheFirstTooExpensive() = runTest {
        val earned = Furniture.Sofa.price + Furniture.FloorLamp.price

        assertThat(repository.bringHome(Furniture.Sofa, earned)).isEqualTo(Outcome.Success(true))
        assertThat(repository.bringHome(Furniture.Desk, earned)).isEqualTo(Outcome.Success(false))
        assertThat(repository.bringHome(Furniture.FloorLamp, earned))
            .isEqualTo(Outcome.Success(true))

        assertThat(repository.observeSpentLeafCount().first()).isEqualTo(earned)
        assertThat(repository.observeOwnedItems().first() - HouseItem.starters)
            .containsExactlyInAnyOrder(Furniture.Sofa, Furniture.FloorLamp)
    }

    @Test
    fun bringHome_ownedAlready_costsNothingMore() = runTest {
        repository.bringHome(Furniture.Sofa, earnedLeaves = Furniture.Sofa.price)

        val again = repository.bringHome(Furniture.Sofa, earnedLeaves = Furniture.Sofa.price)
        val starter = repository.bringHome(Furniture.Bed, earnedLeaves = 0)

        assertThat(again).isEqualTo(Outcome.Success(true))
        assertThat(starter).isEqualTo(Outcome.Success(true))
        assertThat(repository.observeSpentLeafCount().first()).isEqualTo(Furniture.Sofa.price)
    }

    @Test
    fun bringHome_manyAtOnce_neverSpendsMoreThanEarned() = runTest {
        val wanted = HouseItem.all - HouseItem.starters

        val outcomes = wanted.map { item ->
            async(Dispatchers.Default) { repository.bringHome(item, earnedLeaves = 100) }
        }.awaitAll()

        val bought = wanted.filterIndexed { i, _ -> outcomes[i] == Outcome.Success(true) }
        val spent = repository.observeSpentLeafCount().first()
        assertThat(spent).isEqualTo(bought.sumOf { it.price })
        assertThat(spent <= 100).isEqualTo(true)
        assertThat(repository.observeOwnedItems().first() - HouseItem.starters)
            .isEqualTo(bought.toSet())
    }

    @Test
    fun giveSnack_afterAPurchase_spendsWhatIsLeftAndNoMore() = runTest {
        val earned = Furniture.Sofa.price + Snack.IcePop.price * 2
        repository.bringHome(Furniture.Sofa, earned)

        val outcomes = List(3) {
            async(Dispatchers.Default) { repository.giveSnack(Snack.IcePop, earned) }
        }.awaitAll()

        assertThat(outcomes.count { it == Outcome.Success(true) }).isEqualTo(2)
        assertThat(repository.observeSpentLeafCount().first()).isEqualTo(earned)
        assertThat(repository.bringHome(Furniture.FloorLamp, earned))
            .isEqualTo(Outcome.Success(false))
    }

    @Test
    fun receiveGift_newItem_isOwnedWithoutSpending() = runTest {
        val gift = repository.receiveGift(YardBackdrop.SummerSea)
        val again = repository.receiveGift(YardBackdrop.SummerSea)

        assertThat(gift).isEqualTo(Outcome.Success(ReceivedGift(isNew = true, returnedLeaves = 0)))
        assertThat(again)
            .isEqualTo(Outcome.Success(ReceivedGift(isNew = false, returnedLeaves = 0)))
        assertThat(repository.observeOwnedItems().first() - HouseItem.starters)
            .containsExactlyInAnyOrder(YardBackdrop.SummerSea)
        assertThat(repository.observeSpentLeafCount().first()).isEqualTo(0)
    }

    @Test
    fun receiveGift_itemPaidFor_givesItsLeavesBackOnly() = runTest {
        repository.bringHome(YardBackdrop.SummerSea, earnedLeaves = 100)
        repository.bringHome(Furniture.Sofa, earnedLeaves = 100)

        val gift = repository.receiveGift(YardBackdrop.SummerSea)

        assertThat(gift).isEqualTo(
            Outcome.Success(ReceivedGift(isNew = false, YardBackdrop.SummerSea.price)),
        )
        assertThat(repository.observeSpentLeafCount().first()).isEqualTo(Furniture.Sofa.price)
    }

    @Test
    fun receiveGift_starter_changesNothing() = runTest {
        val gift = repository.receiveGift(YardBackdrop.BambooGrove)

        assertThat(gift).isEqualTo(Outcome.Success(ReceivedGift(isNew = false, returnedLeaves = 0)))
        assertThat(repository.observeOwnedItems().first()).isEqualTo(HouseItem.starters)
    }

    @Test
    fun ownedItemFromANewerVersion_isNotShownButItsLeavesStaySpent() = runTest {
        database.houseDao().insertOwnedItem(OwnedItemEntity("furniture", "Piano", 80))

        assertThat(repository.observeOwnedItems().first()).isEqualTo(HouseItem.starters)
        assertThat(repository.observeSpentLeafCount().first()).isEqualTo(80)
    }

    @Test
    fun saveCabin_diskFull_failsDiskFullAndKeepsTheLastOne() = runTest {
        val kept = Cabin.Default.copy(furniture = emptyList())
        repository.saveCabin(kept)
        database.capAtCurrentSize()

        val outcome = repository.saveCabin(
            kept.copy(furniture = List(MORE_THAN_A_PAGE) { PlacedFurniture(Furniture.Bed, it, 0) }),
        )

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
        assertThat(repository.observeHouse().first().cabin).isEqualTo(kept)
    }

    @Test
    fun clearUserData_emptiesEveryTable() = runTest {
        repository.saveCabin(Cabin.Default)
        repository.saveYard(Yard.Default)
        repository.saveAmbience(Ambience.Default)
        repository.bringHome(Furniture.Sofa, earnedLeaves = 100)
        repository.giveSnack(Snack.IcePop, earnedLeaves = 100)
        val tables = tables()
        assertThat(tables).contains("owned_items")

        val outcome = HouseUserDataParticipant(database.houseDao()).clearUserData()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        for (table in tables) assertThat(rowCount(table), table).isEqualTo(0)
    }

    /** Every table the app made, so one added later and forgotten in the deletion fails here. */
    private fun tables(): List<String> = database.query(
        "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' " +
            "AND name NOT IN ('android_metadata', 'room_master_table')",
        null,
    ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }

    private fun rowCount(table: String): Int =
        database.query("SELECT COUNT(*) FROM $table", null).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    /**
     * Stops the database from growing past the pages it has now, which SQLite reports exactly as
     * it reports a full disk.
     */
    private fun HouseDatabase.capAtCurrentSize() {
        val db = openHelper.writableDatabase
        val pages = db.query("PRAGMA page_count").use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }
        db.query("PRAGMA max_page_count = $pages").use { it.moveToFirst() }
    }

    private companion object {
        /** Enough furniture that its JSON never fits into SQLite's default 4 KiB page. */
        const val MORE_THAN_A_PAGE = 2_000
    }
}

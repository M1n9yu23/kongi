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

package com.debugyu.kongi.data.house.sync

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.mapper.toEntity
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Yard
import org.junit.jupiter.api.Test

internal class HouseSyncPlanTest {

    @Test
    fun emptyBackup_receivesEverything() {
        val device = HouseRows(OLD_CABIN, OLD_YARD, OLD_AIR, listOf(SOFA), listOf(ICE_POP))

        assertThat(plan(device, backup())).isEqualTo(HouseSyncPlan(HouseRows(), device))
    }

    @Test
    fun emptyDevice_takesEverything() {
        val everything = HouseRows(OLD_CABIN, OLD_YARD, OLD_AIR, listOf(SOFA), listOf(ICE_POP))

        assertThat(plan(HouseRows(), backup(everything)))
            .isEqualTo(HouseSyncPlan(everything, HouseRows()))
    }

    @Test
    fun sameOnBothSides_nothingToDo() {
        val rows = HouseRows(OLD_CABIN, OLD_YARD, OLD_AIR, listOf(SOFA), listOf(ICE_POP))

        assertThat(plan(rows, backup(rows))).isEqualTo(NOTHING)
    }

    @Test
    fun arrangements_theLaterOfEachWins() {
        val newYard = OLD_YARD.copy(fence = "None", updatedAt = LATER)
        val newAir = OLD_AIR.copy(effects = "Rain", updatedAt = LATER)

        val plan = plan(
            device = HouseRows(cabin = OLD_CABIN, yard = newYard, ambience = OLD_AIR),
            backup = backup(HouseRows(cabin = NEW_CABIN, yard = OLD_YARD, ambience = newAir)),
        )

        assertThat(plan.store).isEqualTo(HouseRows(cabin = NEW_CABIN, ambience = newAir))
        assertThat(plan.upload).isEqualTo(HouseRows(yard = newYard))
    }

    @Test
    fun arrangementsChangedAtTheSameTime_keepTheBackups() {
        val other = OLD_CABIN.copy(view = "SummerSea")

        val plan = plan(HouseRows(cabin = OLD_CABIN), backup(HouseRows(cabin = other)))

        assertThat(plan).isEqualTo(HouseSyncPlan(HouseRows(cabin = other), HouseRows()))
    }

    @Test
    fun firstSync_keepsTheBackupsArrangementsButJoinsTheRest() {
        val newYard = OLD_YARD.copy(updatedAt = LATER)
        val device = HouseRows(NEW_CABIN, newYard, null, listOf(DESK), listOf(ICE_POP))
        val backup = backup(HouseRows(cabin = OLD_CABIN, ownedItems = listOf(SOFA)))

        val plan = planHouseSync(device, backup, isFirstSync = true)

        assertThat(plan.store)
            .isEqualTo(HouseRows(cabin = OLD_CABIN, ownedItems = listOf(SOFA)))
        // The backup has no yard yet, so there is nothing to keep.
        assertThat(plan.upload).isEqualTo(
            HouseRows(yard = newYard, ownedItems = listOf(DESK), givenSnacks = listOf(ICE_POP)),
        )
    }

    @Test
    fun unreadableArrangement_staysUnlessTheDevicesIsLater() {
        val unreadable = backup().copy(cabin = BackupArrangement(EARLIER + 1, row = null))

        assertThat(plan(HouseRows(cabin = OLD_CABIN), unreadable)).isEqualTo(NOTHING)
        assertThat(plan(HouseRows(), unreadable)).isEqualTo(NOTHING)
        assertThat(plan(HouseRows(cabin = NEW_CABIN), unreadable).upload)
            .isEqualTo(HouseRows(cabin = NEW_CABIN))
    }

    @Test
    fun itemOnBothSides_costsTheFewerLeaves() {
        val gift = SOFA.copy(leavesSpent = 0)

        val received = plan(
            HouseRows(ownedItems = listOf(SOFA)),
            backup(HouseRows(ownedItems = listOf(gift))),
        )
        val sent = plan(
            HouseRows(ownedItems = listOf(gift)),
            backup(HouseRows(ownedItems = listOf(SOFA))),
        )

        assertThat(received)
            .isEqualTo(HouseSyncPlan(HouseRows(ownedItems = listOf(gift)), HouseRows()))
        assertThat(sent)
            .isEqualTo(HouseSyncPlan(HouseRows(), HouseRows(ownedItems = listOf(gift))))
    }

    @Test
    fun itemsOfTheSameNameButAnotherKind_areTwoThings() {
        val fence = OwnedItemEntity("fence", "Bamboo", 5)
        val ground = OwnedItemEntity("ground", "Bamboo", 9)

        val plan = plan(
            HouseRows(ownedItems = listOf(fence)),
            backup(HouseRows(ownedItems = listOf(ground))),
        )

        assertThat(plan.store.ownedItems).isEqualTo(listOf(ground))
        assertThat(plan.upload.ownedItems).isEqualTo(listOf(fence))
    }

    @Test
    fun snacks_areJoinedById() {
        val another = ICE_POP.copy(id = "id-2")
        val third = ICE_POP.copy(id = "id-3")

        val plan = plan(
            HouseRows(givenSnacks = listOf(ICE_POP, another)),
            backup(HouseRows(givenSnacks = listOf(third, ICE_POP))),
        )

        assertThat(plan.store.givenSnacks).isEqualTo(listOf(third))
        assertThat(plan.upload.givenSnacks).isEqualTo(listOf(another))
    }

    private fun plan(device: HouseRows, backup: HouseBackupSnapshot) =
        planHouseSync(device, backup, isFirstSync = false)

    private fun backup(rows: HouseRows = HouseRows()) = HouseBackupSnapshot(
        cabin = rows.cabin?.let { BackupArrangement(it.updatedAt, it) },
        yard = rows.yard?.let { BackupArrangement(it.updatedAt, it) },
        ambience = rows.ambience?.let { BackupArrangement(it.updatedAt, it) },
        ownedItems = rows.ownedItems,
        givenSnacks = rows.givenSnacks,
        fromServer = true,
        hasPendingWrites = false,
    )

    private companion object {
        const val EARLIER = 1_000L
        const val LATER = 2_000L
        val OLD_CABIN = Cabin.Default.toEntity(EARLIER)
        val NEW_CABIN = OLD_CABIN.copy(wallpaper = "WoodPanels", updatedAt = LATER)
        val OLD_YARD = Yard.Default.toEntity(EARLIER)
        val OLD_AIR = Ambience.Default.toEntity(EARLIER)
        val SOFA = OwnedItemEntity("furniture", "Sofa", 40)
        val DESK = OwnedItemEntity("furniture", "Desk", 30)
        val ICE_POP = GivenSnackEntity("id-1", "IcePop", 3)
        val NOTHING = HouseSyncPlan(HouseRows(), HouseRows())
    }
}

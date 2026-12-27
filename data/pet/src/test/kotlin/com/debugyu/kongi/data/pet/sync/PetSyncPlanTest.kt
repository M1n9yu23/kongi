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

package com.debugyu.kongi.data.pet.sync

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class PetSyncPlanTest {

    @Test
    fun sameOnBothSides_doesNothing() {
        val plan = planPetSync(OLD_KONGI, mapOf(BABY to DEC_3), OLD_KONGI, mapOf(BABY to DEC_3))

        assertThat(plan.isEmpty).isTrue()
    }

    @Test
    fun emptyBackup_sendsTheDevicesKongiAndJournal() {
        val plan = planPetSync(OLD_KONGI, mapOf(BABY to DEC_3), null, emptyMap())

        assertThat(plan).isEqualTo(
            PetSyncPlan(null, emptyMap(), PetUpload(OLD_KONGI, mapOf(BABY to DEC_3))),
        )
    }

    @Test
    fun nothingAdoptedOnTheDevice_storesTheBackupsKongi() {
        val plan = planPetSync(null, emptyMap(), OLD_KONGI, mapOf(BABY to DEC_3))

        assertThat(plan).isEqualTo(PetSyncPlan(OLD_KONGI, mapOf(BABY to DEC_3), upload = null))
    }

    @Test
    fun kongiAdoptedEarlierInTheBackup_replacesTheDevicesNewerOne() {
        val plan = planPetSync(NEW_KONGI, emptyMap(), OLD_KONGI, emptyMap())

        assertThat(plan).isEqualTo(PetSyncPlan(OLD_KONGI, emptyMap(), upload = null))
    }

    @Test
    fun kongiAdoptedEarlierOnTheDevice_isSent() {
        val plan = planPetSync(OLD_KONGI, emptyMap(), NEW_KONGI, emptyMap())

        assertThat(plan).isEqualTo(PetSyncPlan(null, emptyMap(), PetUpload(OLD_KONGI, emptyMap())))
    }

    @Test
    fun adoptedOnTheSameDay_theBackupsStays() {
        val other = OLD_KONGI.copy(name = "Other")

        val plan = planPetSync(other, emptyMap(), OLD_KONGI, emptyMap())

        assertThat(plan).isEqualTo(PetSyncPlan(OLD_KONGI, emptyMap(), upload = null))
    }

    @Test
    fun renamedOnTheDevice_isSent() {
        val renamed = OLD_KONGI.copy(name = "Mochi", renamedAt = 1)

        val plan = planPetSync(renamed, emptyMap(), OLD_KONGI, emptyMap())

        assertThat(plan).isEqualTo(PetSyncPlan(null, emptyMap(), PetUpload(renamed, emptyMap())))
    }

    @Test
    fun renamedInTheBackup_replacesTheDevicesName() {
        val renamed = OLD_KONGI.copy(name = "Mochi", renamedAt = 1)

        val plan = planPetSync(OLD_KONGI, emptyMap(), renamed, emptyMap())

        assertThat(plan).isEqualTo(PetSyncPlan(renamed, emptyMap(), upload = null))
    }

    @Test
    fun renamedOnBothSides_theLaterNameWins() {
        val earlier = OLD_KONGI.copy(name = "Mochi", renamedAt = 1)
        val later = OLD_KONGI.copy(name = "Bao", renamedAt = 2)

        assertThat(planPetSync(earlier, emptyMap(), later, emptyMap()).storePet).isEqualTo(later)
        assertThat(planPetSync(later, emptyMap(), earlier, emptyMap()).upload)
            .isEqualTo(PetUpload(later, emptyMap()))
    }

    @Test
    fun renamedAtTheSameTime_theBackupsNameStays() {
        val device = OLD_KONGI.copy(name = "Mochi", renamedAt = 1)
        val backup = OLD_KONGI.copy(name = "Bao", renamedAt = 1)

        val plan = planPetSync(device, emptyMap(), backup, emptyMap())

        assertThat(plan).isEqualTo(PetSyncPlan(backup, emptyMap(), upload = null))
    }

    @Test
    fun renamedButAdoptedLater_stillGivesWayToTheOneAdoptedFirst() {
        val renamedNewer = NEW_KONGI.copy(renamedAt = 9)

        assertThat(planPetSync(renamedNewer, emptyMap(), OLD_KONGI, emptyMap()).storePet)
            .isEqualTo(OLD_KONGI)
        assertThat(planPetSync(OLD_KONGI, emptyMap(), renamedNewer, emptyMap()).upload)
            .isEqualTo(PetUpload(OLD_KONGI, emptyMap()))
    }

    @Test
    fun journals_keepTheEarlierDateOfEachStageBothWays() {
        val device = mapOf(BABY to DEC_3, LITTLE to DEC_10)
        val backup = mapOf(BABY to DEC_5, LITTLE to DEC_8, YOUNG to DEC_10)

        val plan = planPetSync(OLD_KONGI, device, OLD_KONGI, backup)

        assertThat(plan.storeMilestones).isEqualTo(mapOf(LITTLE to DEC_8, YOUNG to DEC_10))
        assertThat(plan.upload).isEqualTo(PetUpload(null, mapOf(BABY to DEC_3)))
    }

    private companion object {
        val DEC_1: LocalDate = LocalDate.of(2026, 12, 1)
        val DEC_3: LocalDate = LocalDate.of(2026, 12, 3)
        val DEC_5: LocalDate = LocalDate.of(2026, 12, 5)
        val DEC_8: LocalDate = LocalDate.of(2026, 12, 8)
        val DEC_10: LocalDate = LocalDate.of(2026, 12, 10)
        val OLD_KONGI = PetRecord("Kongi", DEC_1)
        val NEW_KONGI = PetRecord("Mochi", DEC_10)
        const val BABY = "Baby"
        const val LITTLE = "Little"
        const val YOUNG = "Young"
    }
}

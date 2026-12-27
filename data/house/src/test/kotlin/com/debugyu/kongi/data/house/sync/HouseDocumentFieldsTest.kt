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
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.CabinEntity
import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.entity.YardEntity
import org.junit.jupiter.api.Test

internal class HouseDocumentFieldsTest {

    @Test
    fun home_writtenAndRead_isTheSame() {
        val fields = ROWS.toHomeFields()

        assertThat(cabinOf(fields)).isEqualTo(BackupArrangement(1L, ROWS.cabin))
        assertThat(yardOf(fields)).isEqualTo(BackupArrangement(2L, ROWS.yard))
        assertThat(ambienceOf(fields)).isEqualTo(BackupArrangement(3L, ROWS.ambience))
        assertThat(ownedItemsOf(fields)).isEqualTo(ROWS.ownedItems)
    }

    @Test
    fun snacks_writtenAndRead_areTheSame() {
        assertThat(givenSnacksOf(ROWS.toSnackFields())).isEqualTo(ROWS.givenSnacks)
    }

    @Test
    fun ambience_followingTheClock_writesTheTimeAsNull() {
        val air = ROWS.ambience?.copy(time = null)
        val fields = HouseRows(ambience = air).toHomeFields()

        // Left out, a merge would keep the time chosen before.
        val written = fields.getValue(HouseFields.AMBIENCE) as Map<*, *>
        assertThat(written.containsKey(HouseFields.TIME)).isEqualTo(true)
        assertThat(ambienceOf(fields)?.row).isEqualTo(air)
    }

    @Test
    fun nothingToSend_writesNoFields() {
        assertThat(HouseRows().toHomeFields()).isEmpty()
        assertThat(HouseRows().toSnackFields()).isEmpty()
        assertThat(HouseRows(givenSnacks = ROWS.givenSnacks).toHomeFields()).isEmpty()
        assertThat(HouseRows(ownedItems = ROWS.ownedItems).toSnackFields()).isEmpty()
    }

    @Test
    fun emptyDocument_hasNothing() {
        assertThat(cabinOf(emptyMap())).isNull()
        assertThat(yardOf(emptyMap())).isNull()
        assertThat(ambienceOf(emptyMap())).isNull()
        assertThat(ownedItemsOf(emptyMap())).isEmpty()
        assertThat(givenSnacksOf(emptyMap())).isEmpty()
    }

    @Test
    fun arrangementThisVersionCannotRead_isKnownByItsTimeOnly() {
        val cabin = ROWS.toHomeFields().getValue(HouseFields.CABIN) as Map<*, *>
        fun read(change: Pair<String, Any?>) = cabinOf(mapOf(HouseFields.CABIN to cabin + change))

        assertThat(read("furniture" to "not json")).isEqualTo(BackupArrangement(1L, null))
        assertThat(read("furniture" to """[{"item":3}]""")).isEqualTo(BackupArrangement(1L, null))
        assertThat(read("colors" to listOf("Blue"))).isEqualTo(BackupArrangement(1L, null))
        assertThat(read("view" to null)).isEqualTo(BackupArrangement(1L, null))
        assertThat(read("updatedAt" to "yesterday")).isNull()
    }

    @Test
    fun leavesOfAnUnknownForm_areSkipped() {
        val owned = mapOf(
            "furniture:Sofa" to 40L,
            "Sofa" to 40L,
            ":Sofa" to 40L,
            "furniture:" to 40L,
            "furniture:Desk" to "30",
            "furniture:Rug" to -1L,
            "furniture:Lamp" to Int.MAX_VALUE + 1L,
        )

        assertThat(ownedItemsOf(mapOf(HouseFields.OWNED to owned)))
            .containsExactly(OwnedItemEntity("furniture", "Sofa", 40))
        assertThat(ownedItemsOf(mapOf(HouseFields.OWNED to 3L))).isEmpty()
    }

    private companion object {
        /** With things from a newer version throughout, which have to come through unharmed. */
        val ROWS = HouseRows(
            cabin = CabinEntity(
                view = "Desert",
                furniture = """[{"item":"Piano","column":1,"row":2,"glow":true}]""",
                colors = """{"Piano":"Gold"}""",
                wallpaper = "Stars",
                floor = "Marble",
                updatedAt = 1,
            ),
            yard = YardEntity(
                backdrop = "Desert",
                fence = "Hedge",
                ground = "Gravel",
                items = """[{"item":"Fountain","column":1,"row":2}]""",
                updatedAt = 2,
            ),
            ambience = AmbienceEntity(
                effects = "Rain,Aurora",
                strength = "Wild",
                time = "Noon",
                changesDaily = true,
                updatedAt = 3,
            ),
            ownedItems = listOf(
                OwnedItemEntity("furniture", "Piano", 80),
                OwnedItemEntity("backdrop", "SummerSea", 0),
            ),
            givenSnacks = listOf(GivenSnackEntity("id-1", "Mochi", 4)),
        )
    }
}

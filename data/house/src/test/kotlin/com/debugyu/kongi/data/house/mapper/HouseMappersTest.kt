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

package com.debugyu.kongi.data.house.mapper

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.CabinEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.entity.YardEntity
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.jupiter.api.Test

internal class HouseMappersTest {

    @Test
    fun ownedItem_everyItem_readsBackAsItself() {
        assertThat(HouseItem.all.map { it.toOwnedEntity().toItemOrNull() }).isEqualTo(HouseItem.all)
    }

    @Test
    fun ownedItem_fromANewerVersion_isNull() {
        assertThat(OwnedItemEntity("furniture", "Piano", leavesSpent = 80).toItemOrNull()).isNull()
        assertThat(OwnedItemEntity("roof", "Sofa", leavesSpent = 80).toItemOrNull()).isNull()
    }

    @Test
    fun cabin_everyFieldChanged_readsBackAsItself() {
        val cabin = Cabin(
            view = YardBackdrop.SummerSea,
            furniture = listOf(
                PlacedFurniture(Furniture.SeaPicture, column = 6, row = -38),
                PlacedFurniture(Furniture.Sofa, column = 60, row = 12, flipped = true),
            ),
            colors = mapOf(
                Furniture.Sofa to ItemColor.Blue,
                // Put away, but not forgotten.
                Furniture.Desk to ItemColor.DarkWood,
            ),
            wallpaper = CabinWallpaper.Clouds,
            floor = CabinFloor.OiledPaper,
        )

        assertThat(cabin.toEntity(updatedAt = 0).toCabin()).isEqualTo(cabin)
    }

    @Test
    fun cabin_emptied_staysEmpty() {
        val empty = Cabin.Default.copy(furniture = emptyList())

        assertThat(empty.toEntity(updatedAt = 0).toCabin()).isEqualTo(empty)
    }

    @Test
    fun cabin_furnitureAndFieldsFromANewerVersion_keepsWhatItKnows() {
        val stored = CabinEntity(
            view = "Desert",
            furniture = """[{"item":"Piano","column":1,"row":2},""" +
                """{"item":"Bed","column":3,"row":8,"color":"red"}]""",
            wallpaper = "Stars",
            floor = "Marble",
        )

        val cabin = stored.toCabin()

        assertThat(cabin.view).isEqualTo(YardBackdrop.BambooGrove)
        assertThat(cabin.wallpaper).isEqualTo(CabinWallpaper.LeafStripes)
        assertThat(cabin.floor).isEqualTo(CabinFloor.Floorboards)
        assertThat(cabin.furniture).containsExactly(PlacedFurniture(Furniture.Bed, 3, 8))
    }

    @Test
    fun cabin_coloursFromANewerVersion_keepsWhatItKnows() {
        val stored = Cabin.Default.toEntity(updatedAt = 0).copy(
            colors = """{"Piano":"Red","Bed":"Pink","Rug":"Yellow","Cushion":"Red"}""",
        )

        assertThat(stored.toCabin().colors)
            .isEqualTo(mapOf(Furniture.Cushion to ItemColor.Red))
    }

    @Test
    fun yard_everyFieldChanged_readsBackAsItself() {
        val yard = Yard(
            backdrop = YardBackdrop.SnowyVillage,
            fence = YardFence.None,
            ground = YardGround.Snow,
            items = listOf(PlacedYardItem(YardItem.Swing, column = 3, row = 30, flipped = true)),
        )

        assertThat(yard.toEntity(updatedAt = 0).toYard()).isEqualTo(yard)
    }

    @Test
    fun yard_partsFromANewerVersion_becomeTheFirstOnes() {
        val stored = YardEntity(
            backdrop = "Desert",
            fence = "Hedge",
            ground = "Gravel",
            items = """[{"item":"Fountain","column":1,"row":2}]""",
        )

        assertThat(stored.toYard()).isEqualTo(Yard.Default.copy(items = emptyList()))
    }

    @Test
    fun ambience_everyFieldChangedOrNone_readsBackAsItself() {
        val several = Ambience(
            effects = setOf(HouseEffect.Snow, HouseEffect.Steam),
            strength = EffectStrength.Light,
            time = HouseTime.Dusk,
            changesDaily = true,
        )

        assertThat(several.toEntity(updatedAt = 0).toAmbience()).isEqualTo(several)
        assertThat(
            Ambience.Default.toEntity(updatedAt = 0).toAmbience(),
        ).isEqualTo(Ambience.Default)
    }

    @Test
    fun ambience_choicesFromANewerVersion_areLeftOut() {
        val ambience =
            AmbienceEntity(effects = "Aurora", strength = "Wild", time = "Noon").toAmbience()

        assertThat(ambience.effects).isEmpty()
        assertThat(ambience.strength).isEqualTo(EffectStrength.Normal)
        assertThat(ambience.time).isNull()
    }
}

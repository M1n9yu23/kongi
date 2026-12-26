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

package com.debugyu.kongi.ui.house

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import org.junit.jupiter.api.Test

internal class SmallCabinSceneTest {

    @Test
    fun furnishedFloorRows_startingRoom_endsRightBelowTheRug() {
        assertThat(Cabin.Default.furnishedFloorRows).isEqualTo(33)
    }

    @Test
    fun furnishedFloorRows_emptyRoom_isAsHighAsWithTheRug() {
        assertThat(Cabin.Default.copy(furniture = emptyList()).furnishedFloorRows).isEqualTo(33)
    }

    @Test
    fun furnishedFloorRows_tableFartherForward_showsAllOfIt() {
        val room = Cabin.Default.put(PlacedFurniture(Furniture.TeaTable, column = 118, row = 38))

        assertThat(room.furnishedFloorRows).isEqualTo(40)
    }

    @Test
    fun furnishedFloorRows_tableAtTheVeryFront_endsWithTheFloor() {
        val room = Cabin.Default.put(PlacedFurniture(Furniture.TeaTable, column = 118, row = 43))

        assertThat(room.furnishedFloorRows).isEqualTo(SceneFrame.CABIN_FLOOR_ROWS)
    }
}

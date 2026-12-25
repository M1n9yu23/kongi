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
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.EnumSource

internal class EffectVisibilityTest {

    @ParameterizedTest(name = "in {0}: {1}")
    @CsvSource(
        "Morning, true",
        "Day, true",
        "Dusk, true",
        "Night, false",
        "Cloudy, false",
        "Misty, false",
    )
    fun sunDust_shows_onlyWhileTheSunDoes(light: SceneLight, isSeen: Boolean) {
        val conditions = SceneConditions(light)

        assertThat(conditions.canShow(HouseEffect.SunDust, Cabin.Default)).isEqualTo(isSeen)
    }

    @Test
    fun steam_stoveOrTeaTable_isEnough() {
        val withTable = Cabin.Default.putAway(Furniture.Stove)
        val withNeither = withTable.putAway(Furniture.TeaTable)

        assertThat(Conditions.canShow(HouseEffect.Steam, withTable)).isTrue()
        assertThat(Conditions.canShow(HouseEffect.Steam, withNeither)).isFalse()
    }

    @ParameterizedTest
    @EnumSource(SceneLight::class)
    fun outdoorEffects_show_inAnyLight(light: SceneLight) {
        val empty = Cabin.Default.copy(furniture = emptyList())

        HouseEffect.outdoors.forEach {
            assertThat(SceneConditions(light).canShow(it, empty)).isTrue()
        }
    }

    private companion object {
        val Conditions = SceneConditions(SceneLight.Day)
    }
}

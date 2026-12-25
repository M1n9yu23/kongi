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
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseTime
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.LocalDateTime

internal class AmbienceToSceneConditionsTest {

    @ParameterizedTest(name = "{0}:59 is {1}, an hour later {2}")
    @CsvSource(
        "5, Night, Morning",
        "8, Morning, Day",
        "16, Day, Dusk",
        "19, Dusk, Night",
        "23, Night, Night",
    )
    fun light_clearAir_changesOnTheHour(hour: Int, before: SceneLight, after: SceneLight) {
        val lastMinute = Winter.withHour(hour).withMinute(59)

        assertThat(Ambience.Default.toSceneConditions(lastMinute).light).isEqualTo(before)
        assertThat(Ambience.Default.toSceneConditions(lastMinute.plusMinutes(1)).light)
            .isEqualTo(after)
    }

    @ParameterizedTest(name = "{0} at {1}:00 is {2}")
    @CsvSource(
        "Rain, 7, Cloudy",
        "Rain, 12, Cloudy",
        "Rain, 18, Dusk",
        "Rain, 22, Night",
        "Snow, 12, Cloudy",
        "Snow, 22, Night",
        "Fog, 7, Misty",
        "Fog, 12, Misty",
        "Fog, 22, Night",
        "Petals, 12, Day",
    )
    fun light_weather_coversOnlyADaytimeSky(effect: HouseEffect, hour: Int, light: SceneLight) {
        val air = Ambience(setOf(effect), EffectStrength.Normal)

        assertThat(air.toSceneConditions(Winter.withHour(hour)).light).isEqualTo(light)
    }

    @Test
    fun light_rainAndFogTogether_isCloudy() {
        val air = Ambience(setOf(HouseEffect.Fog, HouseEffect.Rain), EffectStrength.Normal)

        assertThat(air.toSceneConditions(Winter).light).isEqualTo(SceneLight.Cloudy)
    }

    @ParameterizedTest(name = "month {0}: {1}")
    @CsvSource("2, false", "3, true", "5, true", "6, false")
    fun spring_lastsFromMarchToMay(month: Int, spring: Boolean) {
        val conditions = Ambience.Default.toSceneConditions(Winter.withMonth(month))

        assertThat(conditions.spring).isEqualTo(spring)
    }

    @Test
    fun effects_andTheirStrength_areKept() {
        val air = Ambience(setOf(HouseEffect.Fireflies, HouseEffect.Steam), EffectStrength.Strong)

        val conditions = air.toSceneConditions(Winter)

        assertThat(conditions.effects).isEqualTo(air.effects)
        assertThat(conditions.strength).isEqualTo(air.strength)
    }

    @ParameterizedTest(name = "kept at {0} is {1} at noon and at midnight")
    @CsvSource("Morning, Morning", "Day, Day", "Dusk, Dusk", "Night, Night")
    fun light_timeChosen_isTheSameAtAnyHour(time: HouseTime, light: SceneLight) {
        val air = Ambience.Default.copy(time = time)

        assertThat(air.toSceneConditions(Winter).light).isEqualTo(light)
        assertThat(air.toSceneConditions(Winter.withHour(0)).light).isEqualTo(light)
    }

    @Test
    fun light_rainAtAChosenTime_stillCloudsTheDayOver() {
        val rain = Ambience(setOf(HouseEffect.Rain), EffectStrength.Normal, time = HouseTime.Day)

        assertThat(rain.toSceneConditions(Winter.withHour(23)).light).isEqualTo(SceneLight.Cloudy)
    }

    @Test
    fun effects_changingDaily_areThoseOfTheDayAndSetTheLight() {
        val air = Ambience.Default.copy(changesDaily = true)
        val days = List(HouseEffect.outdoors.size) { Winter.plusDays(it.toLong()) }

        days.forEach { noon ->
            val conditions = air.toSceneConditions(noon)
            val todays = HouseEffect.ofTheDay(noon.toLocalDate())
            assertThat(conditions.effects).isEqualTo(setOf(todays))
            assertThat(conditions.light)
                .isEqualTo(
                    Ambience.Default.copy(effects = setOf(todays)).toSceneConditions(noon).light,
                )
        }
    }

    private companion object {
        val Winter: LocalDateTime = LocalDateTime.of(2026, 12, 25, 12, 0)
    }
}

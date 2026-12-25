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

package com.debugyu.kongi.domain.house.model

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotEqualTo
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class AmbienceTest {

    private val today = LocalDate.of(2026, 12, 25)
    private val todays = HouseEffect.ofTheDay(today)
    private val other = HouseEffect.outdoors.first { it != todays }

    @Test
    fun ofTheDay_asManyDaysAsEffects_bringsEachOutdoorOneOnce() {
        val days = HouseEffect.outdoors.indices.map { today.plusDays(it.toLong()) }

        assertThat(days.map(HouseEffect::ofTheDay))
            .containsExactlyInAnyOrder(*HouseEffect.outdoors.toTypedArray())
    }

    @Test
    fun ofTheDay_overAYear_isNeverTheSameTwoDaysInARow() {
        repeat(366) { day ->
            val date = today.plusDays(day.toLong())
            assertThat(HouseEffect.ofTheDay(date.plusDays(1)))
                .isNotEqualTo(HouseEffect.ofTheDay(date))
        }
    }

    @Test
    fun ofTheDay_beforeTheEpoch_isStillAnEffect() {
        assertThat(HouseEffect.ofTheDay(LocalDate.of(1969, 12, 30)).isIndoors).isFalse()
    }

    @Test
    fun effectsOn_chosenByHand_areTheSameEveryDay() {
        val air = airOf(HouseEffect.Rain, HouseEffect.Steam)

        assertThat(air.effectsOn(today)).isEqualTo(air.effects)
        assertThat(air.effectsOn(today.plusDays(1))).isEqualTo(air.effects)
    }

    @Test
    fun effectsOn_changingDaily_replacesOnlyTheOutdoorOnes() {
        val air = airOf(other, HouseEffect.Steam).copy(changesDaily = true)

        assertThat(air.effectsOn(today)).containsExactlyInAnyOrder(todays, HouseEffect.Steam)
    }

    @Test
    fun changesDaily_turnedOffAgain_bringsBackWhatTheUserChose() {
        val air = airOf(other)

        val back = air.copy(changesDaily = true).copy(changesDaily = false)

        assertThat(back.effectsOn(today)).containsExactlyInAnyOrder(other)
    }

    @Test
    fun toggled_twice_isAsBefore() {
        val air = airOf(HouseEffect.Rain)

        val on = air.toggled(HouseEffect.Snow, today)

        assertThat(on.effects).containsExactlyInAnyOrder(HouseEffect.Rain, HouseEffect.Snow)
        assertThat(on.toggled(HouseEffect.Snow, today)).isEqualTo(air)
    }

    /** What the user sees is the effect of the day, not what they had chosen before. */
    @Test
    fun toggled_outdoorEffectWhileChangingDaily_addsToWhatTheDayBrought() {
        val air = airOf(HouseEffect.Steam).copy(changesDaily = true)

        val toggled = air.toggled(other, today)

        assertThat(toggled.changesDaily).isFalse()
        assertThat(toggled.effects).containsExactlyInAnyOrder(todays, other, HouseEffect.Steam)
    }

    @Test
    fun toggled_theEffectOfTheDay_turnsItOff() {
        val toggled = airOf().copy(changesDaily = true).toggled(todays, today)

        assertThat(toggled).isEqualTo(airOf())
    }

    @Test
    fun toggled_indoorEffectWhileChangingDaily_keepsChanging() {
        val toggled = airOf(other).copy(changesDaily = true).toggled(HouseEffect.Steam, today)

        assertThat(toggled.changesDaily).isTrue()
        assertThat(toggled.effects).containsExactlyInAnyOrder(other, HouseEffect.Steam)
    }

    private fun airOf(vararg effects: HouseEffect) =
        Ambience(effects.toSet(), EffectStrength.Normal)
}

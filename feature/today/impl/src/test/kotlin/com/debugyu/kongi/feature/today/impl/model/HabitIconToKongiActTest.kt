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

package com.debugyu.kongi.feature.today.impl.model

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.ui.pet.KongiAct
import org.junit.jupiter.api.Test

internal class HabitIconToKongiActTest {

    /** Written out on its own, since a swapped pair is not something the code could notice. */
    @Test
    fun toKongiAct_everyIcon_isTheActPeopleExpect() {
        val expected = mapOf(
            HabitIcon.BAMBOO to null,
            HabitIcon.WATER to KongiAct.Drink,
            HabitIcon.BOOK to KongiAct.Read,
            HabitIcon.RUN to KongiAct.Exercise,
            HabitIcon.DUMBBELL to KongiAct.Exercise,
            HabitIcon.STRETCH to KongiAct.Exercise,
            HabitIcon.MOON to KongiAct.Sleep,
            HabitIcon.SUN to null,
            HabitIcon.PILL to KongiAct.Drink,
            HabitIcon.TOOTHBRUSH to KongiAct.BrushTeeth,
            HabitIcon.BROOM to KongiAct.Sweep,
            HabitIcon.APPLE to null,
            HabitIcon.PENCIL to KongiAct.Write,
            HabitIcon.COIN to KongiAct.Write,
            HabitIcon.MUSIC to KongiAct.Listen,
            HabitIcon.HEART to null,
        )

        assertThat(HabitIcon.entries.associateWith { it.toKongiAct() }).isEqualTo(expected)
    }

    @Test
    fun toKongiAct_everyActButEatingSnacks_isWhatKongiDoesForSomeIcon() {
        val followed = HabitIcon.entries.mapNotNull { it.toKongiAct() }.toSet()

        assertThat(KongiAct.entries.filterNot { it.isEating } - followed).isEmpty()
    }
}

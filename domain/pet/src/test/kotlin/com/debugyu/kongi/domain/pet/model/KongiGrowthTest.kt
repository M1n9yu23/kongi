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

package com.debugyu.kongi.domain.pet.model

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

internal class KongiGrowthTest {

    @Test
    fun of_noMilestones_takesStageFromLeaves() {
        val growth = KongiGrowth.of(bambooLeaves = 31, milestones = emptyList())

        assertThat(growth.stage).isEqualTo(KongiStage.Little)
        assertThat(growth.nextStage).isEqualTo(KongiStage.Young)
        assertThat(growth.bambooLeavesToNextStage).isEqualTo(59)
    }

    @Test
    fun of_leavesFellBelowRecordedStage_keepsRecordedStage() {
        val milestones = listOf(
            GrowthMilestone(KongiStage.Baby, TODAY.minusDays(20)),
            GrowthMilestone(KongiStage.Little, TODAY.minusDays(5)),
        )

        val growth = KongiGrowth.of(bambooLeaves = 3, milestones = milestones)

        assertThat(growth.stage).isEqualTo(KongiStage.Little)
        assertThat(growth.bambooLeavesToNextStage).isEqualTo(87)
    }

    @Test
    fun of_leavesAheadOfJournal_takesStageFromLeaves() {
        val milestones = listOf(GrowthMilestone(KongiStage.Baby, TODAY))

        val growth = KongiGrowth.of(bambooLeaves = 95, milestones = milestones)

        assertThat(growth.stage).isEqualTo(KongiStage.Young)
    }

    @Test
    fun of_milestonesOutOfOrder_sortsThemByStage() {
        val little = GrowthMilestone(KongiStage.Little, TODAY)
        val baby = GrowthMilestone(KongiStage.Baby, TODAY)

        val growth = KongiGrowth.of(bambooLeaves = 30, milestones = listOf(little, baby))

        assertThat(growth.milestones).containsExactly(baby, little)
    }

    @Test
    fun bambooLeavesToNextStage_whenGrown_isNull() {
        val growth = KongiGrowth.of(bambooLeaves = 250, milestones = emptyList())

        assertThat(growth.nextStage).isNull()
        assertThat(growth.bambooLeavesToNextStage).isNull()
    }
}

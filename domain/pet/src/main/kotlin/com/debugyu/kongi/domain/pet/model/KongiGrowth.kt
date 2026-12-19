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

/**
 * How far Kongi has grown and how far it is from the next stage.
 *
 * [stage] is the higher of the stage [bambooLeaves] reach and the highest stage in [milestones].
 * Bamboo leaves can go down, when the user takes back a check-in or deletes a habit, but a stage
 * once reached stays: that is the promise that Kongi never shrinks.
 *
 * @property bambooLeaves the filled habit days still stored, one leaf each.
 * @property milestones the stages reached so far, in stage order; [KongiStage.Newborn] is not among
 *   them, since Kongi starts there.
 */
data class KongiGrowth(
    val bambooLeaves: Int,
    val stage: KongiStage,
    val milestones: List<GrowthMilestone>,
) {

    /** The stage Kongi grows into next, or null once it is grown. */
    val nextStage: KongiStage? get() = stage.next

    /** The bamboo leaves still missing for [nextStage], or null once Kongi is grown. */
    val bambooLeavesToNextStage: Int?
        get() = nextStage?.let { (it.requiredBambooLeaves - bambooLeaves).coerceAtLeast(0) }

    companion object {
        /** Combines the stored [bambooLeaves] with the recorded [milestones] into Kongi's growth. */
        fun of(bambooLeaves: Int, milestones: List<GrowthMilestone>): KongiGrowth {
            val reached = milestones.maxOfOrNull { it.stage } ?: KongiStage.Newborn
            return KongiGrowth(
                bambooLeaves = bambooLeaves,
                stage = maxOf(KongiStage.forBambooLeaves(bambooLeaves), reached),
                milestones = milestones.sortedBy { it.stage },
            )
        }
    }
}

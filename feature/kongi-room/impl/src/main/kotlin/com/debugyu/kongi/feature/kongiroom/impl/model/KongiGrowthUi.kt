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

package com.debugyu.kongi.feature.kongiroom.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.pet.model.KongiGrowth
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * How many bamboo leaves Kongi has eaten and how far it is from [nextStage], which is null once
 * Kongi is fully grown.
 */
@Immutable
internal data class KongiGrowthUi(val bambooLeaves: Int, val nextStage: NextStageUi?)

/**
 * The stage Kongi grows into next.
 *
 * @property bambooLeavesLeft the leaves still missing, at least one.
 * @property progress how much of the way from the current stage to [stage] the leaves have come,
 *   from 0 to 1. It is 0 while leaves taken back leave Kongi below the stage it keeps.
 */
@Immutable
internal data class NextStageUi(
    val stage: KongiStage,
    val bambooLeavesLeft: Int,
    val progress: Float,
)

internal fun KongiGrowth.toUi(): KongiGrowthUi {
    val next = nextStage ?: return KongiGrowthUi(bambooLeaves, nextStage = null)
    val span = next.requiredBambooLeaves - stage.requiredBambooLeaves
    val gained = (bambooLeaves - stage.requiredBambooLeaves).coerceIn(0, span)
    return KongiGrowthUi(
        bambooLeaves = bambooLeaves,
        nextStage = NextStageUi(
            stage = next,
            bambooLeavesLeft = next.requiredBambooLeaves - bambooLeaves,
            progress = gained.toFloat() / span,
        ),
    )
}

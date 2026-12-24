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

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect

/**
 * The time of day, weather and season a scene is drawn in.
 *
 * @property effects what is in the air. Any of them go together, in any light.
 * @property strength how much there is of each of [effects].
 * @property spring brings up bamboo shoots in front of the bamboo grove.
 */
@Immutable
data class SceneConditions(
    val light: SceneLight,
    val effects: Set<HouseEffect> = emptySet(),
    val strength: EffectStrength = EffectStrength.Normal,
    val spring: Boolean = false,
) {
    /**
     * Whether snow covers the ground, the hills and the tops of things outdoors and the pond is
     * frozen, whatever ground the yard has.
     */
    internal val snowing: Boolean get() = HouseEffect.Snow in effects
}

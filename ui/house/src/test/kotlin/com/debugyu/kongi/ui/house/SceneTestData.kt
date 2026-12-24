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

import androidx.compose.ui.MotionDurationScale
import com.debugyu.kongi.domain.house.model.HouseEffect

/** A device with animations turned off in the system settings. */
internal object AnimationsOff : MotionDurationScale {
    override val scaleFactor: Float = 0f
}

/** The light each effect looks best in. */
internal fun lightFor(effect: HouseEffect): SceneLight = when (effect) {
    HouseEffect.Butterflies, HouseEffect.Petals, HouseEffect.SunDust -> SceneLight.Day
    HouseEffect.Rain, HouseEffect.Snow -> SceneLight.Cloudy
    HouseEffect.Fog -> SceneLight.Misty
    HouseEffect.FallingLeaves -> SceneLight.Dusk
    HouseEffect.Fireflies, HouseEffect.ShootingStars, HouseEffect.Steam -> SceneLight.Night
}

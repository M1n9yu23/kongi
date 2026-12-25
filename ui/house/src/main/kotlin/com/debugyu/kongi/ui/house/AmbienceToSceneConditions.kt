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

import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseTime
import java.time.LocalDateTime
import java.time.Month

/**
 * Returns what this air looks like at [dateTime] on the user's clock.
 *
 * Unless the user keeps the house in one time of day, the light follows the hour and changes only on
 * the hour. Rain and snow cloud a daytime sky over, and fog hides the sun; dusk and night keep their
 * own light in any weather. The effects change at midnight, if they do.
 */
fun Ambience.toSceneConditions(dateTime: LocalDateTime): SceneConditions {
    val effects = effectsOn(dateTime.toLocalDate())
    return SceneConditions(
        light = (time ?: timeAt(dateTime.hour)).lightWith(effects),
        effects = effects,
        strength = strength,
        spring = dateTime.month in Month.MARCH..Month.MAY,
    )
}

private fun timeAt(hour: Int): HouseTime = when (hour) {
    in Hours.MORNING until Hours.DAY -> HouseTime.Morning
    in Hours.DAY until Hours.DUSK -> HouseTime.Day
    in Hours.DUSK until Hours.NIGHT -> HouseTime.Dusk
    else -> HouseTime.Night
}

private fun HouseTime.lightWith(effects: Set<HouseEffect>): SceneLight {
    val clear = when (this) {
        HouseTime.Morning -> SceneLight.Morning
        HouseTime.Day -> SceneLight.Day
        HouseTime.Dusk -> SceneLight.Dusk
        HouseTime.Night -> SceneLight.Night
    }
    return when {
        clear == SceneLight.Dusk || clear == SceneLight.Night -> clear
        HouseEffect.Rain in effects || HouseEffect.Snow in effects -> SceneLight.Cloudy
        HouseEffect.Fog in effects -> SceneLight.Misty
        else -> clear
    }
}

/** The hour each light starts at. Kongi wakes up as the morning begins. */
private object Hours {
    const val MORNING = 6
    const val DAY = 9
    const val DUSK = 17
    const val NIGHT = 20
}

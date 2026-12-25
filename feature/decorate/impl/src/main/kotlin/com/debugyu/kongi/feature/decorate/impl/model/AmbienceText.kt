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

package com.debugyu.kongi.feature.decorate.impl.model

import androidx.annotation.StringRes
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.feature.decorate.impl.R

/** What the effect is called. */
@get:StringRes
internal val HouseEffect.nameRes: Int
    get() = when (this) {
        HouseEffect.Butterflies -> R.string.decorate_effect_butterflies
        HouseEffect.Rain -> R.string.decorate_effect_rain
        HouseEffect.Snow -> R.string.decorate_effect_snow
        HouseEffect.Fog -> R.string.decorate_effect_fog
        HouseEffect.Petals -> R.string.decorate_effect_petals
        HouseEffect.FallingLeaves -> R.string.decorate_effect_falling_leaves
        HouseEffect.Fireflies -> R.string.decorate_effect_fireflies
        HouseEffect.ShootingStars -> R.string.decorate_effect_shooting_stars
        HouseEffect.SunDust -> R.string.decorate_effect_sun_dust
        HouseEffect.Steam -> R.string.decorate_effect_steam
    }

/** What to say of the effect while it is on but there is nothing to see of it. */
@get:StringRes
internal val HouseEffect.unseenRes: Int
    get() = when (this) {
        HouseEffect.SunDust -> R.string.decorate_effect_sun_dust_unseen
        HouseEffect.Steam -> R.string.decorate_effect_steam_unseen
        else -> R.string.decorate_effect_on
    }

@get:StringRes
internal val EffectStrength.labelRes: Int
    get() = when (this) {
        EffectStrength.Light -> R.string.decorate_strength_light
        EffectStrength.Normal -> R.string.decorate_strength_normal
        EffectStrength.Strong -> R.string.decorate_strength_strong
    }

/** The label of a time of day, or of following the clock for null. */
@get:StringRes
internal val HouseTime?.labelRes: Int
    get() = when (this) {
        null -> R.string.decorate_time_clock
        HouseTime.Morning -> R.string.decorate_time_morning
        HouseTime.Day -> R.string.decorate_time_day
        HouseTime.Dusk -> R.string.decorate_time_dusk
        HouseTime.Night -> R.string.decorate_time_night
    }

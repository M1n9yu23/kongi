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

import java.time.LocalDate

/**
 * What the air of Kongi's house is like, in the cabin and the yard alike.
 *
 * @property effects everything the user turned on; empty for still air. See [effectsOn] for what
 *   there is on a day.
 * @property strength how much there is of each effect.
 * @property time the time of day it always is, or null to follow the clock.
 * @property changesDaily whether each day brings an outdoor effect of its own, in place of the
 *   outdoor ones in [effects]. Those are kept for when this is turned off again.
 */
data class Ambience(
    val effects: Set<HouseEffect>,
    val strength: EffectStrength,
    val time: HouseTime? = null,
    val changesDaily: Boolean = false,
) {

    /** Returns everything that happens at once on [date]. */
    fun effectsOn(date: LocalDate): Set<HouseEffect> = if (changesDaily) {
        effects.filterTo(mutableSetOf()) { it.isIndoors } + HouseEffect.ofTheDay(date)
    } else {
        effects
    }

    /**
     * Returns this air after the user turned [effect] on or off on [date].
     *
     * Doing that to an outdoor effect is a choice of one's own, so it ends [changesDaily]. The effect
     * of the day stays on, unless it is the one turned off: only what was tapped changes.
     */
    fun toggled(effect: HouseEffect, date: LocalDate): Ambience = if (effect.isIndoors) {
        copy(effects = effects.toggled(effect))
    } else {
        copy(effects = effectsOn(date).toggled(effect), changesDaily = false)
    }

    private fun Set<HouseEffect>.toggled(effect: HouseEffect): Set<HouseEffect> =
        if (effect in this) this - effect else this + effect

    companion object {
        /** The still air every house starts with. */
        val Default: Ambience = Ambience(effects = emptySet(), strength = EffectStrength.Normal)
    }
}

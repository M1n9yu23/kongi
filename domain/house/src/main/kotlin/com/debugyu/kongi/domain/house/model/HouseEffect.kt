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
 * Something in the air that makes a scene of Kongi's house feel alive. Chosen for the mood it
 * brings, not taken from the real weather.
 *
 * @property isIndoors whether it happens inside the cabin. The others happen in the yard, and are
 *   seen from the cabin through its window.
 * @property hasStrength whether there is more or less of it with another [EffectStrength].
 */
enum class HouseEffect(val isIndoors: Boolean = false, val hasStrength: Boolean = true) {
    /** For a clear day. */
    Butterflies(hasStrength = false),
    Rain,

    /** Falls, and also covers the yard and freezes the pond. */
    Snow,
    Fog,

    /** Cherry petals on the wind. */
    Petals,

    /** Ginkgo, maple and oak leaves on the wind. */
    FallingLeaves,
    Fireflies,
    ShootingStars,

    /** A beam of sunlight from the window with dust floating in it. Needs the sun to be up. */
    SunDust(isIndoors = true),

    /** Rises from the kettle on the stove and from the cup on the tea table. */
    Steam(isIndoors = true, hasStrength = false),
    ;

    companion object {
        /** The ones that happen in the yard. */
        val outdoors: List<HouseEffect> = entries.filterNot { it.isIndoors }

        /**
         * Far enough apart that rain, snow and fog do not come one after the other. Shares no divisor
         * with the number of [outdoors] effects, so that each has its turn.
         */
        private const val DAILY_STEP = 3

        /**
         * Returns the outdoor effect of [date]. Every one has its turn before the first comes back,
         * and it follows from the date alone, so all of the user's devices agree on it.
         */
        fun ofTheDay(date: LocalDate): HouseEffect =
            outdoors[(date.toEpochDay() * DAILY_STEP).mod(outdoors.size)]
    }
}

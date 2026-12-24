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

/**
 * What the air of Kongi's house is like, in the cabin and the yard alike.
 *
 * @property effects everything that happens at once; empty for still air.
 * @property strength how much there is of each of [effects].
 */
data class Ambience(val effects: Set<HouseEffect>, val strength: EffectStrength) {
    companion object {
        /** The still air every house starts with. */
        val Default: Ambience = Ambience(effects = emptySet(), strength = EffectStrength.Normal)
    }
}

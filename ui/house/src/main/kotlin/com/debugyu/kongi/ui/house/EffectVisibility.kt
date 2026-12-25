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

import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.HouseEffect

/**
 * Whether [effect] would be seen in this house in [conditions]: dust floats only in the sunbeam, and
 * steam needs something in [cabin] it can rise from. The others show in any light.
 */
fun SceneConditions.canShow(effect: HouseEffect, cabin: Cabin): Boolean = when (effect) {
    HouseEffect.SunDust -> Sunbeam.isIn(copy(effects = setOf(effect)))
    HouseEffect.Steam -> cabin.steamSources().isNotEmpty()
    else -> true
}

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

package com.debugyu.kongi.feature.decorate.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureUi
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight

/**
 * What the decorate screen shows. [picked] is the piece in [cabin] the user is arranging, and
 * [offer] the one they are asked whether to pay for out of their [leaves]. [purchases] goes up by one
 * each time something was paid for. With [isUnavailable], the room could not be read, and nothing
 * can be changed: saving a change would replace what is stored.
 */
@Immutable
internal data class DecorateState(
    val cabin: Cabin = Cabin.Default,
    val conditions: SceneConditions = SceneConditions(SceneLight.Day),
    val stage: KongiStage = KongiStage.Newborn,
    val mood: KongiMood = KongiMood.Calm,
    val picked: Furniture? = null,
    val furniture: List<FurnitureUi> = emptyList(),
    val leaves: Int = 0,
    val offer: Furniture? = null,
    val purchases: Int = 0,
    val canUndo: Boolean = false,
    val isLoading: Boolean = true,
    val isUnavailable: Boolean = false,
    val userMessage: UiText? = null,
)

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
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.model.DecorateNotice
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight

/**
 * What the decorate screen shows: the place [section] belongs to, over the [items] the section has for
 * it. [ambience] is what the user chose about the air, and [conditions] what comes of it at this hour. [picked] is what the user is arranging there, and [offer] or [snackOffer] what they are asked whether to
 * pay for out of their [leaves]. [purchases] goes up by one each time something was paid for, and
 * [snacksGiven] when that was a snack, the [lastSnack], for Kongi to eat. With
 * [isUnavailable], the house could not be read, and nothing can be changed: saving a change would
 * replace what is stored.
 *
 * [notice] is what screen readers say about the last change, until the user does something else.
 */
@Immutable
internal data class DecorateState(
    val section: DecorateSection = DecorateSection.Furniture,
    val cabin: Cabin = Cabin.Default,
    val yard: Yard = Yard.Default,
    val ambience: Ambience = Ambience.Default,
    val conditions: SceneConditions = SceneConditions(SceneLight.Day),
    val stage: KongiStage = KongiStage.Newborn,
    val mood: KongiMood = KongiMood.Calm,
    val picked: PlaceableItem? = null,
    val notice: DecorateNotice? = null,
    val items: List<HouseItemUi> = emptyList(),
    val leaves: Int = 0,
    val offer: HouseItem? = null,
    val snackOffer: Snack? = null,
    val purchases: Int = 0,
    val snacksGiven: Int = 0,
    val lastSnack: Snack? = null,
    val canUndo: Boolean = false,
    val isLoading: Boolean = true,
    val isUnavailable: Boolean = false,
    val userMessage: UiText? = null,
)

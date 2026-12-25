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

package com.debugyu.kongi.feature.decorate.impl.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.DecorateState
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.effects
import com.debugyu.kongi.feature.decorate.impl.model.unseenRes
import com.debugyu.kongi.ui.house.canShow

/**
 * The effects the section of [state] has, any number of which can be on at once, under what there is
 * to choose about all of them. [above] scrolls with the list.
 */
@Composable
internal fun EffectList(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    above: @Composable () -> Unit = {},
) = TileRows(
    items = state.section.effects,
    keyOf = HouseEffect::name,
    layout = choiceLayout(),
    above = {
        Column {
            above()
            AmbienceControls(
                ambience = state.ambience,
                hasStrength = state.conditions.effects.any { it.hasStrength },
                onAction = onAction,
                modifier = Modifier.padding(top = AppTheme.spacing.itemGap),
            )
        }
    },
) { effect, modifier ->
    EffectTile(
        effect = effect,
        isOn = effect in state.conditions.effects,
        onText = stringResource(state.onTextRes(effect)),
        onClick = { onAction(DecorateAction.OnEffectClick(effect)) },
        modifier = modifier,
    )
}

@StringRes
private fun DecorateState.onTextRes(effect: HouseEffect): Int = when {
    !conditions.canShow(effect, cabin) -> effect.unseenRes
    ambience.changesDaily && !effect.isIndoors -> R.string.decorate_effect_today
    else -> R.string.decorate_effect_on
}

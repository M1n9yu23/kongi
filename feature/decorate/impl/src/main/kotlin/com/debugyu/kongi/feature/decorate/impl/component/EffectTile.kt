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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.EffectPicture
import com.debugyu.kongi.ui.house.PictureFrame

/**
 * An effect to turn on or off, as a framed picture of it over its name. While [isOn], the frame glows
 * and [onText] is under the name after a check mark. There is room for one line of that while it is off
 * too, so that the tiles below stay where they are when it is tapped.
 */
@Composable
internal fun EffectTile(
    effect: HouseEffect,
    isOn: Boolean,
    onText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    val name = stringResource(effect.nameRes)
    PressableSurface(
        onClick = onClick,
        modifier = modifier
            .testTag(EffectTileTags.tileOf(effect))
            .semantics {
                role = Role.Checkbox
                toggleableState = ToggleableState(isOn)
            },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // The name goes with the picture, which is in sight before it when the list scrolls.
            PictureFrame(
                isChosen = isOn,
                lineColor = scheme.outline,
                modifier = Modifier.semantics { contentDescription = name },
            ) {
                EffectPicture(effect)
            }
            Text(
                text = name,
                color = scheme.onBackground,
                style = AppTheme.typography.titleMedium
                    .copy(fontWeight = FontWeight.Normal)
                    .withoutSpareRows(),
                modifier = Modifier
                    .padding(
                        top = EffectTileTokens.NameGap,
                        bottom = EffectTileTokens.StatusGap,
                    )
                    .clearAndSetSemantics {},
            )
            Box {
                CheckedText(
                    text = stringResource(R.string.decorate_effect_on),
                    modifier = Modifier.alpha(0f).clearAndSetSemantics {},
                )
                if (isOn) CheckedText(onText, textAlign = TextAlign.Start)
            }
        }
    }
}

/** Tags tests find the tiles by. */
internal object EffectTileTags {
    fun tileOf(effect: HouseEffect): String = "item_decorate_effect_${effect.name}"
}

private object EffectTileTokens {
    val NameGap = 3.1.dp
    val StatusGap = 0.8.dp
}

@Preview(showBackground = true)
@Composable
private fun EffectTilePreview() = AppTheme {
    Row {
        listOf(false, true).forEach { isOn ->
            EffectTile(
                effect = HouseEffect.Rain,
                isOn = isOn,
                onText = stringResource(R.string.decorate_effect_on),
                onClick = {},
                modifier = Modifier.width(180.dp),
            )
        }
    }
}

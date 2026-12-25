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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelOptionTile
import com.debugyu.kongi.core.designsystem.component.PixelSwitchRow
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.labelRes

/**
 * What there is to choose about the air of the house as a whole: the time of day, how much there is of
 * the effects, and whether they change every day. How much is greyed out unless [hasStrength], when
 * nothing that is on comes in more than one strength.
 */
@Composable
internal fun AmbienceControls(
    ambience: Ambience,
    hasStrength: Boolean,
    onAction: (DecorateAction) -> Unit,
    modifier: Modifier = Modifier,
) = Column(
    modifier = modifier.padding(horizontal = AppTheme.spacing.screenMargin),
    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
) {
    Choice(R.string.decorate_time) {
        (listOf(null) + HouseTime.entries).forEach { time ->
            Option(
                label = stringResource(time.labelRes),
                description = stringResource(
                    if (time == null) R.string.decorate_time_clock_description else time.labelRes,
                ),
                isSelected = time == ambience.time,
                onClick = { onAction(DecorateAction.OnTimeClick(time)) },
                modifier = Modifier.testTag(AmbienceControlsTags.optionOf(time)),
            )
        }
    }
    Choice(R.string.decorate_strength) {
        EffectStrength.entries.forEach { strength ->
            val label = stringResource(strength.labelRes)
            Option(
                label = label,
                description = label,
                isSelected = strength == ambience.strength,
                onClick = { onAction(DecorateAction.OnStrengthClick(strength)) },
                modifier = Modifier.testTag(AmbienceControlsTags.optionOf(strength)),
                enabled = hasStrength,
            )
        }
    }
    PixelSwitchRow(
        text = stringResource(R.string.decorate_daily),
        description = stringResource(R.string.decorate_daily_description),
        checked = ambience.changesDaily,
        onCheckedChange = { onAction(DecorateAction.OnDailyChange(it)) },
        modifier = Modifier.testTag(AmbienceControlsTags.SWITCH_DAILY),
    )
}

/** Its name in front of the options, which go on in the next line where there is no room for all. */
@Composable
private fun Choice(@StringRes nameRes: Int, options: @Composable () -> Unit) = FlowRow(
    modifier = Modifier.fillMaxWidth().selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
    itemVerticalAlignment = Alignment.CenterVertically,
) {
    Text(
        text = stringResource(nameRes),
        color = AppTheme.colorScheme.onBackground,
        style = AppTheme.typography.bodyLarge,
        modifier = Modifier.padding(end = AppTheme.spacing.itemGap),
    )
    options()
}

@Composable
private fun Option(
    label: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = PixelOptionTile(
    selected = isSelected,
    onClick = onClick,
    contentDescription = description,
    modifier = modifier,
    enabled = enabled,
) {
    val scheme = AppTheme.colorScheme
    Text(
        text = label,
        color = when {
            !enabled -> scheme.onSurfaceVariant
            isSelected -> scheme.onPrimary
            else -> scheme.onSurface
        },
        style = AppTheme.typography.labelLarge,
        maxLines = 1,
    )
}

/** Tags tests find the controls by. */
internal object AmbienceControlsTags {
    const val SWITCH_DAILY = "switch_decorate_daily"

    fun optionOf(time: HouseTime?): String = "btn_decorate_time_${time?.name ?: "Clock"}"

    fun optionOf(strength: EffectStrength): String = "btn_decorate_strength_${strength.name}"
}

@Preview(showBackground = true, widthDp = 411)
@Composable
private fun AmbienceControlsPreview() = AppTheme {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        listOf(true, false).forEach { hasStrength ->
            AmbienceControls(
                ambience = Ambience.Default.copy(changesDaily = hasStrength),
                hasStrength = hasStrength,
                onAction = {},
            )
        }
    }
}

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

package com.debugyu.kongi.feature.habitdetail.impl.component

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.debugyu.kongi.core.designsystem.component.PixelCheckbox
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelNumberField
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitdetail.impl.R
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDayUi
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * What is recorded for [day], ready to change: its date, then a box to tick for a habit done once
 * a day, or a number to type over between a minus and a plus button. The controls go under the
 * date when both do not fit side by side.
 *
 * Every change is reported at once; there is nothing to save. It scrolls itself into view when
 * another day is picked, but not when the screen comes back with the same one.
 */
@Composable
internal fun HabitDayEditor(
    day: HabitDayUi,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(day.date, locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, DAY_SKELETON)
        DateTimeFormatter.ofPattern(pattern, locale).format(day.date)
    }
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(rememberBroughtIntoView(day.date)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = date,
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.bodyLarge,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (day.target == 1) {
            PixelCheckbox(
                checked = day.isFilled,
                onCheckedChange = { checked -> if (checked) onAdd() else onRemove() },
                modifier = Modifier
                    .testTag(HabitDayEditorTags.BTN_DAY_CHECK)
                    .semantics { contentDescription = date },
            )
        } else {
            // A new day starts with a number of its own, not with what was being typed for the last.
            key(day.date) { DayCount(day, onAdd, onRemove, onCountChange) }
        }
    }
}

@Composable
private fun DayCount(
    day: HabitDayUi,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onCountChange: (Int) -> Unit,
) {
    // The number field shows a count changed by a button only once it is not being typed in.
    val focusManager = LocalFocusManager.current
    val countText =
        pluralStringResource(R.plurals.habit_detail_day_count, day.target, day.count, day.target)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
    ) {
        PixelIconButton(
            icon = AppIcons.Remove,
            contentDescription = stringResource(R.string.habit_detail_day_remove),
            onClick = {
                focusManager.clearFocus()
                onRemove()
            },
            enabled = day.count > 0,
        )
        PixelNumberField(
            value = day.count,
            onValueChange = onCountChange,
            range = 0..day.target,
            label = stringResource(R.string.habit_detail_day_count_label),
        )
        Text(
            text = stringResource(R.string.habit_detail_day_target, day.target),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleLarge,
            modifier = Modifier.semantics {
                contentDescription = countText
                liveRegion = LiveRegionMode.Polite
            },
        )
        PixelIconButton(
            icon = AppIcons.Add,
            contentDescription = stringResource(R.string.habit_detail_day_add),
            onClick = {
                focusManager.clearFocus()
                onAdd()
            },
            enabled = !day.isFilled,
        )
    }
}

/** A requester that scrolls to its node once for each new [date], also across recreation. */
@Composable
private fun rememberBroughtIntoView(date: LocalDate): BringIntoViewRequester {
    val requester = remember { BringIntoViewRequester() }
    var shownDay by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(date) {
        if (shownDay != date.toEpochDay()) {
            shownDay = date.toEpochDay()
            requester.bringIntoView()
        }
    }
    return requester
}

/** Tags tests find the controls by. */
internal object HabitDayEditorTags {
    const val BTN_DAY_CHECK = "btn_day_check"
}

/** A day with its weekday, such as "Friday, December 11". */
private const val DAY_SKELETON = "MMMMdEEEE"

@Composable
private fun HabitDayEditorPreview(count: Int, target: Int) = AppTheme {
    PixelPanel {
        HabitDayEditor(
            day = HabitDayUi(LocalDate.of(2026, 12, 11), count, target),
            onAdd = {},
            onRemove = {},
            onCountChange = {},
        )
    }
}

@Preview(name = "Once a day", widthDp = 360)
@Composable
private fun OnceADayPreview() = HabitDayEditorPreview(count = 1, target = 1)

@Preview(name = "Many times a day", widthDp = 360)
@Composable
private fun ManyTimesADayPreview() = HabitDayEditorPreview(count = 12, target = 99)

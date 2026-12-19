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

package com.debugyu.kongi.feature.kongiroom.impl.component

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.kongiroom.impl.R
import com.debugyu.kongi.feature.kongiroom.impl.model.GrowthJournalEntryUi
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Kongi's growth journal under its heading: one line per stage reached, from the day Kongi was
 * adopted, each with the date it happened. A date in another year than [today] shows its year.
 * Each line is read out as one item.
 */
@Composable
internal fun GrowthJournalPanel(
    journal: List<GrowthJournalEntryUi>,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = stringResource(R.string.kongi_room_journal),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        PixelPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
                journal.forEach { entry -> JournalLine(entry, today) }
            }
        }
    }
}

@Composable
private fun JournalLine(entry: GrowthJournalEntryUi, today: LocalDate) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = stringResource(entry.stage.journalRes),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = rememberJournalDate(entry.date, today),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodyMedium,
        )
    }
}

/** [date] as the locale writes a day of the month, with the year only outside [today]'s year. */
@Composable
private fun rememberJournalDate(date: LocalDate, today: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val skeleton = if (date.year == today.year) DAY_SKELETON else DAY_WITH_YEAR_SKELETON
    return remember(date, skeleton, locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, skeleton)
        date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}

@get:StringRes
private val KongiStage.journalRes: Int
    get() = when (this) {
        KongiStage.Newborn -> R.string.kongi_room_journal_adopted
        KongiStage.Baby -> R.string.kongi_room_journal_baby
        KongiStage.Little -> R.string.kongi_room_journal_little
        KongiStage.Young -> R.string.kongi_room_journal_young
        KongiStage.Grown -> R.string.kongi_room_journal_grown
    }

/** Month name and day, such as "March 2". */
private const val DAY_SKELETON = "MMMMd"

/** Year, month name and day, such as "March 2, 2026". */
private const val DAY_WITH_YEAR_SKELETON = "yMMMMd"

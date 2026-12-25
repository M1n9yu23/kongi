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

package com.debugyu.kongi.feature.postcard.impl.component

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.postcard.impl.R
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import com.debugyu.kongi.ui.postcard.nameRes
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * That [postcard] came from Kongi, or, when [isArrival] is false, just where it is from, and the week
 * it is about, with its year unless that is this year.
 */
@Composable
internal fun PostcardHeading(
    postcard: PostcardUi,
    kongiName: String,
    today: LocalDate,
    isArrival: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isArrival) {
                stringResource(R.string.postcard_title, kongiName)
            } else {
                stringResource(R.string.postcard_title_kept, stringResource(postcard.place.nameRes))
            },
            color = AppTheme.colorScheme.onBackground,
            style = AppTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = weekText(postcard.firstDay, postcard.lastDay, today),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun weekText(firstDay: LocalDate, lastDay: LocalDate, today: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val (first, last) = remember(firstDay, lastDay, locale) {
        val lastSkeleton = if (firstDay.month == lastDay.month) DAY else MONTH_AND_DAY
        firstDay.format(MONTH_AND_DAY, locale) to lastDay.format(lastSkeleton, locale)
    }
    return if (lastDay.year == today.year) {
        stringResource(R.string.postcard_week, first, last)
    } else {
        stringResource(
            R.string.postcard_week_other_year,
            first,
            last,
            firstDay.year,
            lastDay.year,
        )
    }
}

private fun LocalDate.format(skeleton: String, locale: Locale): String =
    format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))

private const val MONTH_AND_DAY = "MMMMd"
private const val DAY = "d"

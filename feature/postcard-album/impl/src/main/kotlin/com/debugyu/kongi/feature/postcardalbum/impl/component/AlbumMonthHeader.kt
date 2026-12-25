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

package com.debugyu.kongi.feature.postcardalbum.impl.component

import android.text.format.DateFormat
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * The name of [month] over its postcards, with the year [withYear]. With [hasLine], a line across the
 * screen sets it off from the month above, over the margins and past a camera cutout.
 */
@Composable
internal fun AlbumMonthHeader(
    month: YearMonth,
    withYear: Boolean,
    hasLine: Boolean,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val name = remember(month, withYear, locale) {
        val skeleton = if (withYear) MONTH_AND_YEAR else MONTH
        val pattern = DateFormat.getBestDateTimePattern(locale, skeleton)
        month.atDay(1).format(DateTimeFormatter.ofPattern(pattern, locale))
    }
    val lineColor = AppTheme.colorScheme.outlineVariant
    val unit = AppTheme.spacing.uiPixel
    Text(
        text = name,
        color = AppTheme.colorScheme.onBackground,
        style = AppTheme.typography.titleMedium,
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (!hasLine) return@drawBehind
                // The list cuts it off at its own edges.
                drawRect(
                    color = lineColor,
                    topLeft = Offset(-size.width, 0f),
                    size = Size(3 * size.width, PixelScale.unitPx(unit, this).toFloat()),
                )
            }
            .padding(top = HeaderTokens.TopPadding)
            .semantics { heading() },
    )
}

private const val MONTH = "LLLL"
private const val MONTH_AND_YEAR = "yLLLL"

private object HeaderTokens {
    val TopPadding = 8.dp
}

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

package com.debugyu.kongi.feature.homewidget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min

/** How the today widget shares its room between Kongi and today's habits. */
internal sealed interface TodayWidgetLayout {

    /** Kongi and how today is going, with no room left to tick a habit off. */
    data object SummaryOnly : TodayWidgetLayout

    /** The habits to the right of Kongi, which takes up to [summary]. */
    data class ListBeside(val summary: DpSize, val showsIcons: Boolean) : TodayWidgetLayout

    /** The habits under Kongi, which takes up to [summaryHeight] and the full width. */
    data class ListBelow(val summaryHeight: Dp, val showsIcons: Boolean) : TodayWidgetLayout
}

/**
 * Picks the layout for the room inside the frame, [content], when the widget's text is [textSize]
 * tall at the user's font size.
 *
 * The list goes beside Kongi when both fit, so that it gets the full height, and under it on a
 * tall, narrow widget. It is left out rather than squeezed: a habit whose name cannot be read is
 * easy to tick off by mistake. The habits' icons give way first, since the names say the same.
 */
internal fun todayWidgetLayout(content: DpSize, textSize: Dp): TodayWidgetLayout {
    val nameWidth = textSize * LayoutTokens.NAME_MIN_CHARACTERS
    val plainRowWidth = nameWidth + WidgetHabitListTokens.CheckboxRoom
    val iconRowWidth = plainRowWidth + WidgetHabitListTokens.IconRoom

    val summaryWidth = max(
        max(LayoutTokens.SummaryMinWidth, textSize * LayoutTokens.SUMMARY_MIN_CHARACTERS),
        (content.width * LayoutTokens.SUMMARY_WIDTH_SHARE)
            .coerceAtMost(LayoutTokens.SummaryMaxWidth),
    )
    val widthBeside = content.width - summaryWidth - LayoutTokens.ListGap
    if (widthBeside >= plainRowWidth) {
        // On a tall widget Kongi stays close to its line instead of spreading over the height.
        val height = min(content.height, summaryWidth * LayoutTokens.SUMMARY_HEIGHT_TO_WIDTH)
        return TodayWidgetLayout.ListBeside(
            summary = DpSize(summaryWidth, height),
            showsIcons = widthBeside >= iconRowWidth,
        )
    }

    val summaryHeight = content.height * LayoutTokens.SUMMARY_HEIGHT_SHARE
    val heightBelow = content.height - summaryHeight - LayoutTokens.ListGap
    val rowHeight = max(
        WidgetHabitListTokens.RowMinHeight,
        textSize * LayoutTokens.TALL_ROW_TEXT_SIZES,
    )
    if (content.width >= plainRowWidth && heightBelow >= rowHeight * LayoutTokens.MIN_ROWS_BELOW) {
        return TodayWidgetLayout.ListBelow(
            summaryHeight = summaryHeight,
            showsIcons = content.width >= iconRowWidth,
        )
    }
    return TodayWidgetLayout.SummaryOnly
}

private object LayoutTokens {
    val ListGap = 8.dp

    /** Room for a grown Kongi at the UI pixel. */
    val SummaryMinWidth = 96.dp

    /** Kongi at its largest; a wider column would only move it away from the list. */
    val SummaryMaxWidth = 180.dp
    const val SUMMARY_WIDTH_SHARE = 0.36f
    const val SUMMARY_HEIGHT_TO_WIDTH = 1.75f
    const val SUMMARY_HEIGHT_SHARE = 0.45f

    /** The longest word of the status line in Korean and English, with a little to spare. */
    const val SUMMARY_MIN_CHARACTERS = 5

    /** A name shows at least this many Korean characters on each of its two lines. */
    const val NAME_MIN_CHARACTERS = 4

    /** A name on two lines is about this many text sizes tall. */
    const val TALL_ROW_TEXT_SIZES = 2.4f

    /** Two rows and a half: the cut row shows that the list scrolls. */
    const val MIN_ROWS_BELOW = 2.5f
}

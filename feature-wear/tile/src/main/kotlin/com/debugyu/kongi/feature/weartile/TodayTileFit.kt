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

package com.debugyu.kongi.feature.weartile

import android.os.Build
import android.text.StaticLayout
import android.text.TextPaint
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Something as wide as [widthPx] below the room on the tile, whose lower edge is [bottomPx] under
 * the room.
 */
internal data class BelowRoom(val widthPx: Float, val bottomPx: Float)

/**
 * Returns how high the room can be for everything in [below] to stay on a round screen
 * [diameterPx] across, with the room [topPx] from the top.
 *
 * The lower on the screen, the narrower it is, so a wide or a low line of text takes its place from
 * the room.
 */
internal fun roomHeightOnRoundScreen(
    diameterPx: Float,
    topPx: Float,
    below: List<BelowRoom>,
): Int {
    val radius = diameterPx / 2
    return below.minOf { part ->
        val halfWidth = (part.widthPx / 2).coerceAtMost(radius)
        // As far down as a chord of the circle is still as wide as the part.
        val lowest = radius + sqrt(radius * radius - halfWidth * halfWidth)
        lowest - topPx - part.bottomPx
    }.toInt()
}

/**
 * Returns the lines [text] takes in letters of [textSizePx] within [maxWidthPx], at the top of what
 * is below the room.
 *
 * Lines are [lineHeightPx] high, or higher where a script needs it, as Korean does. The watch sets
 * the text itself, possibly in a font of its own, so leave some space around the lines.
 */
internal fun textLines(
    text: String,
    textSizePx: Float,
    lineHeightPx: Float,
    maxWidthPx: Int,
    maxLines: Int,
): List<BelowRoom> {
    val paint = TextPaint().apply { textSize = textSizePx }
    val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidthPx)
        .setLineSpacing(lineHeightPx - paint.getFontMetricsInt(null), 1f)
        .setIncludePad(false)
        .setMaxLines(maxLines)
        .apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) setUseLineSpacingFromFallbacks(true)
        }
        .build()
    return List(minOf(layout.lineCount, maxLines)) { line ->
        BelowRoom(
            widthPx = ceil(layout.getLineWidth(line)),
            bottomPx = layout.getLineBottom(line).toFloat(),
        )
    }
}

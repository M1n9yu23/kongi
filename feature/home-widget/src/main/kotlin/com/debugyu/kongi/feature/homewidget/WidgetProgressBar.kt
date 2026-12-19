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

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.glance.GlanceModifier
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.unit.ColorProvider
import com.debugyu.kongi.core.pixelart.PixelScale
import kotlin.math.min

/**
 * The app's progress bar for the widget: a framed bar with a stepped corner that fills from the
 * left, [WidgetProgressBarTokens.HEIGHT_UNITS] UI pixels tall and as wide as the today screen's,
 * or [maxWidth] when that is narrower.
 *
 * [fraction] fills the bar with the app's rounding: something done never shows empty and
 * something left never shows full. Built from solid rectangles like [WidgetFrame]. A picture of
 * progress says nothing to a screen reader, so the status line next to it has to.
 */
@Composable
internal fun WidgetProgressBar(fraction: Float, maxWidth: Dp, metrics: WidgetMetrics) {
    val unitPx = metrics.unitPx
    val widthUnits = min(WidgetProgressBarTokens.WIDTH_UNITS, metrics.px(maxWidth) / unitPx)
    if (widthUnits < WidgetProgressBarTokens.MIN_WIDTH_UNITS) return
    val insidePx = (widthUnits - 2) * unitPx
    val filledPx = PixelScale.fillPx(fraction, insidePx, unitPx)
    val unit = metrics.unit
    Column(modifier = GlanceModifier.width(metrics.dp(widthUnits * unitPx))) {
        EdgeRow(unit)
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(unit * (WidgetProgressBarTokens.HEIGHT_UNITS - 2)),
        ) {
            Solid(WidgetColors.line, GlanceModifier.width(unit).fillMaxHeight())
            if (filledPx > 0) {
                Solid(
                    WidgetColors.barFill,
                    GlanceModifier.width(metrics.dp(filledPx)).fillMaxHeight(),
                )
            }
            if (filledPx < insidePx) {
                Solid(WidgetColors.barTrack, GlanceModifier.defaultWeight().fillMaxHeight())
            }
            Solid(WidgetColors.line, GlanceModifier.width(unit).fillMaxHeight())
        }
        EdgeRow(unit)
    }
}

/** The top or bottom line, a unit short at each end for the stepped corner. */
@Composable
private fun EdgeRow(unit: Dp) {
    Row(modifier = GlanceModifier.fillMaxWidth().height(unit)) {
        Spacer(GlanceModifier.width(unit))
        Solid(WidgetColors.line, GlanceModifier.defaultWeight().fillMaxHeight())
        Spacer(GlanceModifier.width(unit))
    }
}

@Composable
private fun Solid(color: ColorProvider, modifier: GlanceModifier = GlanceModifier) {
    Box(modifier = modifier.background(color)) {}
}

internal object WidgetProgressBarTokens {
    /** Six UI pixels tall, frame included, as the app's bar. */
    const val HEIGHT_UNITS = 6

    /** 160 dp, the bar's width under Kongi on the today screen. */
    const val WIDTH_UNITS = 80

    /** The frame on both sides and at least one pixel inside. */
    const val MIN_WIDTH_UNITS = 3
}

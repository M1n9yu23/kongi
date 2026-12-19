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
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.unit.ColorProvider

/**
 * The app's panel frame, filling the widget: a face inside a line one [unit] thick, with corners
 * cut [steps] stairs deep, drawn the way `SteppedFrame` draws it in the app.
 *
 * A launcher draws a widget as remote views, which have no paths, so the frame is built from
 * solid rectangles: a row per stair at the top and the bottom and the sides in between. Each one
 * takes its colour by day and by night, so the frame follows the system's dark theme without the
 * widget being drawn again. Anything placed after it in the same `Box` sits on its face.
 */
@Composable
internal fun WidgetFrame(unit: Dp, steps: Int) {
    Column(modifier = GlanceModifier.fillMaxSize()) {
        for (stair in 0 until steps) StairRow(unit, steps, stair)
        Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
            Solid(WidgetColors.line, GlanceModifier.width(unit).fillMaxHeight())
            Solid(WidgetColors.face, GlanceModifier.defaultWeight().fillMaxHeight())
            Solid(WidgetColors.line, GlanceModifier.width(unit).fillMaxHeight())
        }
        for (stair in steps - 1 downTo 0) StairRow(unit, steps, stair)
    }
}

/**
 * One row of the corners, [stair] rows in from the top or the bottom edge. The top row is the
 * edge line itself; each row below it starts one unit further out, with a unit of line at each
 * end and the face between.
 */
@Composable
private fun StairRow(unit: Dp, steps: Int, stair: Int) {
    Row(modifier = GlanceModifier.fillMaxWidth().height(unit)) {
        val cut = unit * (steps - stair)
        Spacer(GlanceModifier.width(cut))
        if (stair == 0) {
            Solid(WidgetColors.line, GlanceModifier.defaultWeight().fillMaxHeight())
        } else {
            Solid(WidgetColors.line, GlanceModifier.width(unit).fillMaxHeight())
            Solid(WidgetColors.face, GlanceModifier.defaultWeight().fillMaxHeight())
            Solid(WidgetColors.line, GlanceModifier.width(unit).fillMaxHeight())
        }
        Spacer(GlanceModifier.width(cut))
    }
}

@Composable
private fun Solid(color: ColorProvider, modifier: GlanceModifier = GlanceModifier) {
    Box(modifier = modifier.background(color)) {}
}

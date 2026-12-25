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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

/**
 * Buttons of the same width, [gap] apart: side by side when the longest label fits on one line that
 * way, and otherwise one under the other. Together they are as wide as they may be.
 */
@Composable
internal fun EqualWidthButtons(
    gap: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) = Layout(content = content, modifier = modifier) { measurables, constraints ->
    val gapPx = gap.roundToPx()
    val width = constraints.maxWidth
    val share = (width - gapPx * (measurables.size - 1)) / measurables.size
    val isRow = measurables.all { it.maxIntrinsicWidth(Constraints.Infinity) <= share }
    val placeables = measurables.map {
        it.measure(Constraints.fixedWidth(if (isRow) share else width))
    }
    val height = if (isRow) {
        placeables.maxOf { it.height }
    } else {
        placeables.sumOf { it.height } + gapPx * (placeables.size - 1)
    }
    layout(width, height) {
        var next = 0
        placeables.forEach {
            if (isRow) {
                it.placeRelative(next, 0)
                next += share + gapPx
            } else {
                it.placeRelative(0, next)
                next += it.height + gapPx
            }
        }
    }
}

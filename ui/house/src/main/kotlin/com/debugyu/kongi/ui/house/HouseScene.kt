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

package com.debugyu.kongi.ui.house

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Lays out a scene [rows] art pixels high, [floorRows] of them floor, across the width it is given.
 * Given less height than that, it leaves out rows from the top.
 *
 * [picture] returns the picture for the frame that fits that width, and is expected to remember it.
 * [content] is drawn on top.
 *
 * The picture moves only while some of it is on the screen, and stops with the rest of Compose while
 * the app is in the background. With animations turned off or the battery saver on, it rests on its
 * first picture.
 */
@Composable
internal fun HouseScene(
    rows: Int,
    floorRows: Int,
    picture: @Composable (SceneFrame) -> ScenePicture,
    modifier: Modifier = Modifier,
    content: @Composable SceneScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val frame = remember(constraints, rows, floorRows) {
            val whole = SceneFrame(constraints.maxWidth, rows, floorRows)
            if (constraints.hasBoundedHeight) whole.cutTo(constraints.maxHeight) else whole
        }
        val shown = picture(frame)
        val clock = remember { SceneClock() }
        var isVisible by remember { mutableStateOf(false) }
        val isPowerSaving by rememberPowerSaving()
        LaunchedEffect(clock, shown, isVisible, isPowerSaving) {
            when {
                isPowerSaving -> clock.rest()
                isVisible -> clock.run(shown::nextChangeAfter)
            }
        }
        val density = LocalDensity.current
        val scope = remember(frame, density, isPowerSaving) {
            FrameSceneScope(frame, density, isPowerSaving)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { frame.heightPx.toDp() })
                .onVisibilityChanged(minFractionVisible = 0f) { isVisible = it }
                .clipToBounds()
                .drawBehind {
                    val image = shown.at(clock.tick)
                    drawImage(
                        image = image,
                        dstOffset = IntOffset(frame.columnPx(frame.columns.first), 0),
                        dstSize = IntSize(
                            image.width * frame.cellPx,
                            image.height * frame.cellPx,
                        ),
                        filterQuality = FilterQuality.None,
                    )
                },
        ) {
            scope.content()
        }
    }
}

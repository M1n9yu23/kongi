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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Lays out a scene [rows] art pixels high, [floorRows] of them floor, across the width it is given.
 * Given less height than that, it leaves out rows from the top. An art pixel covers at least
 * [minCellPx] device pixels, and the columns [inView] are never cut off at the sides.
 *
 * [picture] returns the picture for the frame that fits that width, and is expected to remember it.
 * [content] is drawn on top, and then once more the parts of the picture that [cover], remembered in
 * the same way, says are closer. While [isBedInUse], the picture shows its bed that way.
 *
 * What [highlight] returns, remembered in the same way, is drawn over all of that, or under
 * [content] if it says so. [overlay] is on top of everything, for controls that act on the scene.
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
    cover: @Composable (SceneFrame) -> SceneCover?,
    modifier: Modifier = Modifier,
    isBedInUse: Boolean = false,
    minCellPx: Int = 1,
    inView: IntRange? = null,
    highlight: @Composable (SceneFrame) -> SceneHighlight? = { null },
    overlay: @Composable SceneScope.() -> Unit = {},
    content: @Composable SceneScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val frame = remember(constraints, rows, floorRows, minCellPx, inView) {
            val whole = SceneFrame(
                widthPx = constraints.maxWidth,
                rowCount = rows,
                floorRows = floorRows,
                minCellPx = minCellPx,
                inView = inView,
            )
            if (constraints.hasBoundedHeight) whole.cutTo(constraints.maxHeight) else whole
        }
        val shown = picture(frame)
        val closer = cover(frame)
        val picked = highlight(frame)
        val clock = remember { SceneClock() }
        var isVisible by remember { mutableStateOf(false) }
        val isPowerSaving by rememberPowerSaving()
        // Not the pictures themselves: while a piece is dragged there is a new one for every place it
        // passes, and a clock that starts over each time would never get to the next tick.
        val rhythms = shown.rhythms + picked?.picture?.rhythms.orEmpty()
        LaunchedEffect(clock, rhythms, isVisible, isPowerSaving) {
            when {
                isPowerSaving -> clock.rest()
                isVisible -> clock.run(rhythms::nextChangeAfter)
            }
        }
        val density = LocalDensity.current
        val scope = remember(frame, density) { FrameSceneScope(frame, density) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { frame.heightPx.toDp() })
                .onVisibilityChanged(minFractionVisible = 0f) { isVisible = it }
                .clipToBounds(),
        ) {
            Box(
                modifier = Modifier.fillMaxSize().drawWithContent {
                    val tick = clock.tick
                    val image = shown.at(tick, isBedInUse, picked?.lamp)
                    drawPart(image, shown.area, frame, shown.area)
                    if (picked?.isUnderContent == true) drawHighlight(picked, frame, tick)
                    drawContent()
                    closer?.at(tick)?.forEach { drawPart(image, shown.area, frame, it) }
                    if (picked?.isUnderContent == false) drawHighlight(picked, frame, tick)
                },
            ) {
                scope.content()
            }
            scope.overlay()
        }
    }
}

private fun DrawScope.drawHighlight(highlight: SceneHighlight, frame: SceneFrame, tick: Int) {
    val picture = highlight.picture
    drawPart(picture.at(tick), picture.area, frame, picture.area)
}

/** Draws the part of [image], a picture of [whole], that [area] covers in its place. */
internal fun DrawScope.drawPart(
    image: ImageBitmap,
    whole: SceneArea,
    frame: SceneFrame,
    area: SceneArea,
) {
    val size = IntSize(area.width, area.height)
    drawImage(
        image = image,
        srcOffset = IntOffset(
            x = area.columns.first - whole.columns.first,
            y = area.rows.first - whole.rows.first,
        ),
        srcSize = size,
        dstOffset = IntOffset(
            x = frame.columnPx(area.columns.first),
            y = frame.rowPx(area.rows.first),
        ),
        dstSize = size * frame.cellPx,
        filterQuality = FilterQuality.None,
    )
}

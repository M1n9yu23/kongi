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

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import com.debugyu.kongi.domain.house.model.Cabin

/**
 * [SmallCabinScene] standing still, as a bitmap [widthPx] device pixels wide, for surfaces drawn
 * outside Compose such as a watch tile.
 *
 * [sitter] is a picture of whoever is at [spot], one pixel per art pixel, with the middle of its
 * lowest row there. Furniture closer than that covers it, and so does the blanket in [bedSpot].
 *
 * Of the [rows], those at the top that do not fit in [maxHeightPx] are left out, but never any of the
 * floor. Show the bitmap at its own size in device pixels; scaled again, the art pixels blur.
 *
 * Paints the whole room, so call it from a background thread.
 */
fun smallCabinBitmap(
    cabin: Cabin,
    conditions: SceneConditions,
    spot: SceneSpot,
    sitter: Bitmap,
    widthPx: Int,
    rows: Int,
    maxHeightPx: Int,
): Bitmap {
    val frame = SceneFrame(
        widthPx = widthPx,
        rowCount = rows,
        floorRows = cabin.furnishedFloorRows,
        minCellPx = SmallCabinTokens.MIN_CELL_PX,
        inView = spot.area.columns,
    ).cutTo(maxHeightPx)
    val room = cabinPicture(cabin, conditions, frame)
        .at(tick = 0, isBedInUse = spot == cabin.bedSpot)
        .asAndroidBitmap()
    val cover = cabin.coverAt(spot)
    val closer = SceneCover(frame, cover.movements) { tick -> draw(cover, tick) }.at(tick = 0)

    val bitmap = Bitmap.createBitmap(widthPx, frame.heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawArt(room, frame.area, frame, frame.area)
    canvas.drawArt(sitter, sitter.areaAt(spot), frame, sitter.areaAt(spot))
    closer.forEach { canvas.drawArt(room, frame.area, frame, it) }
    return bitmap
}

/** Returns where this picture is with the middle of its lowest row at [spot]. */
private fun Bitmap.areaAt(spot: SceneSpot): SceneArea {
    val left = spot.column - width / 2
    return SceneArea(
        columns = left until left + width,
        rows = spot.depth - height + 1..spot.depth,
    )
}

/** Draws the part of [art], a picture of [whole], that [area] covers in its place. */
private fun Canvas.drawArt(art: Bitmap, whole: SceneArea, frame: SceneFrame, area: SceneArea) {
    val left = area.columns.first - whole.columns.first
    val top = area.rows.first - whole.rows.first
    val x = frame.columnPx(area.columns.first)
    val y = frame.rowPx(area.rows.first)
    drawBitmap(
        art,
        Rect(left, top, left + area.width, top + area.height),
        Rect(x, y, x + area.width * frame.cellPx, y + area.height * frame.cellPx),
        Unsmoothed,
    )
}

/** Keeps the edges of the art pixels sharp. */
private val Unsmoothed = Paint().apply {
    isAntiAlias = false
    isFilterBitmap = false
}

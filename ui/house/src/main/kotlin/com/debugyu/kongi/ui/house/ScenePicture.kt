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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * A scene as an image, one pixel per art pixel and as large as [frame] needs, that is brought up to
 * date in place as time passes.
 *
 * [paint] paints the whole scene as it is at a tick on whatever canvas it is given, with someone in
 * its bed or not. After the first picture it is only asked for the parts [movements] say have
 * changed and for the [bed], on a canvas of that size, because painting all of it for every picture
 * would take the main thread several times as long. Effects fill the whole picture and change with
 * every tick, so they are kept out of it: they are painted over a copy.
 */
internal class ScenePicture(
    private val frame: SceneFrame,
    private val tables: SceneTables,
    movements: List<Movement>,
    effects: ((SceneCanvas) -> EffectPainter)?,
    bed: SceneArea? = null,
    private val paint: SceneCanvas.(tick: Int, isBedInUse: Boolean) -> Unit,
) {
    private val movements = movements.mapNotNull { it.within(frame.columns, frame.rows) }
    private val bed = bed?.within(frame.columns, frame.rows)
    private val whole = SceneArea(frame.columns, frame.rows)
    private val canvas = SceneCanvas(frame.columns, frame.rows)
    private val effects = effects?.invoke(canvas)
    private val bitmap = Bitmap.createBitmap(canvas.width, canvas.height, Bitmap.Config.ARGB_8888)
    private val image = bitmap.asImageBitmap()

    /** The scene without its effects. */
    private var pixels = IntArray(0)

    /** The scene with its effects, or the same array as [pixels] when it has none. */
    private var shown = pixels
    private var shownTick: Int? = null
    private var isShownInUse = false

    /**
     * Returns the picture at [tick], with the bed ready for someone to lie in it while [isBedInUse].
     * The same image each time, so draw it before the next call.
     */
    fun at(tick: Int, isBedInUse: Boolean = false): ImageBitmap {
        val earlier = shownTick
        val bedChanged = isBedInUse != isShownInUse
        if (tick == earlier && !bedChanged) return image
        isShownInUse = isBedInUse
        if (earlier == null) {
            paintAll(tick)
        } else {
            movements.forEach { if (it.hasMoved(earlier, tick)) repaint(it.area, tick) }
            if (bedChanged) bed?.let { repaint(it, tick) }
        }
        effects?.let { painter ->
            pixels.copyInto(shown)
            painter.drawOn(shown, tick)
            show(whole)
        }
        shownTick = tick
        return image
    }

    /** Returns the first tick after [tick] at which the picture changes, or null if it never does. */
    fun nextChangeAfter(tick: Int): Int? =
        if (effects != null) tick + 1 else movements.minOfOrNull { it.nextChangeAfter(tick) }

    private fun paintAll(tick: Int) {
        canvas.paint(tick, isShownInUse)
        pixels = canvas.toPixels(tables)
        shown = if (effects == null) pixels else IntArray(pixels.size)
        show(whole)
    }

    private fun repaint(area: SceneArea, tick: Int) {
        val part = SceneCanvas(area.columns, area.rows)
        part.paint(tick, isShownInUse)
        canvas.draw(part)
        val changed = part.toPixels(tables)
        for (row in part.rows) {
            val start = part.indexOf(part.columns.first, row)
            changed.copyInto(
                destination = pixels,
                destinationOffset = canvas.indexOf(part.columns.first, row),
                startIndex = start,
                endIndex = start + part.width,
            )
        }
        if (effects == null) show(area)
    }

    private fun show(area: SceneArea) = bitmap.setPixels(
        shown,
        canvas.indexOf(area.columns.first, area.rows.first),
        canvas.width,
        area.columns.first - frame.columns.first,
        area.rows.first - frame.rows.first,
        area.width,
        area.height,
    )
}

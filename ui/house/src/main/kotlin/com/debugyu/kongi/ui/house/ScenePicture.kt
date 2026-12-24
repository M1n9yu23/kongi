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
 * [paint] paints the whole scene as it is at a tick on whatever canvas it is given. After the first
 * picture it is only asked for the parts [movements] say have changed, on a canvas of that size,
 * because painting all of it for every picture would take the main thread several times as long.
 * Effects fill the whole picture and change with every tick, so they are kept out of it: they are
 * painted over a copy.
 */
internal class ScenePicture(
    private val frame: SceneFrame,
    private val tables: SceneTables,
    movements: List<Movement>,
    effects: ((SceneCanvas) -> EffectPainter)?,
    private val paint: SceneCanvas.(tick: Int) -> Unit,
) {
    private val movements = movements.mapNotNull { it.within(frame.columns, frame.rows) }
    private val canvas = SceneCanvas(frame.columns, frame.rows)
    private val effects = effects?.invoke(canvas)
    private val bitmap = Bitmap.createBitmap(canvas.width, canvas.height, Bitmap.Config.ARGB_8888)
    private val image = bitmap.asImageBitmap()

    /** The scene without its effects. */
    private var pixels = IntArray(0)

    /** The scene with its effects, or the same array as [pixels] when it has none. */
    private var shown = pixels
    private var shownTick: Int? = null

    /** Returns the picture at [tick]. The same image each time, so draw it before the next call. */
    fun at(tick: Int): ImageBitmap {
        val earlier = shownTick
        when (earlier) {
            tick -> return image
            null -> paintAll(tick)
            else -> movements.forEach { if (it.hasMoved(earlier, tick)) repaint(it, tick) }
        }
        effects?.let { painter ->
            pixels.copyInto(shown)
            painter.drawOn(shown, tick)
            show(frame.columns, frame.rows)
        }
        shownTick = tick
        return image
    }

    /** Returns the first tick after [tick] at which the picture changes, or null if it never does. */
    fun nextChangeAfter(tick: Int): Int? =
        if (effects != null) tick + 1 else movements.minOfOrNull { it.nextChangeAfter(tick) }

    private fun paintAll(tick: Int) {
        canvas.paint(tick)
        pixels = canvas.toPixels(tables)
        shown = if (effects == null) pixels else IntArray(pixels.size)
        show(frame.columns, frame.rows)
    }

    private fun repaint(movement: Movement, tick: Int) {
        val part = SceneCanvas(movement.columns, movement.rows)
        part.paint(tick)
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
        if (effects == null) show(movement.columns, movement.rows)
    }

    private fun show(columns: IntRange, rows: IntRange) = bitmap.setPixels(
        shown,
        canvas.indexOf(columns.first, rows.first),
        canvas.width,
        columns.first - frame.columns.first,
        rows.first - frame.rows.first,
        columns.count(),
        rows.count(),
    )
}

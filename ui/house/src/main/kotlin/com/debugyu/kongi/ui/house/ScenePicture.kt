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
 * A scene as an image, one pixel per art pixel and as large as [area], that is brought up to
 * date in place as time passes.
 *
 * [paint] paints the whole scene as it is at a tick on whatever canvas it is given, with someone in
 * its bed or not. After the first picture it is only asked for the parts [movements] say have
 * changed and for the [bed], on a canvas of that size, because painting all of it for every picture
 * would take the main thread several times as long. Effects fill the whole picture and change with
 * every tick, so they are kept out of it: they are painted over a copy.
 *
 * A lamp the user moves around is kept out of it for the same reason: where its light comes or goes,
 * only the colours change.
 */
internal class ScenePicture(
    val area: SceneArea,
    private val tables: SceneTables,
    movements: List<Movement>,
    effects: ((SceneCanvas) -> EffectPainter)?,
    bed: SceneArea? = null,
    private val paint: SceneCanvas.(tick: Int, isBedInUse: Boolean) -> Unit,
) {
    private val movements = movements.mapNotNull { it.within(area.columns, area.rows) }
    private val bed = bed?.within(area.columns, area.rows)
    private val canvas = SceneCanvas(area.columns, area.rows)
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
     * Returns the picture at [tick], with the bed ready for someone to lie in it while [isBedInUse],
     * and in the light of [lamp] too. The same image each time, so draw it before the next call.
     */
    fun at(tick: Int, isBedInUse: Boolean = false, lamp: SceneCanvas? = null): ImageBitmap {
        val earlier = shownTick
        val earlierLamp = canvas.lamp
        val bedChanged = isBedInUse != isShownInUse
        if (tick == earlier && !bedChanged && lamp === earlierLamp) return image
        isShownInUse = isBedInUse
        canvas.lamp = lamp
        if (earlier == null) {
            paintAll(tick)
        } else {
            movements.forEach { if (it.hasMoved(earlier, tick)) repaint(it.area, tick) }
            if (bedChanged) bed?.let { repaint(it, tick) }
            if (lamp !== earlierLamp) {
                listOfNotNull(earlierLamp, lamp)
                    .map { it.area }
                    .reduce(SceneArea::joinedWith)
                    .within(area.columns, area.rows)
                    ?.let(::colour)
            }
        }
        effects?.let { painter ->
            pixels.copyInto(shown)
            painter.drawOn(shown, tick)
            show(area)
        }
        shownTick = tick
        return image
    }

    /** Every how many ticks some of the picture changes, or empty if it never does. */
    val rhythms: Set<Int> =
        if (this.effects == null) this.movements.map { it.ticks }.toSet() else setOf(1)

    private fun paintAll(tick: Int) {
        canvas.paint(tick, isShownInUse)
        pixels = canvas.toPixels(tables)
        shown = if (effects == null) pixels else IntArray(pixels.size)
        show(area)
    }

    private fun repaint(changed: SceneArea, tick: Int) {
        val part = SceneCanvas(changed.columns, changed.rows)
        part.paint(tick, isShownInUse)
        canvas.draw(part)
        colour(changed)
    }

    private fun colour(changed: SceneArea) {
        canvas.copyPixels(changed, tables, pixels)
        if (effects == null) show(changed)
    }

    private fun show(part: SceneArea) = bitmap.setPixels(
        shown,
        canvas.indexOf(part.columns.first, part.rows.first),
        canvas.width,
        part.columns.first - area.columns.first,
        part.rows.first - area.rows.first,
        part.width,
        part.height,
    )
}

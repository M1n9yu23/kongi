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

package com.debugyu.kongi.ui.pet

import com.debugyu.kongi.core.pixelart.PixelGrid

/**
 * What Kongi does at one stage. Its size and its arms differ from stage to stage, so each stage has
 * its own art for every act; [KongiActs] puts it together.
 */
internal interface StageActs {
    /** Kongi's body at rest without its arms, for the acts that need them elsewhere. */
    val bodyWithoutArms: Layer

    /** Every act but [KongiAct.Sleep], which is Kongi asleep. */
    val scenes: Map<KongiAct, ActScene>
}

/**
 * One act at one stage: which of its own [arms] Kongi has at its sides, how many rows of [lift] let
 * it see over what is in front of it, and what is drawn [behind] it and in front of it, back to
 * front. The other arms are part of the things they hold.
 */
internal class ActScene(
    val arms: Arms = Arms.None,
    val lift: Int = 0,
    val behind: List<Thing> = emptyList(),
    val things: List<Thing>,
) {
    /** Returns picture [index] with [kongi], drawn on its own canvas, among the things. */
    fun draw(kongi: PixelGrid, index: Int): PixelGrid =
        PixelGrid.blank(KongiActs.CANVAS_WIDTH, KongiActs.CANVAS_HEIGHT)
            .overlayAll(behind, index)
            .overlay(kongi, x = KongiActs.KONGI_LEFT, y = KongiActs.KONGI_TOP - lift)
            .overlayAll(things, index)

    private fun PixelGrid.overlayAll(things: List<Thing>, index: Int): PixelGrid =
        things.fold(this) { grid, thing ->
            val prop = thing.prop.grid
            val left = KongiActs.KONGI_LEFT + thing.prop.left + thing.stepX * index
            val top = KongiActs.KONGI_TOP + thing.prop.top + thing.stepY * index
            check(left in 0..grid.width - prop.width && top in 0..grid.height - prop.height) {
                "The canvas of an act cuts a thing at column $left and row $top"
            }
            grid.overlay(prop, x = left, y = top)
        }
}

/** A [prop] in an act, moved in the second picture by [stepX] columns and [stepY] rows. */
internal class Thing(val prop: Prop, val stepX: Int = 0, val stepY: Int = 0)

/**
 * A thing at its place on the canvas of [KongiArt], its top left pixel at column [left] and row
 * [top]. It may reach beyond that canvas on every side.
 */
internal class Prop(val left: Int, val top: Int, art: String) {
    val grid: PixelGrid = PixelGrid.parse(art)
}

/** Which of its arms Kongi has at its sides. */
internal enum class Arms {
    None,

    /** The left one in the picture. */
    Left,
    Both,
    ;

    /** Returns the body of [art] at rest with these arms, given the same body [bare] of them. */
    fun drawOn(art: StageArt, bare: Layer): PixelGrid {
        val canvas = PixelGrid.blank(KongiArt.CANVAS_WIDTH, KongiFrames.SEAT_ROW + 1)
        val body = canvas.overlay(bare.grid, y = bare.top)
        // The two halves of the body do not share a pixel, so its left half has the left arm.
        val columns = when (this) {
            None -> return body
            Left -> KongiArt.CANVAS_WIDTH / 2
            Both -> KongiArt.CANVAS_WIDTH
        }
        val rest = PixelGrid.blank(columns, art.rest.grid.height).overlay(art.rest.grid)
        return body.overlay(rest, y = art.rest.top)
    }
}

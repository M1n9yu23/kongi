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

/**
 * The parts of a scene's picture that cover someone in it, for drawing them once more on top.
 *
 * [paint] paints only what covers them, as it is at a tick, and [movements] say when that changes:
 * in between, the parts found once are kept.
 */
internal class SceneCover(
    private val frame: SceneFrame,
    private val movements: List<Movement>,
    private val paint: SceneCanvas.(tick: Int) -> Unit,
) {
    private var areas = emptyList<SceneArea>()
    private var shownTick: Int? = null

    /** Returns the covering parts at [tick], which do not overlap. */
    fun at(tick: Int): List<SceneArea> {
        val earlier = shownTick
        if (earlier == null || movements.any { it.hasMoved(earlier, tick) }) {
            areas = SceneCanvas(frame.columns, frame.rows).apply { paint(tick) }.paintedAreas()
        }
        shownTick = tick
        return areas
    }
}

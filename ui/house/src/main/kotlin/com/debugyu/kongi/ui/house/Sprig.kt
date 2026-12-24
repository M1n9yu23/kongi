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
 * A tuft of bamboo leaves, its top left pixel at [column] and [row], that the wind presses down by
 * one pixel and lets go.
 *
 * @property beat how many steps ahead of the others it moves, so that the wind passes through the
 *   grove instead of shaking all of it at once.
 */
internal class Sprig(
    val column: Int,
    val row: Int,
    val shape: SprigShape,
    val flipped: Boolean,
    val beat: Int,
)

internal enum class SprigShape { Drooping, Slanting }

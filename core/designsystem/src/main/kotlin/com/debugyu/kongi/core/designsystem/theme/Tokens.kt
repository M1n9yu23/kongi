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

package com.debugyu.kongi.core.designsystem.theme

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * One pixel of the UI's pixel art: the width of a border and of a corner stair. It is drawn as
 * that size rounded down to whole device pixels (5 px on a 2.625x screen).
 */
internal val UiPixel = 2.dp

/** Distances between things, named by what they separate. */
@Immutable
data class Spacing(
    /** One UI pixel, for borders and anything drawn on the pixel grid. */
    val uiPixel: Dp = UiPixel,
    /** Between items in a list or a row of controls. */
    val itemGap: Dp = 8.dp,
    /**
     * Between chips in a row: tighter than [itemGap] so the seven weekday chips, 48 dp each, fit
     * one row of the narrowest supported phone.
     */
    val chipGap: Dp = 4.dp,
    /** Between sections of a screen. */
    val sectionGap: Dp = 24.dp,
    /** Between the screen edge and its content. */
    val screenMargin: Dp = 16.dp,
)

/**
 * Durations in milliseconds and easings. The interface itself moves on every frame the display
 * draws; only the pictures in it, such as Kongi, play at a sprite's low frame rate.
 */
@Immutable
data class Motion(
    /** Shrinking a control as it is pressed. */
    val pressIn: Int = 60,
    /** Returning a control to its size when released. */
    val pressOut: Int = 120,
    /** Moving between screens, or showing and hiding a part of one. */
    val transition: Int = 250,
    /** Easing for UI movement: sets off quickly and settles gently. */
    val easing: Easing = FastOutSlowInEasing,
    /** Frame rate of looping sprite animations, such as Kongi idling. */
    val spriteFramesPerSecond: Int = 8,
)

internal val LocalSpacing = staticCompositionLocalOf { Spacing() }
internal val LocalMotion = staticCompositionLocalOf { Motion() }

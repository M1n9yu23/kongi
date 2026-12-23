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

package com.debugyu.kongi.core.designsystem.interaction

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import kotlin.math.roundToInt

/**
 * Returns how far a control is pushed in while [interactionSource] reports a press, from 0 at rest
 * to 1 when fully pushed.
 *
 * It moves in the theme's easing, over the `pressIn` duration going down and the longer `pressOut`
 * coming back, so a quick tap still shows. With system animations off it jumps. The value is
 * read through the returned lambda, in the layout phase of [pressOffset], so pressing does not
 * recompose the control.
 */
@Composable
internal fun rememberPressDepth(interactionSource: InteractionSource): () -> Float {
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = AppTheme.motion
    val depth = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (pressed) motion.pressIn else motion.pressOut,
            easing = motion.easing,
        ),
        label = "pressDepth",
    )
    return { depth.value }
}

/**
 * Moves the content down by [depth] times [travel], where [travel] is rounded down to device pixels
 * and the content always stands on a whole one. A control pushes in by one UI pixel instead of
 * shrinking: shrinking by a few percent puts its border between device pixels and blurs it.
 */
internal fun Modifier.pressOffset(depth: () -> Float, travel: Dp): Modifier = offset {
    val unitPx = PixelScale.unitPx(travel, this)
    IntOffset(x = 0, y = (depth() * unitPx).roundToInt())
}

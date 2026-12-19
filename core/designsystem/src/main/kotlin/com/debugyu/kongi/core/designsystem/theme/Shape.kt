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

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.debugyu.kongi.core.pixelart.SteppedCornerShape

/**
 * The app's corners: stairs of whole UI pixels, never a radius. Material's [Shapes] slots only
 * take corner-based shapes, which cannot draw stairs, so these live in their own holder.
 */
@Immutable
data class PixelShapes(
    /** Panels, list rows and dialogs: two stairs. */
    val panel: SteppedCornerShape = SteppedCornerShape(steps = 2, unit = UiPixel),
    /** Buttons, check boxes and other controls: one stair. */
    val control: SteppedCornerShape = SteppedCornerShape(steps = 1, unit = UiPixel),
)

internal val LocalPixelShapes = staticCompositionLocalOf { PixelShapes() }

/**
 * Square corners in every Material slot, so a Material component used by mistake shows up as
 * square rather than rounded.
 */
internal val SquareMaterialShapes: Shapes = CutCornerShape(0).let { square ->
    Shapes(
        extraSmall = square,
        small = square,
        medium = square,
        large = square,
        extraLarge = square,
        largeIncreased = square,
        extraLargeIncreased = square,
        extraExtraLarge = square,
    )
}

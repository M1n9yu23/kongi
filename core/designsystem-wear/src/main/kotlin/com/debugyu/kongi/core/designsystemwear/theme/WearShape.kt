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

package com.debugyu.kongi.core.designsystemwear.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.wear.compose.material3.Shapes

/**
 * Square corners in every Material slot. A radius would blur the pixel look, and the slots take
 * only corner-based shapes, which cannot draw the stepped corners the phone uses.
 */
internal val SquareWearShapes: Shapes = CutCornerShape(0).let { square ->
    Shapes(
        extraSmall = square,
        small = square,
        medium = square,
        large = square,
        extraLarge = square,
    )
}

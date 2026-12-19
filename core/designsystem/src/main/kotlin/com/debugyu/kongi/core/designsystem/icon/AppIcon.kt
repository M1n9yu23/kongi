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

package com.debugyu.kongi.core.designsystem.icon

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

/**
 * One icon of [AppIcons]: a vector drawable on a [SIZE] by [SIZE] viewport whose paths are
 * one-cell-high rectangles on whole viewport units, filled in black so that a tint replaces the
 * colour.
 *
 * Draw it with [com.debugyu.kongi.core.designsystem.component.PixelIcon], which sizes it to a whole
 * number of device pixels per cell; sized in dp, a cell would cover 5.25 pixels on a 2.625x screen
 * and its edges would blur. Outside Compose, such as for a notification or a watch tile, use
 * [drawableRes] directly.
 */
@Immutable
class AppIcon internal constructor(
    /** The vector drawable, for APIs that take a resource rather than a composable. */
    @DrawableRes val drawableRes: Int,
) {
    override fun equals(other: Any?): Boolean = other is AppIcon && other.drawableRes == drawableRes

    override fun hashCode(): Int = drawableRes

    internal companion object {
        /** Cells on each side. Odd, so that a line one cell thick can run through the middle. */
        const val SIZE = 15
    }
}

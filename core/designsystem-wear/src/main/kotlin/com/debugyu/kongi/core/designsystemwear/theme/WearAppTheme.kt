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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Typography
import com.debugyu.kongi.core.pixelart.ArtColors

/**
 * The watch app's theme: Wear Material 3 in the phone's night colours and pixel font. Every watch
 * screen and preview draws inside it, and reads its values through the [WearAppTheme] object.
 *
 * It is always dark, as Wear OS is. Motion stays Wear's own, since it drives system feedback
 * such as dialogs and the scroll indicator rather than the art. Typography is rebuilt when the
 * density or the font scale changes, because sizes are snapped to whole device pixels.
 */
@Composable
fun WearAppTheme(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val typography = remember(density) { wearPixelTypography(density) }
    MaterialTheme(
        colorScheme = WearColors,
        typography = typography,
        shapes = SquareWearShapes,
        content = content,
    )
}

/** The theme's values, for code inside [WearAppTheme]. */
object WearAppTheme {
    val colorScheme: ColorScheme
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    /** Pixel font styles on Wear's type scale, including curved and numeral styles. */
    val typography: Typography
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography

    /** System font style for text longer than two or three lines, such as a license text. */
    val proseTextStyle: TextStyle
        @Composable @ReadOnlyComposable
        get() = WearProseTextStyle

    /** Colours for sprites and icons, the same as on the phone. */
    val artColors: ArtColors
        @Composable @ReadOnlyComposable
        get() = ArtColors.Grove
}

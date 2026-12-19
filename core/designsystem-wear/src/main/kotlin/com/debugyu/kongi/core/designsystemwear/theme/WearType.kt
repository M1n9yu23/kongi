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

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.CurvedTextStyle
import androidx.wear.compose.material3.Typography
import com.debugyu.kongi.core.pixelart.PixelFont
import com.debugyu.kongi.core.pixelart.snappedToFontGrid

/** Wear's own type scale: sizes made for a wrist, which this theme keeps. */
private val WearBaseTypography = Typography()

/**
 * Wear's type scale in the pixel font, for a screen of [density].
 *
 * Each style keeps Wear's size and weight class and is snapped to the font grid, so on a 2x watch
 * screen sizes step by 6 sp and some neighbouring styles become the same size; their weights
 * still tell titles from body text.
 */
internal fun wearPixelTypography(density: Density): Typography = with(WearBaseTypography) {
    Typography(
        arcLarge = arcLarge.inPixelFont(density),
        arcMedium = arcMedium.inPixelFont(density),
        arcSmall = arcSmall.inPixelFont(density),
        displayLarge = displayLarge.inPixelFont(density),
        displayMedium = displayMedium.inPixelFont(density),
        displaySmall = displaySmall.inPixelFont(density),
        titleLarge = titleLarge.inPixelFont(density),
        titleMedium = titleMedium.inPixelFont(density),
        titleSmall = titleSmall.inPixelFont(density),
        labelLarge = labelLarge.inPixelFont(density),
        labelMedium = labelMedium.inPixelFont(density),
        labelSmall = labelSmall.inPixelFont(density),
        bodyLarge = bodyLarge.inPixelFont(density),
        bodyMedium = bodyMedium.inPixelFont(density),
        bodySmall = bodySmall.inPixelFont(density),
        bodyExtraSmall = bodyExtraSmall.inPixelFont(density),
        numeralExtraLarge = numeralExtraLarge.inPixelFont(density),
        numeralLarge = numeralLarge.inPixelFont(density),
        numeralMedium = numeralMedium.inPixelFont(density),
        numeralSmall = numeralSmall.inPixelFont(density),
        numeralExtraSmall = numeralExtraSmall.inPixelFont(density),
    )
}

/**
 * Wear's medium body size in the system font, for text longer than two or three lines, as the
 * phone's prose style is: the pixel font tires the eye over a long read. Breaks lines between
 * phrases rather than inside Korean words.
 */
internal val WearProseTextStyle = WearBaseTypography.bodyMedium.copy(
    fontFamily = FontFamily.Default,
    lineBreak = LineBreak.Simple.copy(wordBreak = LineBreak.WordBreak.Phrase),
)

private fun TextStyle.inPixelFont(density: Density): TextStyle =
    PixelFont.style(fontSize, fontWeight ?: FontWeight.Normal).snappedToFontGrid(density)

/**
 * Curved text keeps no line height, so only the font, size and weight carry over. Its letter
 * spacing is set to none in sp: curved text converts it to pixels directly and fails on an
 * unspecified value, and the font's own spacing already keeps the grid.
 */
private fun CurvedTextStyle.inPixelFont(density: Density): CurvedTextStyle {
    val pixel = PixelFont.style(
        fontSize,
        fontWeight ?: FontWeight.Normal,
    ).snappedToFontGrid(density)
    return CurvedTextStyle(
        fontSize = pixel.fontSize,
        fontFamily = pixel.fontFamily,
        fontWeight = pixel.fontWeight,
        letterSpacing = 0.sp,
    )
}

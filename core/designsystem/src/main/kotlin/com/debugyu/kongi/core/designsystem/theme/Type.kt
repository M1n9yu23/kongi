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

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.debugyu.kongi.core.pixelart.PixelFont
import com.debugyu.kongi.core.pixelart.snappedToFontGrid

private fun pixelStyle(sizeSp: Int, weight: FontWeight = FontWeight.Normal) =
    PixelFont.style(sizeSp.sp, weight)

/**
 * The type scale before snapping, in sp. Sizes that land on the same multiple of 12 px on a
 * given screen look the same there; the weight still tells titles from body text.
 */
private val BaseTypography = Typography(
    displayLarge = pixelStyle(48),
    displayMedium = pixelStyle(40),
    displaySmall = pixelStyle(36),
    headlineLarge = pixelStyle(32, FontWeight.Bold),
    headlineMedium = pixelStyle(28, FontWeight.Bold),
    headlineSmall = pixelStyle(24, FontWeight.Bold),
    titleLarge = pixelStyle(22, FontWeight.Bold),
    titleMedium = pixelStyle(18, FontWeight.Bold),
    titleSmall = pixelStyle(16, FontWeight.Bold),
    bodyLarge = pixelStyle(16),
    bodyMedium = pixelStyle(14),
    bodySmall = pixelStyle(12),
    labelLarge = pixelStyle(16, FontWeight.Bold),
    labelMedium = pixelStyle(14),
    labelSmall = pixelStyle(12),
)

/**
 * The app's typography for a screen of [density], every style snapped to the font grid so that
 * each font pixel covers whole device pixels (see [snappedToFontGrid]).
 */
internal fun pixelTypography(density: Density): Typography = with(BaseTypography) {
    Typography(
        displayLarge = displayLarge.snappedToFontGrid(density),
        displayMedium = displayMedium.snappedToFontGrid(density),
        displaySmall = displaySmall.snappedToFontGrid(density),
        headlineLarge = headlineLarge.snappedToFontGrid(density),
        headlineMedium = headlineMedium.snappedToFontGrid(density),
        headlineSmall = headlineSmall.snappedToFontGrid(density),
        titleLarge = titleLarge.snappedToFontGrid(density),
        titleMedium = titleMedium.snappedToFontGrid(density),
        titleSmall = titleSmall.snappedToFontGrid(density),
        bodyLarge = bodyLarge.snappedToFontGrid(density),
        bodyMedium = bodyMedium.snappedToFontGrid(density),
        bodySmall = bodySmall.snappedToFontGrid(density),
        labelLarge = labelLarge.snappedToFontGrid(density),
        labelMedium = labelMedium.snappedToFontGrid(density),
        labelSmall = labelSmall.snappedToFontGrid(density),
    )
}

/**
 * Text longer than two or three lines (onboarding, setting descriptions, licences), set in the
 * system font: a pixel font tires the eye over a paragraph. Not snapped, since it is not a
 * pixel font. Lines break between words, as in [PixelFont.style].
 */
internal val ProseTextStyle = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    lineBreak = LineBreak.Simple.copy(wordBreak = LineBreak.WordBreak.Phrase),
)

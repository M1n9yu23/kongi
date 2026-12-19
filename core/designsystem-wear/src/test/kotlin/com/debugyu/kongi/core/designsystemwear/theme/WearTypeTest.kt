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
import androidx.compose.ui.unit.Density
import androidx.wear.compose.foundation.CurvedTextStyle
import androidx.wear.compose.material3.Typography
import assertk.assertThat
import assertk.assertions.isCloseTo
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.pixelart.PixelFont
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class WearTypeTest {

    @ParameterizedTest(name = "density {0}, font scale {1}")
    @CsvSource("2.0, 1.0", "2.0, 1.24", "2.25, 1.0", "1.5, 0.94")
    fun wearPixelTypography_everyStyle_isAWholeMultipleOf12Px(density: Float, fontScale: Float) {
        val screen = Density(density, fontScale)

        val typography = wearPixelTypography(screen)
        val sizes =
            typography.styles().map { it.fontSize } + typography.curvedStyles().map { it.fontSize }

        sizes.forEach { size ->
            val cells = with(screen) { size.toPx() } / PixelFont.GRID_PX
            assertThat(cells).isCloseTo(Math.round(cells).toFloat(), PX_TOLERANCE)
        }
    }

    @Test
    fun wearPixelTypography_everyStyle_usesThePixelFont() {
        val typography = wearPixelTypography(Density(2f))
        val families = typography.styles().map { it.fontFamily } +
            typography.curvedStyles().map { it.fontFamily }

        families.forEach { assertThat(it).isEqualTo(PixelFont.family) }
    }

    @Test
    fun wearPixelTypography_curvedStyles_haveLetterSpacingInSp() {
        // Curved text, such as the time at the top of every screen, converts it to pixels
        // directly and crashes on anything but sp.
        wearPixelTypography(Density(2f)).curvedStyles().forEach { style ->
            assertThat(style.letterSpacing.isSp).isEqualTo(true)
        }
    }

    private fun Typography.curvedStyles(): List<CurvedTextStyle> =
        listOf(arcLarge, arcMedium, arcSmall)

    private fun Typography.styles(): List<TextStyle> = listOf(
        displayLarge, displayMedium, displaySmall, titleLarge,
        titleMedium, titleSmall, labelLarge, labelMedium, labelSmall, bodyLarge, bodyMedium,
        bodySmall, bodyExtraSmall, numeralExtraLarge, numeralLarge, numeralMedium, numeralSmall,
        numeralExtraSmall,
    )

    private companion object {
        const val PX_TOLERANCE = 0.01f
    }
}

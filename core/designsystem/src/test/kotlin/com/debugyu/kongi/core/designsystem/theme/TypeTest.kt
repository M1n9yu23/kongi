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

import androidx.compose.ui.unit.Density
import assertk.assertThat
import assertk.assertions.isCloseTo
import com.debugyu.kongi.core.pixelart.PixelFont
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class TypeTest {

    @ParameterizedTest(name = "density {0}, font scale {1}")
    @CsvSource("2.625, 1.0", "2.75, 1.15", "3.5, 1.0", "2.625, 2.0", "2.0, 1.5")
    fun pixelTypography_everyStyle_isAWholeMultipleOf12Px(density: Float, fontScale: Float) {
        val screen = Density(density, fontScale)

        val typography = pixelTypography(screen)

        with(typography) {
            listOf(
                displayLarge, displayMedium, displaySmall, headlineLarge, headlineMedium,
                headlineSmall, titleLarge, titleMedium, titleSmall, bodyLarge, bodyMedium,
                bodySmall, labelLarge, labelMedium, labelSmall,
            )
        }.forEach { style ->
            val px = with(screen) { style.fontSize.toPx() }
            val cells = px / PixelFont.GRID_PX
            assertThat(cells).isCloseTo(Math.round(cells).toFloat(), PX_TOLERANCE)
        }
    }

    private companion object {
        const val PX_TOLERANCE = 0.01f
    }
}

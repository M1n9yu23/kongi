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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.wear.compose.material3.ColorScheme
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isGreaterThanOrEqualTo
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.ScreenColors
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import kotlin.math.max
import kotlin.math.min

internal class WearColorTest {

    @Test
    fun scheme_everySlot_comesFromThePalette() {
        val slots = colorSlots(WearColors)
        val outside = slots.filterValues { it !in palette() }

        assertThat(slots.size).isGreaterThanOrEqualTo(MIN_SLOTS)
        assertThat(outside.keys).isEmpty()
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("textPairs")
    fun scheme_textOnItsBackground_meetsContrastForBodyText(
        name: String,
        colors: Pair<Color, Color>,
    ) {
        assertThat(contrast(colors.first, colors.second)).isGreaterThanOrEqualTo(BODY_TEXT_CONTRAST)
    }

    @Test
    fun scheme_outline_meetsContrastForControlBoundaries() {
        with(WearColors) {
            listOf(background, surfaceContainerLow, surfaceContainer, surfaceContainerHigh)
                .forEach {
                    assertThat(contrast(outline, it)).isGreaterThanOrEqualTo(NON_TEXT_CONTRAST)
                }
        }
    }

    /** Every Color property of the scheme, by getter name, read through reflection. */
    private fun colorSlots(scheme: ColorScheme): Map<String, Color> =
        ColorScheme::class.java.methods
            .filter { it.name.startsWith("get") && it.parameterCount == 0 }
            .filter { it.returnType == Long::class.javaPrimitiveType }
            .associate { it.name to Color((it.invoke(scheme) as Long).toULong()) }

    @OptIn(InternalPaletteApi::class)
    private fun palette(): Set<Color> = with(ArtColors.Grove) {
        setOf(
            ink, tan, tanShade, cream, blush, leaf, leafDark, leafLight, coral, gold, blue,
            blueDark, fur, furShade, furSheen,
        )
    } + with(ScreenColors) {
        setOf(
            Parchment, Bark, Straw, Brick, Midnight, NightSurface, NightLine, NightDivider,
            MoonCream, Dusk, Firefly, Sky,
        )
    }

    companion object {
        private const val BODY_TEXT_CONTRAST = 4.5f

        /** WCAG 1.4.11: the boundary of a control against what surrounds it. */
        private const val NON_TEXT_CONTRAST = 3f

        /** Wear Material 3 has 29 colour roles; fewer means the reflection missed some. */
        private const val MIN_SLOTS = 29

        @JvmStatic
        fun textPairs(): List<Arguments> = with(WearColors) {
            listOf(
                "onBackground" to (onBackground to background),
                "onSurface on low container" to (onSurface to surfaceContainerLow),
                "onSurface on container" to (onSurface to surfaceContainer),
                "onSurface on high container" to (onSurface to surfaceContainerHigh),
                "onSurfaceVariant" to (onSurfaceVariant to background),
                "onSurfaceVariant on container" to (onSurfaceVariant to surfaceContainer),
                "onPrimary" to (onPrimary to primary),
                "onPrimaryContainer" to (onPrimaryContainer to primaryContainer),
                "primary as text" to (primary to background),
                "onSecondary" to (onSecondary to secondary),
                "onSecondaryContainer" to (onSecondaryContainer to secondaryContainer),
                "onTertiary" to (onTertiary to tertiary),
                "onTertiaryContainer" to (onTertiaryContainer to tertiaryContainer),
                "onError" to (onError to error),
                "error as text" to (error to background),
                "error on container" to (onErrorContainer to errorContainer),
            ).map { (name, pair) -> Arguments.of(name, pair) }
        }

        /** WCAG contrast ratio. */
        private fun contrast(a: Color, b: Color): Float {
            val la = a.luminance()
            val lb = b.luminance()
            return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
        }
    }
}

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

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThanOrEqualTo
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.ValueSource
import kotlin.math.max
import kotlin.math.min

class ColorTest {

    @ParameterizedTest(name = "dark = {0}")
    @ValueSource(booleans = [false, true])
    fun scheme_everySlot_comesFromThePalette(dark: Boolean) {
        val scheme = if (dark) DarkColors else LightColors

        val slots = colorSlots(scheme)
        val outside = slots.filterValues { it !in Palette.all }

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

    @ParameterizedTest(name = "{0}")
    @MethodSource("nonTextPairs")
    fun scheme_markOnItsBackground_meetsContrastForGraphics(
        name: String,
        colors: Pair<Color, Color>,
    ) {
        assertThat(contrast(colors.first, colors.second)).isGreaterThanOrEqualTo(NON_TEXT_CONTRAST)
    }

    @ParameterizedTest(name = "dark = {0}")
    @ValueSource(booleans = [false, true])
    fun scheme_outline_meetsContrastForControlBoundaries(dark: Boolean) {
        val scheme = if (dark) DarkColors else LightColors

        assertThat(contrast(scheme.outline, scheme.background))
            .isGreaterThanOrEqualTo(NON_TEXT_CONTRAST)
        assertThat(contrast(scheme.outline, scheme.surfaceContainer))
            .isGreaterThanOrEqualTo(NON_TEXT_CONTRAST)
    }

    @Test
    fun palette_staysSmall() {
        assertThat(Palette.all.size).isLessThanOrEqualTo(MAX_PALETTE_SIZE)
    }

    /** Every Color property of the scheme, by getter name, read through reflection. */
    private fun colorSlots(scheme: ColorScheme): Map<String, Color> =
        ColorScheme::class.java.methods
            .filter { it.name.startsWith("get") && it.parameterCount == 0 }
            .filter { it.returnType == Long::class.javaPrimitiveType }
            .associate { it.name to Color((it.invoke(scheme) as Long).toULong()) }

    companion object {
        private const val BODY_TEXT_CONTRAST = 4.5f

        /** WCAG 1.4.11: the boundary of a control against what surrounds it. */
        private const val NON_TEXT_CONTRAST = 3f
        private const val MAX_PALETTE_SIZE = 27

        /** Material 3 has more than 30 colour roles; fewer means the reflection missed some. */
        private const val MIN_SLOTS = 30

        @JvmStatic
        fun textPairs(): List<Arguments> = listOf(LightColors, DarkColors).flatMap { scheme ->
            val theme = if (scheme === LightColors) "light" else "dark"
            with(scheme) {
                listOf(
                    "$theme onBackground" to (onBackground to background),
                    "$theme onSurface" to (onSurface to surface),
                    "$theme onSurface on container" to (onSurface to surfaceContainer),
                    "$theme onSurfaceVariant" to (onSurfaceVariant to background),
                    "$theme onSurfaceVariant on container" to
                        (onSurfaceVariant to surfaceContainer),
                    "$theme onPrimary" to (onPrimary to primary),
                    "$theme onPrimaryContainer" to (onPrimaryContainer to primaryContainer),
                    "$theme primary as text" to (primary to background),
                    "$theme onError" to (onError to error),
                    "$theme error as text" to (error to background),
                    "$theme error on container" to (onErrorContainer to errorContainer),
                    "$theme snackbar" to (inverseOnSurface to inverseSurface),
                ).map { (name, pair) -> Arguments.of(name, pair) }
            }
        }

        /**
         * Marks that carry meaning without text: the focus ring a keyboard user follows, and the
         * primary fill of a progress bar, a selected chip or a switch that is on, against the
         * background and the panel they sit on.
         */
        @JvmStatic
        fun nonTextPairs(): List<Arguments> = listOf(LightColors, DarkColors).flatMap { scheme ->
            val theme = if (scheme === LightColors) "light" else "dark"
            with(scheme) {
                listOf(
                    "$theme focus ring" to (secondary to background),
                    "$theme focus ring on container" to (secondary to surfaceContainer),
                    "$theme primary fill" to (primary to background),
                    "$theme primary fill on container" to (primary to surfaceContainer),
                ).map { (name, pair) -> Arguments.of(name, pair) }
            }
        }

        /** WCAG contrast ratio. */
        private fun contrast(a: Color, b: Color): Float {
            val la = a.luminance()
            val lb = b.luminance()
            return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
        }
    }
}

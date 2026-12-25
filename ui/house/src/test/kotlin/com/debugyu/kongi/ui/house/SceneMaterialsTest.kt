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

package com.debugyu.kongi.ui.house

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThanOrEqualTo
import com.debugyu.kongi.core.pixelart.ArtColors
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import kotlin.math.max
import kotlin.math.min

internal class SceneMaterialsTest {

    @ParameterizedTest
    @EnumSource(SceneLight::class)
    fun of_everyLight_coloursTheSameMaterials(light: SceneLight) {
        val day = SceneMaterials.of(SceneLight.Day)

        assertThat(SceneMaterials.of(light).symbols).isEqualTo(day.symbols)
        assertThat(SceneMaterials.inFog(light).symbols).isEqualTo(day.symbols)
        assertThat(SceneMaterials.Lamplit.symbols).isEqualTo(day.symbols)
    }

    @Test
    fun argbOf_unknownSymbol_throws() {
        val day = SceneMaterials.of(SceneLight.Day)

        assertFailure { day.argbOf('?') }.isInstanceOf<IllegalArgumentException>()
        assertFailure { day.argbOf('한') }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun argbOf_emptyPixel_isTransparent() {
        assertThat(SceneMaterials.of(SceneLight.Day).argbOf('.')).isEqualTo(0)
    }

    /** A picture reads as pixel art only while its colours stay few. */
    @Test
    fun palette_allLightsTogether_staysSmall() {
        val all = SceneLight.entries.flatMap { light ->
            SceneMaterials.of(light).palette + SceneMaterials.inFog(light).palette
        }.toSet() + SceneMaterials.Lamplit.palette

        assertThat(all.size).isLessThanOrEqualTo(MAX_COLORS)
    }

    /** The scene reaches under the status bar, whose clock and icons are dark or white. */
    @ParameterizedTest
    @EnumSource(SceneLight::class)
    fun skyTop_everyLight_keepsTheStatusBarReadable(light: SceneLight) {
        val statusBar = when (light) {
            SceneLight.Dusk, SceneLight.Night -> ArtColors.Grove.fur
            else -> ArtColors.Grove.ink
        }
        val materials = SceneMaterials.of(light)
        val behind = if (light == SceneLight.Cloudy) "1K" else "1"

        behind.forEach { symbol ->
            assertThat(contrast(statusBar, Color(materials.argbOf(symbol))))
                .isGreaterThanOrEqualTo(BODY_TEXT_CONTRAST)
        }
        assertThat(contrast(statusBar, Color(SceneMaterials.inFog(light).argbOf('1'))))
            .isGreaterThanOrEqualTo(BODY_TEXT_CONTRAST)
    }

    /** In the room the wall is what the status bar lies on, and lamplight may fall on it. */
    @ParameterizedTest
    @EnumSource(SceneLight::class)
    fun wall_everyLight_keepsTheStatusBarReadable(light: SceneLight) {
        val statusBar = if (light == SceneLight.Night) ArtColors.Grove.fur else ArtColors.Grove.ink
        val tables = listOfNotNull(
            SceneMaterials.of(light),
            SceneMaterials.Lamplit.takeIf { light == SceneLight.Night },
        )

        tables.forEach { materials ->
            listOf(
                Material.WALL,
                Material.SKY_PAPER,
                Material.FLOWER_PAPER,
                Material.MULBERRY_PAPER,
            ).forEach { wall ->
                assertThat(contrast(statusBar, Color(materials.argbOf(wall))))
                    .isGreaterThanOrEqualTo(BODY_TEXT_CONTRAST)
            }
        }
    }

    private fun contrast(first: Color, second: Color): Float {
        val a = first.luminance() + FLARE
        val b = second.luminance() + FLARE
        return max(a, b) / min(a, b)
    }

    private companion object {
        const val MAX_COLORS = 52
        const val BODY_TEXT_CONTRAST = 4.5f
        const val FLARE = 0.05f
    }
}

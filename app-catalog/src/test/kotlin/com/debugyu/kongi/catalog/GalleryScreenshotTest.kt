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

package com.debugyu.kongi.catalog

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The gallery's token sections: one image per theme of every colour role, art colour, text
 * style, shape and sprite scale, where a changed token shows first. The components and Kongi
 * have baselines in their own modules.
 *
 * Rendered in Korean, the app's main language, on a window tall enough for a whole section.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = GALLERY_QUALIFIERS)
class GalleryScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun theme() = composeRule.captureThemed { ThemeSection() }

    private fun pixelArt() = composeRule.captureThemed { PixelArtSection() }

    @Test fun themeSection_light_matchesDesign() = theme()

    @Test
    @Config(qualifiers = "+night")
    fun themeSection_night_showsDarkScheme() = theme()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun themeSection_largeFont_scalesTextStyles() = theme()

    @Test fun pixelArtSection_light_keepsWholePixels() = pixelArt()

    @Test
    @Config(qualifiers = "+night")
    fun pixelArtSection_night_keepsWholePixels() = pixelArt()
}

private const val GALLERY_QUALIFIERS = "ko-w411dp-h3000dp-420dpi"

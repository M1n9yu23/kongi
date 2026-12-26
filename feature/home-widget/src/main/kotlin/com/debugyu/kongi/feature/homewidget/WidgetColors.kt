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

package com.debugyu.kongi.feature.homewidget

import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider
import com.debugyu.kongi.core.designsystem.theme.AppColorSchemes
import com.debugyu.kongi.core.pixelart.ArtColors

/**
 * The widget's colours, each a light and a dark one by the same role as in the app. The launcher
 * picks one by the system's dark theme setting, not the app's own theme setting, so the widget
 * matches the home screen it sits on.
 */
internal object WidgetColors {
    private val light = AppColorSchemes.light
    private val dark = AppColorSchemes.dark

    /** The frame's face, as a panel in the app. */
    val face: ColorProvider =
        ColorProvider(day = light.surfaceContainer, night = dark.surfaceContainer)

    /** The frame's line and the bar's. */
    val line: ColorProvider = ColorProvider(day = light.outline, night = dark.outline)

    /** The status line, on [face]. */
    val text: ColorProvider = ColorProvider(day = light.onSurface, night = dark.onSurface)

    /** A habit's count, under its name. */
    val textVariant: ColorProvider =
        ColorProvider(day = light.onSurfaceVariant, night = dark.onSurfaceVariant)

    /** The inside of a checkbox, and its mark: painted alike in both themes, as in the app. */
    val checkedFace: ColorProvider =
        ColorProvider(day = ArtColors.Grove.blue, night = ArtColors.Grove.blue)
    val checkMark: ColorProvider =
        ColorProvider(day = ArtColors.Grove.ink, night = ArtColors.Grove.ink)
    val uncheckedFace: ColorProvider = ColorProvider(day = light.surface, night = dark.surface)

    /** The done part of the bar. */
    val barFill: ColorProvider = ColorProvider(day = light.secondary, night = dark.secondary)

    /** The letters Kongi snores, the blue the app gives them on a light and on a dark ground. */
    val snore: ColorProvider = ColorProvider(day = light.secondary, night = dark.secondary)

    /** The part of the bar still to do. */
    val barTrack: ColorProvider = ColorProvider(day = light.surface, night = dark.surface)
}

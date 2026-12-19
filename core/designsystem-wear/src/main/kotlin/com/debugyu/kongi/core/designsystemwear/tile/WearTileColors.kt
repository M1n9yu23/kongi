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

package com.debugyu.kongi.core.designsystemwear.tile

import androidx.compose.ui.graphics.toArgb
import com.debugyu.kongi.core.designsystemwear.theme.WearColors

/**
 * The watch theme's colours as ARGB integers, for tiles: the watch draws a tile from a
 * ProtoLayout description, without Compose, so it cannot read the theme. Each colour plays the
 * same role as in the app, so a tile and the app look like one thing.
 */
object WearTileColors {
    /** Behind everything; the darkest night colour, as in the app. */
    val background: Int = WearColors.background.toArgb()

    /** Text on [background]. */
    val onBackground: Int = WearColors.onBackground.toArgb()

    /** Quieter text on [background], such as a hint about what to do on the phone. */
    val onBackgroundVariant: Int = WearColors.onSurfaceVariant.toArgb()

    internal val progressFill: Int = WearColors.secondary.toArgb()
    internal val progressTrack: Int = WearColors.surfaceContainer.toArgb()
    internal val progressBorder: Int = WearColors.outline.toArgb()
}

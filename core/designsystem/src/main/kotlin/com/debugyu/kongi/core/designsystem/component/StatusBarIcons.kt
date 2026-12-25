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

package com.debugyu.kongi.core.designsystem.component

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * For a screen with a picture under the status bar. Draws the bar's icons dark or light, as [dark]
 * says, while the screen that calls this is in front. As soon as another screen starts to come in,
 * they go back to what the theme's own background needs.
 */
@Composable
fun StatusBarIcons(dark: Boolean) {
    val view = LocalView.current
    val window = LocalActivity.current?.window ?: return
    val darkOnTheme = AppTheme.colorScheme.background.luminance() > HALF_LUMINANCE
    LifecycleResumeEffect(window, view, dark, darkOnTheme) {
        val bars = WindowCompat.getInsetsController(window, view)
        bars.isAppearanceLightStatusBars = dark
        onPauseOrDispose { bars.isAppearanceLightStatusBars = darkOnTheme }
    }
}

private const val HALF_LUMINANCE = 0.5f

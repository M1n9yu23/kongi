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

import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.debugyu.kongi.core.designsystem.R
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * For a screen with a picture under the status bar. Draws the bar's icons dark or light, as [dark]
 * says, while the screen that calls this is in front. As soon as a screen without a picture starts to
 * come in, they go back to what the theme's own background needs. A screen that calls this too has
 * them its own way from the start, so that they do not change twice on the way there.
 *
 * With null for [dark], as long as the screen does not know its picture yet, they stay as the screen
 * before it had them.
 */
@Composable
fun StatusBarIcons(dark: Boolean?) {
    val window = LocalActivity.current?.window ?: return
    val darkOnTheme = AppTheme.colorScheme.background.luminance() > HALF_LUMINANCE
    val pictures = remember(window) { PicturesUnderStatusBar.of(window) }
    val picture = remember { PictureUnderStatusBar() }
    DisposableEffect(pictures, picture) {
        pictures.shown += picture
        onDispose {
            pictures.shown -= picture
            pictures.applyTo(window)
        }
    }
    LifecycleResumeEffect(pictures, picture) {
        picture.isInFront = true
        pictures.applyTo(window)
        onPauseOrDispose {
            picture.isInFront = false
            pictures.applyTo(window)
        }
    }
    SideEffect {
        picture.dark = dark
        pictures.darkOnTheme = darkOnTheme
        pictures.applyTo(window)
    }
}

/** What one screen has under the status bar, and whether that screen is the one in front. */
internal class PictureUnderStatusBar(var dark: Boolean? = null, var isInFront: Boolean = false)

/**
 * The pictures of the screens a window shows, latest last: two while one of them gives way to the
 * other. Only touched from the main thread.
 */
internal class PicturesUnderStatusBar {
    val shown = mutableListOf<PictureUnderStatusBar>()
    var darkOnTheme = false

    /** Whether the icons have to be dark now. */
    fun needDarkIcons(): Boolean {
        val isLeavingForPlainScreen = shown.size == 1 && !shown.single().isInFront
        if (isLeavingForPlainScreen) return darkOnTheme
        val known = shown.filter { it.dark != null }
        return (known.find { it.isInFront } ?: known.lastOrNull())?.dark ?: darkOnTheme
    }

    fun applyTo(window: Window) {
        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = needDarkIcons()
    }

    companion object {
        /** The ones of [window], which every screen in it shares. */
        fun of(window: Window): PicturesUnderStatusBar {
            val view = window.decorView
            return view.getTag(R.id.pictures_under_status_bar) as? PicturesUnderStatusBar
                ?: PicturesUnderStatusBar()
                    .also { view.setTag(R.id.pictures_under_status_bar, it) }
        }
    }
}

private const val HALF_LUMINANCE = 0.5f

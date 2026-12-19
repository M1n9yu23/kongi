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

package com.debugyu.kongi.core.presentation

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND

/**
 * The shape of the current window, which a screen reads once and passes to the layouts whose
 * structure changes with it.
 *
 * Follows the window, not the keyboard: opening the keyboard does not change the value, so a
 * layout that branches on it keeps its text field focused while the user types.
 */
@Composable
fun currentDeviceConfiguration(): DeviceConfiguration =
    DeviceConfiguration.fromWindowSizeClass(currentWindowAdaptiveInfoV2().windowSizeClass)

/**
 * The window's shape, named after the device that usually has it. A phone in split screen is
 * [MOBILE_PORTRAIT] and a large tablet in portrait is [DESKTOP]: the values describe the space a
 * layout has, never what the hardware can do, and change when the window is rotated or resized.
 */
enum class DeviceConfiguration {
    /** Under 600dp wide, whatever the height: too narrow for two columns side by side. */
    MOBILE_PORTRAIT,

    /** At least 600dp wide and under 480dp tall, as a phone on its side. */
    MOBILE_LANDSCAPE,

    /** 600 to 839dp wide and at least 480dp tall. */
    TABLET_PORTRAIT,

    /** At least 840dp wide and 480 to 899dp tall. */
    TABLET_LANDSCAPE,

    /** At least 840dp wide and 900dp tall. */
    DESKTOP,
    ;

    companion object {
        /**
         * Classifies [windowSizeClass] by height first, since a short window cannot hold a vertical
         * stack whatever its width. Uses the breakpoint checks rather than the class's lower
         * bounds, which are bucket values and not the window's size.
         */
        fun fromWindowSizeClass(windowSizeClass: WindowSizeClass): DeviceConfiguration {
            val mediumWidth = windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)
            val expandedWidth =
                windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)
            val mediumHeight =
                windowSizeClass.isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND)
            val expandedHeight =
                windowSizeClass.isHeightAtLeastBreakpoint(HEIGHT_DP_EXPANDED_LOWER_BOUND)
            return when {
                !mediumHeight -> if (mediumWidth) MOBILE_LANDSCAPE else MOBILE_PORTRAIT
                !mediumWidth -> MOBILE_PORTRAIT
                !expandedWidth -> TABLET_PORTRAIT
                !expandedHeight -> TABLET_LANDSCAPE
                else -> DESKTOP
            }
        }
    }
}

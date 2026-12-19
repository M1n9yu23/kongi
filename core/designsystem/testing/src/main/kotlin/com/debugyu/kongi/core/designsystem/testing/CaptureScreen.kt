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

package com.debugyu.kongi.core.designsystem.testing

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage

/**
 * The device every screenshot is rendered on: a Pixel 6a, the phone the app is checked on, at its
 * real density so that art pixels round to device pixels the same way.
 *
 * [SDK] is pinned so that baselines do not move when compileSdk does. It is 35 rather than the
 * emulator's 36 because Robolectric runs SDK 36 only on Java 21, and the tests run on Java 17; the
 * app bundles its font, so the two render the same.
 */
object ScreenshotDevice {
    const val SDK = 35
    const val QUALIFIERS = "w411dp-h914dp-420dpi"

    /** The largest font size the system settings offer. */
    const val LARGE_FONT_SCALE = 2f
}

/**
 * How far the clock moves before every capture. Long enough for enter animations to settle, and
 * the same instant in every image, so endless loops such as Kongi's breathing are always caught on
 * the same frame.
 */
private const val FROZEN_FRAME_MILLIS = 300L

/**
 * Renders [content] with the clock held, captures it to `<test class>.<test method>.png` and
 * checks the same frame for accessibility within [scope].
 *
 * Every capture goes through here: with the clock running, an endless animation keeps Compose
 * from ever going idle and the capture times out. Checking every capture means every theme and
 * font scale a screen is drawn in is checked too.
 */
fun ComposeContentTestRule.captureScreen(
    scope: AccessibilityScope = AccessibilityScope.Screen,
    content: @Composable () -> Unit,
) {
    mainClock.autoAdvance = false
    setContent(content)
    mainClock.advanceTimeBy(FROZEN_FRAME_MILLIS)
    onRoot().captureRoboImage()
    assertAccessible(onRoot(), scope)
}

/**
 * Captures [content] inside [AppTheme], on the screen background with the screen margin around it,
 * with the background's content colour as a screen's scaffold provides it.
 *
 * The theme follows the system setting, so a test's `+night` qualifier selects the dark theme.
 */
fun ComposeContentTestRule.captureThemed(
    scope: AccessibilityScope = AccessibilityScope.Screen,
    content: @Composable () -> Unit,
) = captureScreen(scope) {
    AppTheme {
        Surface(color = AppTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(AppTheme.spacing.screenMargin)) { content() }
        }
    }
}

/**
 * Shows [content], which opens a dialog over a screen, inside [AppTheme] on the screen background
 * and captures the whole screen with every window on it.
 *
 * A dialog is a window of its own: the root of the test's content does not contain it, and the
 * dialog node alone would lose the screen its scrim shades. The accessibility check runs on the
 * dialog's window, the one a screen reader is confined to while it is open.
 */
@OptIn(ExperimentalRoborazziApi::class)
fun ComposeContentTestRule.captureThemedDialog(content: @Composable () -> Unit) {
    mainClock.autoAdvance = false
    setContent {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                content()
            }
        }
    }
    mainClock.advanceTimeBy(FROZEN_FRAME_MILLIS)
    captureScreenRoboImage()
    assertAccessible(onNode(isDialog()), AccessibilityScope.Screen)
}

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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import kotlinx.coroutines.delay

/**
 * Shows the message [hostState] holds as a panel in the inverse colours, for the `snackbarHost`
 * slot of a `Scaffold`. It slides up in the stepped screen transition and back down when it
 * times out or is dismissed.
 *
 * A message stays as long as its `SnackbarDuration` asks, longer when the user's accessibility
 * settings ask for more time to read, and screen readers announce it without interrupting. Only
 * the message is shown; an action label given to `showSnackbar` is ignored for now.
 */
@Composable
fun PixelSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    val current = hostState.currentSnackbarData
    val accessibilityManager = LocalAccessibilityManager.current
    LaunchedEffect(current) {
        if (current == null) return@LaunchedEffect
        val millis = current.visuals.duration.timeoutMillis(accessibilityManager)
            ?: return@LaunchedEffect
        delay(millis)
        current.dismiss()
    }
    val motion = AppTheme.motion
    AnimatedContent(
        targetState = current,
        modifier = modifier,
        transitionSpec = {
            val spec = tween<IntOffset>(motion.transition, easing = motion.steppedEasing)
            (slideInVertically(spec) { it } togetherWith slideOutVertically(spec) { it })
                .using(SizeTransform(clip = false) { _, _ -> snap() })
        },
        contentAlignment = Alignment.BottomCenter,
        label = "snackbar",
    ) { data ->
        if (data != null) PixelSnackbar(message = data.visuals.message)
    }
}

/** One message on an inverse panel across the screen, inside the screen margins. */
@Composable
internal fun PixelSnackbar(message: String, modifier: Modifier = Modifier) {
    val scheme = AppTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppTheme.spacing.screenMargin)
            .pixelFrame(AppTheme.shapes.panel, face = scheme.inverseSurface, line = scheme.outline)
            .heightIn(min = SnackbarTokens.MinHeight)
            .padding(SnackbarTokens.ContentPadding)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = message,
            color = scheme.inverseOnSurface,
            style = AppTheme.typography.bodyMedium,
        )
    }
}

/**
 * Returns how long a message of this duration stays, stretched by the user's accessibility
 * timeout setting, or null for one that stays until dismissed. The base times are Material's.
 */
private fun SnackbarDuration.timeoutMillis(accessibilityManager: AccessibilityManager?): Long? {
    val base = when (this) {
        SnackbarDuration.Short -> SnackbarTokens.SHORT_MILLIS
        SnackbarDuration.Long -> SnackbarTokens.LONG_MILLIS
        SnackbarDuration.Indefinite -> return null
    }
    return accessibilityManager?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = base,
        containsIcons = false,
        containsText = true,
        containsControls = false,
    ) ?: base
}

private object SnackbarTokens {
    const val SHORT_MILLIS = 4_000L
    const val LONG_MILLIS = 10_000L

    /** A one-line message is as tall as a button. */
    val MinHeight = 48.dp
    val ContentPadding = 12.dp
}

@Composable
private fun PixelSnackbarPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            PixelSnackbar(message = "저장 공간이 부족해서 기록하지 못했어요. 공간을 비운 뒤 다시 눌러 주세요.")
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelSnackbarLightPreview() = PixelSnackbarPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelSnackbarDarkPreview() = PixelSnackbarPreview(darkTheme = true)

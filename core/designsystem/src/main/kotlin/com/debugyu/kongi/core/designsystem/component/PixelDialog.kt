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

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale

/** A [PixelDialog] that says [message] between its title and its [buttons]. */
@Composable
internal fun PixelDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    buttons: @Composable FlowRowScope.() -> Unit,
) = PixelDialog(title = title, onDismiss = onDismiss, buttons = buttons) {
    DialogMessage(message)
}

/**
 * The frame of the app's dialogs: a panel with [title], [content] and a row of [buttons], in the
 * middle of a shaded screen. [onDismiss] runs on the back gesture and a tap outside the panel.
 *
 * The panel stays clear of the keyboard and scrolls when it is taller than the room left, as with
 * a large font on a phone held sideways.
 *
 * The screen behind is shaded with a checkerboard of the scrim colour, one UI pixel per cell,
 * instead of the platform's translucent dim, which would blend colours outside the palette.
 */
@Composable
internal fun PixelDialog(
    title: String,
    onDismiss: () -> Unit,
    buttons: @Composable FlowRowScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val view = LocalView.current
        val lightBackground = AppTheme.colorScheme.background.luminance() > HALF_LUMINANCE
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            window.setDimAmount(0f)
            // The dialog window draws behind the status bar, so it picks the icon colour itself.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                lightBackground
        }
        val currentOnDismiss by rememberUpdatedState(onDismiss)
        val placement = remember { DialogPlacement() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .ditherScrim(AppTheme.colorScheme.scrim, AppTheme.spacing.uiPixel)
                .onPlaced { placement.screen = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (!placement.isOnPanel(offset)) currentOnDismiss()
                    }
                }
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(AppTheme.spacing.screenMargin),
            contentAlignment = Alignment.Center,
        ) {
            DialogPanel(
                title = title,
                buttons = buttons,
                modifier = Modifier.onPlaced { placement.panel = it },
                content = content,
            )
        }
    }
}

@Composable
private fun DialogMessage(message: String) = Text(
    text = message,
    color = AppTheme.colorScheme.onSurface,
    style = AppTheme.typography.bodyLarge,
)

@Composable
private fun DialogPanel(
    title: String,
    buttons: @Composable FlowRowScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scheme = AppTheme.colorScheme
    PixelPanel(
        modifier = modifier
            .widthIn(max = DialogTokens.MaxWidth)
            .semantics { paneTitle = title },
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(DialogTokens.ContentGap),
        ) {
            Text(
                text = title,
                color = scheme.onSurface,
                style = AppTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            content()
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    AppTheme.spacing.itemGap,
                    Alignment.End,
                ),
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
            ) {
                buttons()
            }
        }
    }
}

/** Where the full-screen box and the panel ended up, to tell a tap outside the panel. */
private class DialogPlacement {
    var screen: LayoutCoordinates? = null
    var panel: LayoutCoordinates? = null

    fun isOnPanel(offset: Offset): Boolean {
        val screen = screen ?: return false
        val panel = panel?.takeIf { it.isAttached } ?: return false
        return screen.localBoundingBoxOf(panel).contains(offset)
    }
}

/**
 * Covers the box with a checkerboard of [color] whose cells are one [unit] square, rounded down
 * to whole device pixels. Half the pixels keep the colour behind, so the screen reads as shaded
 * without a single new colour.
 */
private fun Modifier.ditherScrim(color: Color, unit: Dp): Modifier = drawWithCache {
    val unitPx = PixelScale.unitPx(unit, this)
    val u = unitPx.toFloat()
    val tile = ImageBitmap(2 * unitPx, 2 * unitPx)
    Canvas(tile).apply {
        val paint = Paint().apply { this.color = color }
        drawRect(0f, 0f, u, u, paint)
        drawRect(u, u, 2 * u, 2 * u, paint)
    }
    // No filtering: the default would blend neighbouring cells at the tile seams.
    val paint = Paint().apply {
        shader = ImageShader(tile, TileMode.Repeated, TileMode.Repeated)
        filterQuality = FilterQuality.None
        isAntiAlias = false
    }
    onDrawBehind {
        drawIntoCanvas { it.drawRect(0f, 0f, size.width, size.height, paint) }
    }
}

private const val HALF_LUMINANCE = 0.5f

private object DialogTokens {
    val MaxWidth = 360.dp
    val ContentGap = 16.dp
}

@Composable
private fun DialogPanelPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(AppTheme.colorScheme.background)
                .ditherScrim(AppTheme.colorScheme.scrim, AppTheme.spacing.uiPixel)
                .padding(16.dp),
        ) {
            DialogPanel(
                title = "습관을 지울까요?",
                buttons = {
                    SecondaryActionButton(text = "취소", onClick = {})
                    DestructiveActionButton(text = "삭제", onClick = {})
                },
            ) {
                DialogMessage("지금까지의 기록도 함께 지워지고 되돌릴 수 없어요.")
            }
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun DialogPanelLightPreview() = DialogPanelPreview(darkTheme = false)

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun DialogPanelDarkPreview() = DialogPanelPreview(darkTheme = true)

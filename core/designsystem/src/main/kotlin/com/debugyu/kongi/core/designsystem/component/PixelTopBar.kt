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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale

/**
 * The bar at the top of a screen: [title], marked as a heading, with an optional
 * [navigationIcon] before it and [actions] after it, both usually [PixelIconButton]s: back with
 * [AppIcons.Back] before, and up to two actions after.
 *
 * It sits below the status bar and display cutout on its own, so a screen places it at the very
 * top without padding. A line one UI pixel thick in the divider colour separates it from the
 * content, which scrolls under its solid background. A title too long for one line, as with a
 * large font or beside an action, wraps to a second line and the bar grows; past two lines it ends
 * in an ellipsis.
 */
@Composable
fun PixelTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val scheme = AppTheme.colorScheme
    val unit = AppTheme.spacing.uiPixel
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.surface)
            .drawBehind {
                val unitPx = PixelScale.unitPx(unit, this).toFloat()
                drawRect(
                    color = scheme.outlineVariant,
                    topLeft = Offset(0f, size.height - unitPx),
                    size = Size(size.width, unitPx),
                )
            }
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            .heightIn(min = TopBarTokens.MinHeight)
            .padding(horizontal = TopBarTokens.EdgePadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        navigationIcon()
        Text(
            text = title,
            color = scheme.onSurface,
            style = AppTheme.typography.titleLarge,
            maxLines = TopBarTokens.TITLE_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = TopBarTokens.TitlePadding)
                .semantics { heading() },
        )
        actions()
    }
}

private object TopBarTokens {
    /** Enough for a long title at double font size; more would push the content off screen. */
    const val TITLE_MAX_LINES = 2

    val MinHeight = 64.dp

    /** With [TitlePadding], puts a title with no icon before it at the screen margin. */
    val EdgePadding = 4.dp
    val TitlePadding = 12.dp
}

@Preview(name = "Light")
@Composable
private fun PixelTopBarLightPreview() {
    AppTheme(darkTheme = false) {
        PixelTopBar(
            title = "아침 물 한 잔",
            navigationIcon = {
                PixelIconButton(icon = AppIcons.Back, contentDescription = "뒤로", onClick = {})
            },
            actions = {
                PixelIconButton(icon = AppIcons.Edit, contentDescription = "수정", onClick = {})
            },
        )
    }
}

@Preview(name = "Dark")
@Composable
private fun PixelTopBarDarkPreview() {
    AppTheme(darkTheme = true) {
        PixelTopBar(
            title = "아주 길어서 한 줄에 다 들어가지 않는 습관 이름",
            navigationIcon = {
                PixelIconButton(icon = AppIcons.Back, contentDescription = "뒤로", onClick = {})
            },
            actions = {
                PixelIconButton(icon = AppIcons.Edit, contentDescription = "수정", onClick = {})
                PixelIconButton(icon = AppIcons.Delete, contentDescription = "삭제", onClick = {})
            },
        )
    }
}

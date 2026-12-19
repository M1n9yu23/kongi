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

package com.debugyu.kongi.feature.settings.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.debugyu.kongi.core.designsystem.component.PixelOptionTile
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.feature.settings.impl.R

/**
 * The theme choice under its heading: a row of three tiles, one per [ThemeMode], with [selected]
 * pushed in. Tapping another tile calls [onSelect] with its mode; the tiles are one radio group
 * for screen readers.
 */
@Composable
internal fun ThemePicker(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val scheme = AppTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
        Text(
            text = stringResource(R.string.settings_theme),
            color = scheme.onSurface,
            style = AppTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        TilesInRowOrStack(
            gap = spacing.chipGap,
            modifier = Modifier.fillMaxWidth().selectableGroup(),
        ) {
            ThemeMode.entries.forEach { mode ->
                val label = stringResource(mode.labelRes)
                val picked = mode == selected
                PixelOptionTile(
                    selected = picked,
                    onClick = { onSelect(mode) },
                    contentDescription = label,
                ) {
                    // The tile fills with the primary colour once picked, and leaves the text colour
                    // to its content.
                    Text(
                        text = label,
                        color = if (picked) scheme.onPrimary else scheme.onSurface,
                        style = AppTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Lays out the tiles of [content] side by side, each the same width and all as tall as the
 * tallest, so that a label a large font wraps onto two lines leaves no tile shorter than the rest.
 *
 * When one of them cannot fit its longest word in that width, as English "Device" at twice the
 * font size, the tiles stack at full width instead. Wrapping would split the word between two
 * lines. A text's least intrinsic width is the width of its longest word, which tells the two
 * cases apart before anything is measured.
 */
@Composable
private fun TilesInRowOrStack(
    gap: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { tiles, constraints ->
        val gapPx = gap.roundToPx()
        val width = constraints.maxWidth
        val tileWidth = ((width - gapPx * (tiles.size - 1)) / tiles.size).coerceAtLeast(0)
        val fitsInRow = tiles.all { it.minIntrinsicWidth(constraints.maxHeight) <= tileWidth }
        if (fitsInRow) {
            val height = tiles.maxOf { it.maxIntrinsicHeight(tileWidth) }
            val placed = tiles.map { it.measure(Constraints.fixed(tileWidth, height)) }
            layout(width, height) {
                placed.forEachIndexed { index, tile ->
                    tile.placeRelative(x = index * (tileWidth + gapPx), y = 0)
                }
            }
        } else {
            val placed = tiles.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
            val height = placed.sumOf { it.height } + gapPx * (placed.size - 1)
            layout(width, height) {
                var y = 0
                placed.forEach { tile ->
                    tile.placeRelative(x = 0, y = y)
                    y += tile.height + gapPx
                }
            }
        }
    }
}

private val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }

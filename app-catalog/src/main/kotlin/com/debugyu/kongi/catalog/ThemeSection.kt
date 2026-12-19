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

package com.debugyu.kongi.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import kotlin.math.roundToInt

/**
 * The theme's tokens on screen: colour roles in pairs, the art colours, the type scale with the
 * size each style snapped to on this device, the corner shapes and the prose style.
 */
@Composable
internal fun ThemeSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sectionGap),
    ) {
        ColorRoles()
        ArtColorRow()
        TypeScale()
        Shapes()
        Prose()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = AppTheme.typography.titleMedium)
}

/** Each container colour with the content colour meant to sit on it. */
@Composable
private fun ColorRoles() {
    val scheme = AppTheme.colorScheme
    // Token names, shown as they are spelled in code.
    val pairs = listOf(
        Triple("background", scheme.background, scheme.onBackground),
        Triple("surfaceContainer", scheme.surfaceContainer, scheme.onSurface),
        Triple("onSurfaceVariant", scheme.surfaceContainer, scheme.onSurfaceVariant),
        Triple("primary", scheme.primary, scheme.onPrimary),
        Triple("secondary", scheme.secondary, scheme.onSecondary),
        Triple("error", scheme.error, scheme.onError),
    )
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        SectionTitle(stringResource(R.string.catalog_theme_colors_title))
        pairs.forEach { (name, container, content) ->
            Box(
                modifier = Modifier
                    .clip(AppTheme.shapes.control)
                    .background(container)
                    .padding(AppTheme.spacing.itemGap),
            ) {
                Text(text = name, color = content, style = AppTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ArtColorRow() {
    val art = AppTheme.artColors
    val colors = with(art) {
        listOf(
            ink, tan, tanShade, cream, blush, leaf, leafDark, leafLight, coral, gold, blue,
            blueDark, fur, furShade, furSheen,
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        SectionTitle(stringResource(R.string.catalog_theme_art_title))
        // On the surface colour, since cream is the light background.
        FlowRow(
            modifier = Modifier
                .clip(AppTheme.shapes.control)
                .background(AppTheme.colorScheme.surfaceContainer)
                .padding(AppTheme.spacing.itemGap),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
        ) {
            colors.forEach { color -> Swatch(color) }
        }
    }
}

@Composable
private fun Swatch(color: Color) {
    Box(modifier = Modifier.size(ThemeSectionTokens.SwatchSize).background(color))
}

@Composable
private fun TypeScale() {
    val type = AppTheme.typography
    // Style names, shown as they are spelled in code.
    val styles = listOf(
        "headlineSmall" to type.headlineSmall,
        "titleLarge" to type.titleLarge,
        "titleMedium" to type.titleMedium,
        "bodyLarge" to type.bodyLarge,
        "bodyMedium" to type.bodyMedium,
        "labelLarge" to type.labelLarge,
        "labelSmall" to type.labelSmall,
    )
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        SectionTitle(stringResource(R.string.catalog_theme_type_title))
        styles.forEach { (name, style) -> TypeSample(name, style) }
    }
}

@Composable
private fun TypeSample(name: String, style: TextStyle) {
    val px = with(LocalDensity.current) { style.fontSize.toPx() }.roundToInt()
    Column {
        Text(
            text = stringResource(R.string.catalog_theme_type_caption, name, px),
            style = AppTheme.typography.labelSmall,
            color = AppTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = stringResource(R.string.catalog_theme_type_sample), style = style)
    }
}

@Composable
private fun Shapes() {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        SectionTitle(stringResource(R.string.catalog_theme_shapes_title))
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.screenMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Shape names, shown as they are spelled in code.
            ShapeSample("panel", AppTheme.shapes.panel)
            ShapeSample("control", AppTheme.shapes.control)
        }
    }
}

@Composable
private fun ShapeSample(name: String, shape: Shape) {
    Box(
        modifier = Modifier
            // At least the planned size, and larger when a large font needs the room.
            .sizeIn(
                minWidth = ThemeSectionTokens.ShapeWidth,
                minHeight = ThemeSectionTokens.ShapeHeight,
            )
            .clip(shape)
            .background(AppTheme.colorScheme.primary)
            .padding(AppTheme.spacing.itemGap),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = name, color = AppTheme.colorScheme.onPrimary)
    }
}

@Composable
private fun Prose() {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        SectionTitle(stringResource(R.string.catalog_theme_prose_title))
        Text(
            text = stringResource(R.string.catalog_theme_prose_sample),
            style = AppTheme.proseTextStyle,
        )
    }
}

private object ThemeSectionTokens {
    val SwatchSize = 20.dp
    val ShapeWidth = 120.dp
    val ShapeHeight = 48.dp
}

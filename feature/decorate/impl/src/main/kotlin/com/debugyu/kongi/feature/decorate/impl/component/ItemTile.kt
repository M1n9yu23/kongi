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

package com.debugyu.kongi.feature.decorate.impl.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.feature.decorate.impl.model.place
import com.debugyu.kongi.ui.house.FurniturePicture
import com.debugyu.kongi.ui.house.YardItemPicture

/**
 * Something that has a place in the house, in the list: a picture, its name, and what it costs or
 * whether the user has it and has it out. The one that [isPicked] is marked for screen readers only,
 * since the scene shows it.
 *
 * Given more height than it needs, as next to a tile with a longer name, it leaves the rest under
 * the name, so that the last lines of a row are level.
 */
@Composable
internal fun ItemTile(
    item: HouseItemUi,
    isPicked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val placeable = item.item as? PlaceableItem ?: return
    val scheme = AppTheme.colorScheme
    val onDark = scheme.background.luminance() < HALF_LUMINANCE
    PressableSurface(
        onClick = onClick,
        clickLabel = stringResource(clickLabelRes(item.status, placeable.place)),
        modifier = modifier
            .testTag(ItemTileTags.tileOf(placeable))
            .semantics { if (isPicked) selected = true },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = TileTokens.TopPadding, bottom = TileTokens.BottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (placeable) {
                is Furniture -> FurniturePicture(
                    item = placeable,
                    artPixelSize = AppTheme.spacing.uiPixel,
                    onDark = onDark,
                    color = item.color,
                )

                is YardItem -> YardItemPicture(placeable, AppTheme.spacing.uiPixel, onDark)
            }
            Text(
                text = stringResource(placeable.nameRes),
                color = scheme.onBackground,
                style = nameStyle(),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = TileTokens.NameSideGap)
                    .padding(top = TileTokens.NameGap, bottom = TileTokens.StatusGap),
            )
            ItemStatusLine(item, stringResource(statusRes(placeable.place)), onDark)
        }
    }
}

/**
 * Three tiles to a row on a phone of the usual width, each a small picture over one of the names in
 * [nameRes], and fewer where a word of these would be broken in two.
 */
@Composable
internal fun itemLayout(nameRes: List<Int>): TileLayout =
    TileLayout(minWidth = maxOf(TileTokens.MinWidth * tileScale(), minWidthFor(nameRes)))

@Composable
private fun minWidthFor(nameRes: List<Int>): Dp {
    val words = nameRes.flatMap { stringResource(it).split(' ') }
    val style = nameStyle()
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val widest = remember(words, style, measurer) {
        words.maxOfOrNull { measurer.measure(it, style).size.width } ?: 0
    }
    // In whole pixels, as the gaps are laid out: half a pixel less would break the widest word.
    return with(LocalDensity.current) { (widest + TileTokens.NameSideGap.roundToPx() * 2).toDp() }
}

@Composable
internal fun nameStyle(): TextStyle =
    AppTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal).withoutSpareRows()

private fun clickLabelRes(status: ItemStatus, place: HousePlace): Int = when (status) {
    ItemStatus.InUse -> R.string.decorate_action_pick

    ItemStatus.Owned -> when (place) {
        HousePlace.Cabin -> R.string.decorate_action_put
        HousePlace.Yard -> R.string.decorate_action_put_in_yard
    }

    ItemStatus.ForLeaves -> R.string.decorate_action_bring_home
}

private fun statusRes(place: HousePlace): Int = when (place) {
    HousePlace.Cabin -> R.string.decorate_status_in_cabin
    HousePlace.Yard -> R.string.decorate_status_in_yard
}

/** Tags tests find the tiles by. */
internal object ItemTileTags {
    fun tileOf(item: HouseItem): String = "item_decorate_list_${item.name}"
}

internal object TileTokens {
    val MinWidth = 118.dp
    val TopPadding = 7.8.dp
    val BottomPadding = 8.8.dp
    val NameGap = 2.dp
    val StatusGap = 3.5.dp
    val NameSideGap = 4.dp
}

private const val HALF_LUMINANCE = 0.5f

@Preview(showBackground = true)
@Composable
private fun ItemTilePreview() {
    AppTheme {
        Row {
            ItemStatus.entries.forEach { status ->
                ItemTile(HouseItemUi(YardItem.Swing, status), isPicked = false, onClick = {})
            }
        }
    }
}

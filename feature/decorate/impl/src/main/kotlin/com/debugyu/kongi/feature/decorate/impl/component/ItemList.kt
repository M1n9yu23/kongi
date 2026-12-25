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

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.DecorateState
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi

/**
 * Everything the section of [state] has, in as many columns as there is room for. Each section scrolls
 * for itself and starts at the top.
 *
 * [above] scrolls with the list. It is part of the first row: a list keeps its place by the row at its
 * top, and would hide what is put before that row while the screen is open.
 */
@Composable
internal fun ItemList(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    above: @Composable () -> Unit = {},
) = key(state.section) {
    if (state.items.all { it.item is PlaceableItem }) {
        val scale = LocalDensity.current.fontScale.coerceIn(1f, ListTokens.WIDEST_TILE)
        val minWidth = maxOf(
            ListTokens.TileMinWidth * scale,
            minWidthOfTiles(state.items.map { it.item }),
        )
        Rows(state.items, TileLayout(minWidth), above) { item, modifier ->
            ItemTile(
                item = item,
                isPicked = item.item == state.picked,
                onClick = { onAction(DecorateAction.OnItemClick(item.item)) },
                modifier = modifier,
            )
        }
    } else {
        val layout = TileLayout(
            minWidth = ListTokens.ChoiceMinWidth *
                LocalDensity.current.fontScale.coerceIn(1f, ListTokens.WIDEST_TILE),
            gap = ListTokens.ChoiceGap,
            sideMargin = AppTheme.spacing.screenMargin,
            topGap = ListTokens.ChoiceTopGap,
            rowGap = ListTokens.ChoiceRowGap,
        )
        Rows(state.items, layout, above) { item, modifier ->
            ChoiceTile(
                item = item,
                section = state.section,
                yard = state.yard,
                light = state.conditions.light,
                onClick = { onAction(DecorateAction.OnItemClick(item.item)) },
                modifier = modifier,
            )
        }
    }
}

/** How the tiles of a list are spread out. [topGap] is above the first row, also under a heading. */
private data class TileLayout(
    val minWidth: Dp,
    val gap: Dp = 0.dp,
    val sideMargin: Dp = 0.dp,
    val topGap: Dp = 0.dp,
    val rowGap: Dp = 0.dp,
)

@Composable
private fun Rows(
    items: List<HouseItemUi>,
    layout: TileLayout,
    above: @Composable () -> Unit,
    tile: @Composable (HouseItemUi, Modifier) -> Unit,
) = BoxWithConstraints {
    val room = maxWidth - layout.sideMargin * 2 + layout.gap
    val columns = (room / (layout.minWidth + layout.gap)).toInt().coerceAtLeast(1)
    // Whole pixels rather than weights, which may round to one pixel less than the height of a row
    // is worked out for: a name could then wrap to a line there is no room for.
    val tileWidth = with(LocalDensity.current) {
        val gaps = layout.sideMargin.roundToPx() * 2 + layout.gap.roundToPx() * (columns - 1)
        ((constraints.maxWidth - gaps) / columns).toDp()
    }
    // Rows rather than a grid, whose tiles would each be as high as they need and not line up.
    val rows = items.groupBy { it.item.headingRes }.values.flatMap { it.chunked(columns) }
    LazyColumn(
        contentPadding = listEndPadding(),
        modifier = Modifier.fillMaxSize().testTag(ItemListTags.LIST),
    ) {
        itemsIndexed(rows, key = { _, row -> row.first().item.key }) { index, row ->
            Column {
                if (index == 0) above()
                val heading = row.first().item.headingRes
                val isFirstOfItsKind =
                    index == 0 || rows[index - 1].first().item.headingRes != heading
                if (heading != null && isFirstOfItsKind) Heading(heading)
                Row(
                    modifier = Modifier
                        .padding(horizontal = layout.sideMargin)
                        .padding(top = if (isFirstOfItsKind) layout.topGap else layout.rowGap)
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(layout.gap),
                ) {
                    row.forEach { item -> tile(item, Modifier.width(tileWidth).fillMaxHeight()) }
                }
            }
        }
    }
}

@Composable
private fun Heading(@StringRes textRes: Int) = Text(
    text = stringResource(textRes),
    color = AppTheme.colorScheme.onBackground,
    style = AppTheme.typography.titleMedium.withoutSpareRows(),
    modifier = Modifier
        .padding(horizontal = AppTheme.spacing.screenMargin)
        .padding(top = ListTokens.HeadingTopGap)
        .semantics { heading() },
)

/** What the kind of thing is called where a section has more than one, or null. */
private val HouseItem.headingRes: Int?
    get() = when (this) {
        is YardFence -> R.string.decorate_fence
        is YardGround -> R.string.decorate_ground
        else -> null
    }

/** Unlike the item itself, this can be saved with the place of the list. */
private val HouseItem.key: String get() = "${headingRes ?: 0}_$name"

/** Room under the last row, above the navigation bar the list scrolls behind. */
@Composable
private fun listEndPadding(): PaddingValues = WindowInsets.safeDrawing
    .only(WindowInsetsSides.Bottom)
    .add(WindowInsets(bottom = AppTheme.spacing.sectionGap))
    .asPaddingValues()

/** Tags tests find the list by. */
internal object ItemListTags {
    const val LIST = "list_decorate_items"
}

private object ListTokens {
    /** Three to a row on a phone of the usual width. */
    val TileMinWidth = 118.dp

    /** Two to a row on any phone. */
    val ChoiceMinWidth = 140.dp
    const val WIDEST_TILE = 1.5f
    val ChoiceGap = 11.4.dp
    val ChoiceTopGap = 6.9.dp
    val ChoiceRowGap = 4.6.dp
    val HeadingTopGap = 16.dp
}

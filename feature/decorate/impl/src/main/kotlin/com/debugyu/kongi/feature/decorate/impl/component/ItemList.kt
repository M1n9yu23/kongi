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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.DecorateState
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi

/**
 * Everything the section of [state] has, in as many columns as there is room for. [above] scrolls with
 * the list.
 */
@Composable
internal fun ItemList(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    above: @Composable () -> Unit = {},
) {
    if (state.items.all { it.item is PlaceableItem }) {
        val minWidth = maxOf(
            ListTokens.TileMinWidth * tileScale(),
            minWidthOfTiles(state.items.map { it.item }),
        )
        ItemRows(state.items, TileLayout(minWidth), above) { item, modifier ->
            ItemTile(
                item = item,
                isPicked = item.item == state.picked,
                onClick = { onAction(DecorateAction.OnItemClick(item.item)) },
                modifier = modifier,
            )
        }
    } else {
        ItemRows(state.items, choiceLayout(), above) { item, modifier ->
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

@Composable
private fun ItemRows(
    items: List<HouseItemUi>,
    layout: TileLayout,
    above: @Composable () -> Unit,
    tile: @Composable (HouseItemUi, Modifier) -> Unit,
) = TileRows(
    items = items,
    keyOf = { it.item.key },
    layout = layout,
    above = above,
    headingOf = { it.item.headingRes },
    tile = tile,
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

private object ListTokens {
    /** Three to a row on a phone of the usual width. */
    val TileMinWidth = 118.dp
}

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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelTool
import com.debugyu.kongi.core.designsystem.component.PixelToolbox
import com.debugyu.kongi.core.designsystem.component.PixelToolboxDefaults
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.SceneArea
import com.debugyu.kongi.ui.house.SceneScope
import com.debugyu.kongi.ui.house.area

/**
 * What can be done with [piece], which is in [color] if it comes in several, in a box that points
 * at it from wherever it hides the least of Kongi's [face], and then of what is at [others]. Keeps
 * [topInset] pixels clear at the top of the scene, and if it can the part [controls] returns, which
 * would be in front of it.
 */
@Composable
internal fun SceneScope.PieceToolbox(
    piece: PlacedItem,
    color: ItemColor?,
    face: SceneArea,
    others: List<SceneArea>,
    topInset: Int,
    controls: () -> IntRect?,
    onAction: (DecorateAction) -> Unit,
) {
    var placement by remember { mutableStateOf(ToolboxPlacement(IntOffset.Zero, 0, true)) }
    PixelToolbox(
        tools = listOfNotNull(
            PixelTool(stringResource(R.string.decorate_flip), PieceToolboxTags.BTN_FLIP) {
                onAction(DecorateAction.OnFlip(piece.item))
            }.takeIf { piece.item.isFlippable },
            color?.let {
                PixelTool(
                    text = stringResource(R.string.decorate_color),
                    testTag = PieceToolboxTags.BTN_COLOR,
                    state = stringResource(it.nameRes),
                ) { onAction(DecorateAction.OnColorClick(piece.item)) }
            },
            PixelTool(stringResource(R.string.decorate_put_away), PieceToolboxTags.BTN_PUT_AWAY) {
                onAction(DecorateAction.OnPutAway(piece.item))
            },
        ),
        isTailDown = { placement.isAbove },
        tailX = { placement.tailX },
        modifier = Modifier.layout { measurable, constraints ->
            val margin = ToolboxTokens.EdgeMargin.roundToPx()
            val box = measurable.measure(
                constraints.copy(
                    minWidth = 0,
                    minHeight = 0,
                    maxWidth = (constraints.maxWidth - 2 * margin).coerceAtLeast(0),
                ),
            )
            placement = placeToolbox(
                size = IntSize(box.width, box.height),
                target = boundsOf(piece.area),
                face = boundsOf(face),
                others = others.map(::boundsOf),
                controls = controls(),
                bounds = IntRect(
                    left = margin,
                    top = topInset,
                    right = constraints.maxWidth - margin,
                    bottom = constraints.maxHeight,
                ),
                gap = PixelToolboxDefaults.TailReach.roundToPx() +
                    ToolboxTokens.TailGap.roundToPx(),
                tailMargin = ToolboxTokens.TailMargin.roundToPx(),
            )
            layout(constraints.maxWidth, constraints.maxHeight) { box.place(placement.offset) }
        },
    )
}

/** Tags tests find the tools by. */
internal object PieceToolboxTags {
    const val BTN_FLIP = "btn_decorate_flip"
    const val BTN_COLOR = "btn_decorate_color"
    const val BTN_PUT_AWAY = "btn_decorate_put_away"
}

private object ToolboxTokens {
    val EdgeMargin = 8.dp

    /** Between the tail and the band around the piece, which is drawn past the piece's own area. */
    val TailGap = 2.dp

    /** Half as wide as the tail, and the box's corner. */
    val TailMargin = 16.dp
}

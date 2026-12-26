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

package com.debugyu.kongi.feature.weartoday.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.ui.pet.KongiAtHomeState
import com.debugyu.kongi.ui.pet.KongiOnGrass

/** The edge of the screen a [LeafBand] slides in from. */
internal enum class LeafBandEdge { Top, Bottom }

/**
 * Kongi catching its leaf in a band across the screen, for a habit checked off further down the list
 * than Kongi itself can be seen. It slides in from [edge], and out again when that becomes null.
 *
 * It covers the rows under it, which cannot be tapped then; touching it calls [onDismiss]. Screen
 * readers skip it, as the habit's own button already says that it is done.
 */
@Composable
internal fun BoxScope.LeafBand(
    edge: LeafBandEdge?,
    kongi: KongiAtHomeState,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = edge == LeafBandEdge.Top,
        modifier = Modifier.align(Alignment.TopCenter),
        enter = slideInVertically(tween(LeafBandTokens.SLIDE_MILLIS)) { -it },
        exit = slideOutVertically(tween(LeafBandTokens.SLIDE_MILLIS)) { -it },
    ) {
        Band(kongi, LeafBandTokens.TopHeight, LeafBandTokens.TopGroundGap, onDismiss)
    }
    AnimatedVisibility(
        visible = edge == LeafBandEdge.Bottom,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(LeafBandTokens.SLIDE_MILLIS)) { it },
        exit = slideOutVertically(tween(LeafBandTokens.SLIDE_MILLIS)) { it },
    ) {
        Band(kongi, LeafBandTokens.BottomHeight, LeafBandTokens.BottomGroundGap, onDismiss) {
            // Without it the list would look as if it ended here.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LeafBandTokens.DividerHeight)
                    .background(WearAppTheme.colorScheme.outlineVariant),
            )
        }
    }
}

/**
 * Returns the edge whose band leaves more of a row from [rowTop] to [rowBottom] in view on a screen
 * [screenHeight] tall. The top wins when it covers no more than the bottom would: the rows there are
 * those the user has already been past.
 */
internal fun leafBandEdgeFor(rowTop: Dp, rowBottom: Dp, screenHeight: Dp): LeafBandEdge {
    val coveredByTop = LeafBandTokens.TopHeight - rowTop
    val coveredByBottom = rowBottom - (screenHeight - LeafBandTokens.BottomHeight)
    return if (coveredByTop <= 0.dp || coveredByTop <= coveredByBottom) {
        LeafBandEdge.Top
    } else {
        LeafBandEdge.Bottom
    }
}

@Composable
private fun Band(
    kongi: KongiAtHomeState,
    height: Dp,
    groundGap: Dp,
    onDismiss: () -> Unit,
    divider: @Composable () -> Unit = {},
) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(WearAppTheme.colorScheme.background)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    currentOnDismiss()
                }
            }
            .clearAndSetSemantics { testTag = LeafBandTags.BAND },
    ) {
        KongiOnGrass(
            state = kongi,
            artPixelSize = LeafBandTokens.ArtPixel,
            isGrassEndless = true,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = groundGap),
        )
        divider()
    }
}

internal object LeafBandTags {
    const val BAND = "img_wear_today_leaf_band"
}

private object LeafBandTokens {
    /** Three device pixels on a 2x watch, one fewer than at the top of the list. */
    val ArtPixel = 1.5.dp

    /** Kongi's tallest act and the grass, with room for the round edge above them. */
    val TopHeight = 78.dp
    val TopGroundGap = 2.5.dp

    /** Higher off the edge, where the round screen has room for a barbell. */
    val BottomHeight = 86.dp
    val BottomGroundGap = 18.5.dp
    val DividerHeight = 2.dp

    const val SLIDE_MILLIS = 200
}

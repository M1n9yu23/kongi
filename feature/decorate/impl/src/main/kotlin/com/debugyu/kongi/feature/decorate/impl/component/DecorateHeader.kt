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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PrimaryHeaderButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.ui.pet.LeafCount

/**
 * The screen's name, the [leaves] left to spend, undo and the button that closes the screen. The
 * leaves and the buttons move under the name together, still at the end of the line, where one line
 * has no room for all of it.
 */
@Composable
internal fun DecorateHeader(
    leaves: Int,
    canUndo: Boolean,
    onUndoClick: () -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppTheme.spacing.screenMargin),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.decorate_title),
            color = scheme.onBackground,
            style = AppTheme.typography.titleLarge.withoutSpareRows(),
            modifier = Modifier
                .padding(vertical = HeaderTokens.TitlePadding)
                .semantics { heading() },
        )
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            LeafCount(
                leaves = leaves,
                style = AppTheme.typography.titleMedium
                    .copy(color = scheme.onBackground)
                    .withoutSpareRows(),
                artPixelSize = HeaderTokens.LeafArtPixelSize,
                onDark = scheme.background.luminance() < HALF_LUMINANCE,
                modifier = Modifier
                    .testTag(DecorateHeaderTags.TEXT_LEAVES)
                    .padding(end = HeaderTokens.LeavesGap),
            )
            PixelIconButton(
                icon = AppIcons.Undo,
                contentDescription = stringResource(R.string.decorate_undo),
                onClick = onUndoClick,
                enabled = canUndo,
                modifier = Modifier.testTag(DecorateHeaderTags.BTN_UNDO),
            )
            PrimaryHeaderButton(
                text = stringResource(R.string.decorate_done),
                onClick = onDoneClick,
                modifier = Modifier
                    .testTag(DecorateHeaderTags.BTN_DONE)
                    .padding(start = HeaderTokens.ButtonGap, top = HeaderTokens.ButtonDrop)
                    // So that the row moves down as a whole before this wraps its text.
                    .width(IntrinsicSize.Max),
            )
        }
    }
}

/** Tags tests find the header's parts by. */
internal object DecorateHeaderTags {
    const val TEXT_LEAVES = "text_decorate_leaves"
    const val BTN_UNDO = "btn_decorate_undo"
    const val BTN_DONE = "btn_decorate_done"
}

private object HeaderTokens {
    /** Only makes a difference to large text, which would touch what is above and below it. */
    val TitlePadding = 6.dp
    val LeavesGap = 17.dp
    val ButtonGap = 5.dp

    /** The button's face hangs a little lower than the letters beside it. */
    val ButtonDrop = 2.dp

    /** The size of the scene's own pixels on a phone of the usual density, as on the today screen. */
    val LeafArtPixelSize = 2.7.dp
}

private const val HALF_LUMINANCE = 0.5f

@Preview(showBackground = true, widthDp = 411)
@Composable
private fun DecorateHeaderPreview() {
    AppTheme {
        DecorateHeader(leaves = 128, canUndo = true, onUndoClick = {}, onDoneClick = {})
    }
}

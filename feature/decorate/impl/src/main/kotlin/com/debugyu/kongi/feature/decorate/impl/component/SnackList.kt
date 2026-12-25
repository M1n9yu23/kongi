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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.SnackPicture

/** Every snack Kongi can be given, laid out like the furniture. [above] scrolls with the list. */
@Composable
internal fun SnackList(onAction: (DecorateAction) -> Unit, above: @Composable () -> Unit = {}) =
    TileRows(
        items = Snack.entries,
        keyOf = Snack::name,
        layout = itemLayout(Snack.entries.map { it.nameRes }),
        above = above,
    ) { snack, modifier ->
        SnackTile(
            snack = snack,
            onClick = { onAction(DecorateAction.OnSnackClick(snack)) },
            modifier = modifier,
        )
    }

/** A snack: a picture, its name, and the leaves it costs each time. Spaced like an [ItemTile]. */
@Composable
private fun SnackTile(snack: Snack, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = AppTheme.colorScheme
    val onDark = scheme.background.luminance() < HALF_LUMINANCE
    PressableSurface(
        onClick = onClick,
        clickLabel = stringResource(R.string.decorate_action_give),
        modifier = modifier.testTag(SnackListTags.tileOf(snack)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = TileTokens.TopPadding, bottom = TileTokens.BottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SnackPicture(snack, artPixelSize = AppTheme.spacing.uiPixel, onDark = onDark)
            Text(
                text = stringResource(snack.nameRes),
                color = scheme.onBackground,
                style = nameStyle(),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = TileTokens.NameSideGap)
                    .padding(top = TileTokens.NameGap, bottom = TileTokens.StatusGap),
            )
            Price(snack.price, onDark)
        }
    }
}

/** Tags tests find the tiles by. */
internal object SnackListTags {
    fun tileOf(snack: Snack): String = "item_decorate_snack_${snack.name}"
}

private const val HALF_LUMINANCE = 0.5f

@Preview(showBackground = true)
@Composable
private fun SnackTilePreview() = AppTheme {
    Row {
        SnackTile(Snack.Watermelon, onClick = {})
        SnackTile(Snack.StrawberryCake, onClick = {})
    }
}

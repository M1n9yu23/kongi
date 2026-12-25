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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.ui.pet.LeafCount

/**
 * What [item] costs, that the user has it, or, after a check mark, [inUseText]. A landscape also comes
 * as a present with a postcard from there, and says so beside its price.
 */
@Composable
internal fun ItemStatusLine(
    item: HouseItemUi,
    inUseText: String,
    onDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    when (item.status) {
        ItemStatus.ForLeaves -> if (item.item is YardBackdrop) {
            FlowRow(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(StatusTokens.HintGap),
            ) {
                Price(item.item.price, onDark)
                StatusText(stringResource(R.string.decorate_or_postcard), scheme.onSurfaceVariant)
            }
        } else {
            Price(item.item.price, onDark, modifier)
        }

        ItemStatus.InUse -> CheckedText(inUseText, modifier)

        ItemStatus.Owned -> StatusText(
            text = stringResource(R.string.decorate_status_owned),
            color = scheme.onSurfaceVariant,
            modifier = modifier,
        )
    }
}

/** How many leaves something costs. */
@Composable
internal fun Price(leaves: Int, onDark: Boolean, modifier: Modifier = Modifier) = LeafCount(
    leaves = leaves,
    style = AppTheme.typography.labelMedium
        .copy(color = AppTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        .withoutSpareRows(),
    artPixelSize = AppTheme.spacing.uiPixel,
    onDark = onDark,
    description = pluralStringResource(R.plurals.decorate_price, leaves, leaves),
    modifier = modifier,
)

/** [text] after a check mark, for what is in use. */
@Composable
internal fun CheckedText(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
) {
    val scheme = AppTheme.colorScheme
    Row(
        // Centres the words rather than the check mark, whose first columns are nearly empty.
        modifier = modifier.padding(end = AppTheme.spacing.uiPixel),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StatusTokens.CheckGap),
    ) {
        PixelSprite(
            sheet = remember(scheme.primary) { checkMark(scheme.primary) },
            artPixelSize = AppTheme.spacing.uiPixel,
            contentDescription = null,
        )
        StatusText(text, scheme.onBackground, textAlign = textAlign)
    }
}

@Composable
private fun StatusText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
) = Text(
    text = text,
    color = color,
    style = AppTheme.typography.labelMedium.withoutSpareRows(),
    textAlign = textAlign,
    modifier = modifier,
)

private fun checkMark(color: Color) =
    SpriteSheet.of(listOf(CheckMark), PixelPalette(mapOf('x' to color)))

private val CheckMark = PixelGrid.parse(
    """
    ......x
    .....xx
    x...xx.
    xx.xx..
    .xxx...
    ..x....
    """,
)

private object StatusTokens {
    val CheckGap = 4.dp
    val HintGap = 6.dp
}

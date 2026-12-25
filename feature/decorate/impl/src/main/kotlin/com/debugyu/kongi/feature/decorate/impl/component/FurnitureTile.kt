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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureStatus
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureUi
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.FurniturePicture
import com.debugyu.kongi.ui.pet.LeafCount

/**
 * A piece of [furniture] in the list: a picture, its name, and what it costs or whether the user has
 * it and has it out. The one that [isPicked] in the room is marked for screen readers only, since
 * the room shows it.
 *
 * Given more height than it needs, as next to a tile with a longer name, it leaves the rest under
 * the name, so that the last lines of a row are level.
 */
@Composable
internal fun FurnitureTile(
    furniture: FurnitureUi,
    isPicked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    val onDark = scheme.background.luminance() < HALF_LUMINANCE
    PressableSurface(
        onClick = onClick,
        clickLabel = stringResource(furniture.status.clickLabelRes),
        modifier = modifier
            .testTag(FurnitureTileTags.tileOf(furniture.item))
            .semantics { if (isPicked) selected = true },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = TileTokens.TopPadding, bottom = TileTokens.BottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FurniturePicture(
                item = furniture.item,
                artPixelSize = AppTheme.spacing.uiPixel,
                onDark = onDark,
            )
            Text(
                text = stringResource(furniture.item.nameRes),
                color = scheme.onBackground,
                style = AppTheme.typography.titleMedium
                    .copy(fontWeight = FontWeight.Normal)
                    .withoutSpareRows(),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = TileTokens.NameSideGap)
                    .padding(top = TileTokens.NameGap, bottom = TileTokens.StatusGap),
            )
            Status(furniture, onDark)
        }
    }
}

@Composable
private fun Status(furniture: FurnitureUi, onDark: Boolean) {
    val scheme = AppTheme.colorScheme
    when (furniture.status) {
        FurnitureStatus.ForLeaves -> {
            val price = furniture.item.price
            LeafCount(
                leaves = price,
                style = AppTheme.typography.labelMedium
                    .copy(color = scheme.onBackground, fontWeight = FontWeight.Bold)
                    .withoutSpareRows(),
                artPixelSize = AppTheme.spacing.uiPixel,
                onDark = onDark,
                description = pluralStringResource(R.plurals.decorate_price, price, price),
            )
        }

        FurnitureStatus.Placed -> Row(
            // Centres the words rather than the check mark, whose first columns are nearly empty.
            modifier = Modifier.padding(end = AppTheme.spacing.uiPixel),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TileTokens.CheckGap),
        ) {
            PixelSprite(
                sheet = remember(scheme.primary) { checkMark(scheme.primary) },
                artPixelSize = AppTheme.spacing.uiPixel,
                contentDescription = null,
            )
            StatusText(R.string.decorate_status_placed, scheme.onBackground)
        }

        FurnitureStatus.PutAway ->
            StatusText(R.string.decorate_status_put_away, scheme.onSurfaceVariant)
    }
}

@Composable
private fun StatusText(textRes: Int, color: Color) = Text(
    text = stringResource(textRes),
    color = color,
    style = AppTheme.typography.labelMedium.withoutSpareRows(),
    textAlign = TextAlign.Center,
)

private val FurnitureStatus.clickLabelRes: Int
    get() = when (this) {
        FurnitureStatus.Placed -> R.string.decorate_action_pick
        FurnitureStatus.PutAway -> R.string.decorate_action_put
        FurnitureStatus.ForLeaves -> R.string.decorate_action_bring_home
    }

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

/** Tags tests find the tiles by. */
internal object FurnitureTileTags {
    fun tileOf(item: Furniture): String = "item_decorate_furniture_${item.name}"
}

private object TileTokens {
    val TopPadding = 7.8.dp
    val BottomPadding = 8.8.dp
    val NameGap = 2.dp
    val StatusGap = 3.5.dp
    val NameSideGap = 4.dp
    val CheckGap = 4.dp
}

private const val HALF_LUMINANCE = 0.5f

@Preview(showBackground = true)
@Composable
private fun FurnitureTilePreview() {
    AppTheme {
        Row {
            FurnitureStatus.entries.forEach { status ->
                FurnitureTile(FurnitureUi(Furniture.Sofa, status), isPicked = false, onClick = {})
            }
        }
    }
}

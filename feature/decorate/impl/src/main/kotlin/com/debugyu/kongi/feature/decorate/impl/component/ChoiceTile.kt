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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.BackdropPicture
import com.debugyu.kongi.ui.house.CabinPicture
import com.debugyu.kongi.ui.house.PictureFrame
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.WindowPicture
import com.debugyu.kongi.ui.house.YardPicture

/**
 * Something the house has one of at a time, in the list of [section]: a framed picture of it in
 * [light], its name, and what it costs or whether the user has it. The one in use has a frame that
 * glows and a check mark. A wallpaper or a floor is shown as it would look in [cabin], and a fence or
 * a ground as it would in [yard].
 */
@Composable
internal fun ChoiceTile(
    item: HouseItemUi,
    section: DecorateSection,
    cabin: Cabin,
    yard: Yard,
    light: SceneLight,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    val isChosen = item.status == ItemStatus.InUse
    PressableSurface(
        onClick = onClick,
        clickLabel = stringResource(
            if (item.status == ItemStatus.ForLeaves) {
                R.string.decorate_action_bring_home
            } else {
                R.string.decorate_action_choose
            },
        ),
        modifier = modifier
            .testTag(ItemTileTags.tileOf(item.item))
            .semantics { if (isChosen) selected = true },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            PictureFrame(isChosen = isChosen, lineColor = scheme.outline) {
                Picture(item.item, section, cabin, yard, light)
            }
            Text(
                text = stringResource(item.item.nameRes),
                color = scheme.onBackground,
                style = AppTheme.typography.titleMedium
                    .copy(fontWeight = FontWeight.Normal)
                    .withoutSpareRows(),
                modifier = Modifier.padding(
                    top = ChoiceTokens.NameGap,
                    bottom = ChoiceTokens.StatusGap,
                ),
            )
            ItemStatusLine(
                item = item,
                inUseText = stringResource(chosenRes(item.item, section)),
                onDark = scheme.background.luminance() < HALF_LUMINANCE,
            )
        }
    }
}

@Composable
private fun Picture(
    item: HouseItem,
    section: DecorateSection,
    cabin: Cabin,
    yard: Yard,
    light: SceneLight,
) {
    when (item) {
        is YardBackdrop -> if (section == DecorateSection.View) {
            WindowPicture(item, light)
        } else {
            BackdropPicture(item, light)
        }

        is YardFence -> YardPicture(yard.bare().copy(fence = item), light)

        is YardGround -> YardPicture(yard.bare().copy(ground = item), light)

        is CabinWallpaper -> CabinPicture(cabin.bare().copy(wallpaper = item), light)

        is CabinFloor -> CabinPicture(cabin.bare().copy(floor = item), light)

        // These have a place in the house, and an ItemTile in the list.
        is Furniture, is YardItem -> Unit
    }
}

/** The same whatever stands in the room, so that moving something does not paint it again. */
private fun Cabin.bare(): Cabin = copy(furniture = emptyList(), colors = emptyMap())

/** The same whatever stands in the yard. */
private fun Yard.bare(): Yard = copy(items = emptyList())

@StringRes
private fun chosenRes(item: HouseItem, section: DecorateSection): Int = when (item) {
    is YardFence -> R.string.decorate_status_fence

    is YardGround -> R.string.decorate_status_ground

    is CabinWallpaper -> R.string.decorate_status_wallpaper

    is CabinFloor -> R.string.decorate_status_floor

    else -> if (section == DecorateSection.View) {
        R.string.decorate_status_view
    } else {
        R.string.decorate_status_backdrop
    }
}

private object ChoiceTokens {
    val NameGap = 3.1.dp
    val StatusGap = 0.8.dp
}

private const val HALF_LUMINANCE = 0.5f

@Preview(showBackground = true)
@Composable
private fun ChoiceTilePreview() {
    AppTheme {
        Row {
            ItemStatus.entries.forEach { status ->
                ChoiceTile(
                    item = HouseItemUi(YardBackdrop.SummerSea, status),
                    section = DecorateSection.Backdrop,
                    cabin = Cabin.Default,
                    yard = Yard.Default,
                    light = SceneLight.Day,
                    onClick = {},
                    modifier = Modifier.width(180.dp),
                )
            }
        }
    }
}

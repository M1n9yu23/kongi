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

package com.debugyu.kongi.feature.postcard.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.debugyu.kongi.core.designsystem.component.PixelIcon
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.feature.postcard.impl.R
import com.debugyu.kongi.feature.postcard.impl.model.PostcardGiftUi
import com.debugyu.kongi.feature.postcard.impl.model.nameRes

/** What came with the postcard from [place]: its backdrop, or the leaves already paid for it. */
@Composable
internal fun PostcardGiftNote(
    gift: PostcardGiftUi,
    place: PostcardPlace,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(place.nameRes)
    PixelPanel(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelIcon(
                icon = when (gift) {
                    PostcardGiftUi.Backdrop -> AppIcons.Decorate
                    is PostcardGiftUi.ReturnedLeaves -> AppIcons.BambooLeaf
                },
                contentDescription = null,
            )
            Text(
                text = when (gift) {
                    PostcardGiftUi.Backdrop ->
                        stringResource(R.string.postcard_gift_backdrop, name)

                    is PostcardGiftUi.ReturnedLeaves -> pluralStringResource(
                        R.plurals.postcard_gift_leaves,
                        gift.count,
                        name,
                        gift.count,
                    )
                },
                style = AppTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview
@Composable
private fun PostcardGiftNotePreview() {
    AppTheme { PostcardGiftNote(PostcardGiftUi.Backdrop, PostcardPlace.SnowyVillage) }
}

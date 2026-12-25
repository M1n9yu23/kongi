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

package com.debugyu.kongi.feature.postcardalbum.impl.component

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.feature.postcardalbum.impl.R
import com.debugyu.kongi.feature.postcardalbum.impl.model.AlbumPostcardUi
import com.debugyu.kongi.ui.postcard.PostcardFront
import com.debugyu.kongi.ui.postcard.PostcardFrontSize
import com.debugyu.kongi.ui.postcard.postcardDescription
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * [postcard] in the album, [size] large: its front, and under it the day its week started. One that
 * has not been read says so below its date. Tapping it calls [onClick].
 */
@Composable
internal fun AlbumPostcard(
    postcard: AlbumPostcardUi,
    size: PostcardFrontSize,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = AppTheme.colorScheme
    val unread = stringResource(R.string.postcard_album_unread)
    // Keeps the pressed look off the empty rest of a wide cell.
    Row(modifier = modifier) {
        PressableSurface(
            onClick = onClick,
            clickLabel = stringResource(R.string.postcard_album_open),
            modifier = Modifier
                .testTag(AlbumPostcardTags.ITEM_POSTCARD)
                .semantics { if (postcard.isUnread) stateDescription = unread },
        ) {
            Column(
                modifier = Modifier.widthIn(
                    min = size.width,
                ).padding(bottom = AlbumTokens.BottomPadding),
                verticalArrangement = Arrangement.spacedBy(AlbumTokens.LabelGap),
                horizontalAlignment = Alignment.Start,
            ) {
                PostcardFront(
                    place = postcard.place,
                    season = postcard.season,
                    stage = postcard.stage,
                    size = size,
                    contentDescription = postcardDescription(postcard.place, postcard.season),
                )
                Text(
                    text = weekText(postcard.firstDay),
                    color = scheme.onSurfaceVariant,
                    style = AppTheme.typography.labelMedium,
                )
                if (postcard.isUnread) {
                    Text(
                        text = stringResource(R.string.postcard_album_new),
                        color = scheme.primary,
                        style = AppTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

/** The front of a postcard as large as every postcard in the album. */
@Composable
internal fun rememberAlbumPostcardSize(): PostcardFrontSize {
    val density = LocalDensity.current
    val unit = AppTheme.spacing.uiPixel
    return remember(density, unit) {
        PostcardFrontSize.exactly(
            artPixelSize = AlbumTokens.ArtPixelSize,
            unit = unit,
            density = density,
            frameUnits = AlbumTokens.FRAME_UNITS,
        )
    }
}

@Composable
private fun weekText(firstDay: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val (day, monthAndDay) = remember(firstDay, locale) {
        firstDay.format(DAY, locale) to firstDay.format(MONTH_AND_DAY, locale)
    }
    return stringResource(R.string.postcard_album_week, day, monthAndDay)
}

private fun LocalDate.format(skeleton: String, locale: Locale): String =
    format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))

private const val DAY = "d"
private const val MONTH_AND_DAY = "MMMd"

/** Tags tests find the postcards by. */
internal object AlbumPostcardTags {
    const val ITEM_POSTCARD = "item_postcard_album"
}

private object AlbumTokens {
    /** Three device pixels on a phone of the usual density, which puts three postcards in a row. */
    val ArtPixelSize = 1.2.dp

    /** Less paper than on a large postcard. */
    const val FRAME_UNITS = 5
    val LabelGap = 2.dp
    val BottomPadding = 4.dp
}

@Preview(showBackground = true)
@Composable
private fun AlbumPostcardPreview() {
    AppTheme {
        AlbumPostcard(
            postcard = AlbumPostcardUi(
                firstDay = LocalDate.of(2026, 12, 14),
                place = PostcardPlace.SnowyVillage,
                season = Season.Winter,
                stage = KongiStage.Little,
                isUnread = true,
            ),
            size = rememberAlbumPostcardSize(),
            onClick = {},
        )
    }
}

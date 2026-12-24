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

package com.debugyu.kongi.feature.today.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelProgressBar
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.today.impl.R
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import com.debugyu.kongi.ui.pet.BambooLeaf

/**
 * What today comes to: the [date] with the buttons for every habit and the settings beside it, then
 * how far today has come and the bamboo [leaves] left to spend, then the same progress as a bar.
 * With no habit due, [progress] is null and only the leaves stay under the date.
 */
@Composable
internal fun TodaySummary(
    date: String,
    progress: TodayProgressUi?,
    leaves: Int,
    onHabitListClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val margin = AppTheme.spacing.screenMargin
    Column(modifier = modifier.fillMaxWidth().padding(bottom = SummaryTokens.EndGap)) {
        Row(
            modifier = Modifier.padding(
                start = margin,
                top = SummaryTokens.TopGap,
                end = SummaryTokens.ButtonEdge,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = date,
                color = AppTheme.colorScheme.onBackground,
                style = AppTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            // The touch targets reach past the row, so that the line under the date can sit close.
            Row(
                modifier = Modifier
                    .height(SummaryTokens.ButtonRowHeight)
                    .wrapContentHeight(unbounded = true),
            ) {
                PixelIconButton(
                    icon = AppIcons.Checklist,
                    contentDescription = stringResource(R.string.today_habit_list),
                    onClick = onHabitListClick,
                    modifier = Modifier.testTag(TodaySummaryTags.BTN_HABIT_LIST),
                )
                PixelIconButton(
                    icon = AppIcons.Settings,
                    contentDescription = stringResource(R.string.today_settings),
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag(TodaySummaryTags.BTN_SETTINGS),
                )
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = margin),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (progress != null) {
                    Text(
                        text = progress.text.asString(),
                        color = AppTheme.colorScheme.onSurfaceVariant,
                        style = AppTheme.typography.bodyMedium,
                    )
                }
            }
            LeafCount(leaves)
        }
        if (progress != null) {
            PixelProgressBar(
                progress = progress.fraction,
                modifier = Modifier.padding(horizontal = margin),
            )
        }
    }
}

/** A leaf and how many of them the user has left, read out as one phrase. */
@Composable
private fun LeafCount(leaves: Int) {
    val description = pluralStringResource(R.plurals.today_leaves_description, leaves, leaves)
    Row(
        modifier = Modifier
            .testTag(TodaySummaryTags.TEXT_LEAVES)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SummaryTokens.LeafGap),
    ) {
        BambooLeaf(
            artPixelSize = SummaryTokens.LeafArtPixelSize,
            onDark = AppTheme.colorScheme.background.luminance() < HALF_LUMINANCE,
        )
        Text(
            text = stringResource(R.string.today_leaves, leaves),
            color = AppTheme.colorScheme.onBackground,
            style = AppTheme.typography.titleMedium,
        )
    }
}

/** Tags tests and the startup benchmarks find the summary's controls by. */
internal object TodaySummaryTags {
    const val BTN_HABIT_LIST = "btn_today_habit_list"
    const val BTN_SETTINGS = "btn_today_settings"
    const val TEXT_LEAVES = "text_today_leaves"
}

private object SummaryTokens {
    /** The buttons carry most of the screen margin inside their own touch targets. */
    val ButtonEdge = 4.dp
    val TopGap = 6.5.dp
    val ButtonRowHeight = 35.dp
    val EndGap = 2.dp
    val LeafGap = 6.dp

    /** Seven device pixels on a phone of the usual density, the size of the scene's own pixels. */
    val LeafArtPixelSize = 2.7.dp
}

private const val HALF_LUMINANCE = 0.5f

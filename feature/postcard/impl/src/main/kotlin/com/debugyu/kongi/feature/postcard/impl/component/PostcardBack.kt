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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelFont
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.domain.postcard.model.TravelDistance
import com.debugyu.kongi.feature.postcard.impl.R
import com.debugyu.kongi.feature.postcard.impl.model.KeptHabitUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import com.debugyu.kongi.feature.postcard.impl.model.nameRes
import com.debugyu.kongi.feature.postcard.impl.model.sceneRes
import com.debugyu.kongi.ui.habit.HabitIconImage

/**
 * The back of [postcard], drawn with the light theme's colours: where it is from and who sent it
 * beside the stamp, Kongi's letter on ruled lines, and the habits kept that week, if there are any.
 */
@Composable
internal fun PostcardBack(postcard: PostcardUi, kongiName: String, modifier: Modifier = Modifier) {
    val scheme = AppTheme.colorScheme
    val paper = AppTheme.artColors.fur
    val unit = AppTheme.spacing.uiPixel
    Column(
        modifier = modifier
            .drawBehind {
                val unitPx = PixelScale.unitPx(unit, this).toFloat()
                drawRect(scheme.outline)
                drawRect(
                    color = paper,
                    topLeft = Offset(unitPx, unitPx),
                    size = Size(size.width - 2 * unitPx, size.height - 2 * unitPx),
                )
            }
            .padding(horizontal = BackTokens.SideMargin, vertical = BackTokens.EndMargin),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        R.string.postcard_from,
                        stringResource(postcard.place.nameRes),
                    ),
                    color = scheme.onBackground,
                    style = AppTheme.typography.titleLarge,
                )
                Text(
                    text = kongiName,
                    color = scheme.onSurfaceVariant,
                    style = AppTheme.typography.bodyLarge,
                )
            }
            PostcardStamp(place = postcard.place, sentOn = postcard.lastDay)
        }
        Spacer(modifier = Modifier.height(BackTokens.LetterGap))
        RuledText(stringResource(postcard.place.sceneRes(postcard.season)))
        RuledText(reasonText(postcard))
        if (postcard.habits.isNotEmpty()) {
            Text(
                text = stringResource(R.string.postcard_habits),
                color = scheme.onSurfaceVariant,
                style = AppTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = BackTokens.HabitsGap).semantics { heading() },
            )
            postcard.habits.forEach { HabitLine(it) }
        }
    }
}

/** Why Kongi could go where it went: thanks to the habit kept most often. */
@Composable
private fun reasonText(postcard: PostcardUi): String {
    val place = stringResource(postcard.place.nameRes)
    val habit = postcard.habits.firstOrNull()
        ?: return stringResource(R.string.postcard_reason_started, place)
    val reason = when (postcard.place.distance) {
        TravelDistance.Far -> R.plurals.postcard_reason_far

        TravelDistance.Near,
        TravelDistance.Halfway,
        -> R.plurals.postcard_reason
    }
    return pluralStringResource(reason, habit.days, habit.name, habit.days, place)
}

/** [text] in the pixel font with a line under each of its lines, as on writing paper. */
@Composable
private fun RuledText(text: String) {
    val rule = AppTheme.artColors.furShade
    val unit = AppTheme.spacing.uiPixel
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = text,
        color = AppTheme.colorScheme.onBackground,
        style = AppTheme.typography.bodyLarge.copy(lineHeight = BackTokens.RuledLineHeight),
        onTextLayout = { layout = it },
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val lines = layout ?: return@drawBehind
                val unitPx = PixelScale.unitPx(unit, this).toFloat()
                for (line in 0 until lines.lineCount) {
                    drawRect(
                        color = rule,
                        topLeft = Offset(0f, lines.getLineBottom(line) - unitPx),
                        size = Size(size.width, unitPx),
                    )
                }
            },
    )
}

@Composable
private fun HabitLine(habit: KeptHabitUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AppTheme.spacing.itemGap)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HabitIconImage(icon = habit.icon, artPixelSize = AppTheme.spacing.uiPixel)
        Text(
            text = habit.name,
            color = AppTheme.colorScheme.onBackground,
            style = AppTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = pluralStringResource(R.plurals.postcard_habit_days, habit.days, habit.days),
            color = AppTheme.colorScheme.onBackground,
            style = AppTheme.typography.labelLarge,
        )
    }
}

private object BackTokens {
    val SideMargin = 18.dp
    val EndMargin = 16.dp
    val LetterGap = 16.dp
    val HabitsGap = 16.dp

    /**
     * 22 rows of the font's grid. An even number of rows more than the 14 of a letter, so that
     * letters stay on whole device pixels between the lines.
     */
    val RuledLineHeight = (22f / PixelFont.GRID_PX).em
}

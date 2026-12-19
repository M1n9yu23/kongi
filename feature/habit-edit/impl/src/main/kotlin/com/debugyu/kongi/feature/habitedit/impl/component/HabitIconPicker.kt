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

package com.debugyu.kongi.feature.habitedit.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelOptionTile
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.ui.habit.HabitIconImage
import com.debugyu.kongi.ui.habit.habitIconLabel

/**
 * Every habit icon as a tile, four to a row and as wide as the form, with [selected] latched.
 * Screen readers hear each tile as a radio button named after its icon, with its row and column
 * in the grid.
 */
@Composable
internal fun HabitIconPicker(
    selected: HabitIcon,
    onSelect: (HabitIcon) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val gap = AppTheme.spacing.chipGap
    val rows = HabitIcon.entries.chunked(HabitIconPickerTokens.COLUMNS)
    Column(
        // A selectable group would make Compose guess each tile's position from the layout and
        // override the row and column given below.
        modifier = modifier.semantics {
            collectionInfo = CollectionInfo(
                rowCount = rows.size,
                columnCount = HabitIconPickerTokens.COLUMNS,
            )
        },
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        rows.forEachIndexed { rowIndex, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEachIndexed { columnIndex, icon ->
                    PixelOptionTile(
                        selected = icon == selected,
                        onClick = { onSelect(icon) },
                        contentDescription = habitIconLabel(icon),
                        enabled = enabled,
                        modifier = Modifier
                            .weight(1f)
                            .semantics {
                                collectionItemInfo = CollectionItemInfo(
                                    rowIndex = rowIndex,
                                    rowSpan = 1,
                                    columnIndex = columnIndex,
                                    columnSpan = 1,
                                )
                            },
                    ) {
                        HabitIconImage(icon = icon, artPixelSize = HabitIconPickerTokens.ArtPixel)
                    }
                }
                // Keeps the tiles of a short last row as wide as the others.
                repeat(HabitIconPickerTokens.COLUMNS - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private object HabitIconPickerTokens {
    const val COLUMNS = 4

    /** Two UI pixels per art pixel: big enough to tell the icons apart at a glance. */
    val ArtPixel = 4.dp
}

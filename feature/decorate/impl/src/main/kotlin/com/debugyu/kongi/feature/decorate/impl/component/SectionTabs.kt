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

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.focusIndication
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.labelRes

/**
 * What there is to change about the place of [selected], as one line of text tabs on a line across the
 * screen, with that one underlined. The tabs scroll sideways where there is no room for all of them.
 *
 * They can be touched a little above where they start, so whatever is up there on the same side has
 * to be drawn over them if it takes touches too.
 */
@Composable
internal fun SectionTabs(
    selected: DecorateSection,
    onClick: (DecorateSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .touchableFromAbove()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = AppTheme.spacing.screenMargin - TabTokens.SidePadding)
                .selectableGroup(),
        ) {
            DecorateSection.of(selected.place).forEach { section ->
                SectionTab(
                    section = section,
                    isSelected = section == selected,
                    onClick = { onClick(section) },
                )
            }
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppTheme.spacing.uiPixel)
                .background(AppTheme.colorScheme.outlineVariant),
        )
    }
}

/** Is as high as its content to what is around it, but reaches up as far as a finger needs. */
private fun Modifier.touchableFromAbove(): Modifier = layout { measurable, constraints ->
    val height = measurable.maxIntrinsicHeight(constraints.maxWidth)
    val touched = maxOf(height, TabTokens.TouchTarget.roundToPx())
    val content = measurable.measure(constraints.copy(minHeight = touched, maxHeight = touched))
    layout(content.width, height) { content.place(0, height - touched) }
}

@Composable
private fun SectionTab(section: DecorateSection, isSelected: Boolean, onClick: () -> Unit) {
    val scheme = AppTheme.colorScheme
    val intoView = remember { BringIntoViewRequester() }
    // Undoing a change can select one that is out of sight.
    LaunchedEffect(isSelected) { if (isSelected) intoView.bringIntoView() }
    Column(
        modifier = Modifier
            .bringIntoViewRequester(intoView)
            .testTag(SectionTabsTags.tabOf(section))
            .selectable(
                selected = isSelected,
                interactionSource = remember { MutableInteractionSource() },
                indication = focusIndication(),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = TabTokens.SidePadding)
            .fillMaxHeight()
            .width(IntrinsicSize.Max),
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            text = stringResource(section.labelRes),
            color = if (isSelected) scheme.onBackground else scheme.onSurfaceVariant,
            style = AppTheme.typography.titleMedium
                .let { if (isSelected) it else it.copy(fontWeight = FontWeight.Normal) }
                .withoutSpareRows(),
            maxLines = 1,
        )
        Spacer(
            modifier = Modifier
                .padding(top = TabTokens.UnderlineGap)
                .fillMaxWidth()
                .height(AppTheme.spacing.uiPixel * 2)
                .background(if (isSelected) scheme.primary else Color.Transparent),
        )
    }
}

/** Tags tests find the tabs by. */
internal object SectionTabsTags {
    fun tabOf(section: DecorateSection): String = "btn_decorate_section_${section.name}"
}

private object TabTokens {
    val TouchTarget = 48.dp

    /** Half the space between two tabs. */
    val SidePadding = 11.8.dp
    val UnderlineGap = 4.6.dp
}

@Preview(showBackground = true, widthDp = 411)
@Composable
private fun SectionTabsPreview() {
    AppTheme {
        Column(modifier = Modifier.padding(vertical = AppTheme.spacing.screenMargin)) {
            HousePlace.entries.forEach { place ->
                SectionTabs(selected = DecorateSection.of(place).first(), onClick = {})
            }
        }
    }
}

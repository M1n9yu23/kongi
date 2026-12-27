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

package com.debugyu.kongi.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.ConfirmDialog
import com.debugyu.kongi.core.designsystem.component.DestructiveActionButton
import com.debugyu.kongi.core.designsystem.component.DestructiveConfirmDialog
import com.debugyu.kongi.core.designsystem.component.PixelCalendarMark
import com.debugyu.kongi.core.designsystem.component.PixelCheckbox
import com.debugyu.kongi.core.designsystem.component.PixelChip
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIcon
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelMonthCalendar
import com.debugyu.kongi.core.designsystem.component.PixelNumberField
import com.debugyu.kongi.core.designsystem.component.PixelOptionTile
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.PixelPictureButton
import com.debugyu.kongi.core.designsystem.component.PixelProgressBar
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PixelSwitch
import com.debugyu.kongi.core.designsystem.component.PixelSwitchRow
import com.debugyu.kongi.core.designsystem.component.PixelTab
import com.debugyu.kongi.core.designsystem.component.PixelTabSize
import com.debugyu.kongi.core.designsystem.component.PixelTextField
import com.debugyu.kongi.core.designsystem.component.PixelTool
import com.debugyu.kongi.core.designsystem.component.PixelToolbox
import com.debugyu.kongi.core.designsystem.component.PixelToolboxDefaults
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.PrimaryHeaderButton
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.component.TextFieldDialog
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.ui.habit.HabitIconImage
import com.debugyu.kongi.ui.habit.habitIconLabel
import com.debugyu.kongi.ui.habit.localeWeek
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

/**
 * Every component of the design system in its states, wired to local state so presses, toggles
 * and the dialog can be tried by hand. Counters show that each tap arrived exactly once.
 */
@Composable
internal fun ComponentsSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sectionGap),
    ) {
        Buttons()
        Surfaces()
        ChecksAndProgress()
        Switches()
        Chips()
        OptionTiles()
        Tabs()
        PictureControls()
        MonthCalendar()
        TextFields()
        NumberFields()
        Snackbar()
        Dialog()
        Confirmation()
        AskingForText()
        Icons()
        TopBars()
        EmptyState()
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        Text(text = title, style = AppTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun Caption(text: String) {
    Text(
        text = text,
        style = AppTheme.typography.labelSmall,
        color = AppTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Buttons() {
    var taps by rememberSaveable { mutableIntStateOf(0) }
    val onClick: () -> Unit = { taps++ }
    Group(stringResource(R.string.catalog_buttons_title)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
        ) {
            PrimaryActionButton(
                text = stringResource(R.string.catalog_button_primary),
                onClick = onClick,
            )
            SecondaryActionButton(
                text = stringResource(R.string.catalog_button_secondary),
                onClick = onClick,
            )
            DestructiveActionButton(
                text = stringResource(R.string.catalog_button_destructive),
                onClick = onClick,
            )
            PrimaryHeaderButton(
                text = stringResource(R.string.catalog_button_header),
                onClick = onClick,
            )
        }
        Caption(stringResource(R.string.catalog_disabled))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
        ) {
            PrimaryActionButton(
                text = stringResource(R.string.catalog_button_primary),
                onClick = onClick,
                enabled = false,
            )
            SecondaryActionButton(
                text = stringResource(R.string.catalog_button_secondary),
                onClick = onClick,
                enabled = false,
            )
            DestructiveActionButton(
                text = stringResource(R.string.catalog_button_destructive),
                onClick = onClick,
                enabled = false,
            )
        }
        PrimaryActionButton(
            text = stringResource(R.string.catalog_button_long),
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
        )
        Caption(pluralStringResource(R.plurals.catalog_tap_count, taps, taps))
    }
}

@Composable
private fun Surfaces() {
    var taps by rememberSaveable { mutableIntStateOf(0) }
    var holds by rememberSaveable { mutableIntStateOf(0) }
    Group(stringResource(R.string.catalog_surface_title)) {
        PressableSurface(
            onClick = { taps++ },
            onLongClick = { holds++ },
            clickLabel = stringResource(R.string.catalog_surface_click_label),
            modifier = Modifier.fillMaxWidth(),
        ) {
            PixelPanel {
                Column {
                    Text(
                        text = stringResource(R.string.catalog_surface_habit),
                        style = AppTheme.typography.bodyLarge,
                    )
                    Caption(stringResource(R.string.catalog_surface_hint))
                }
            }
        }
        Caption(stringResource(R.string.catalog_surface_counts, taps, holds))
        PixelPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.catalog_panel_sample),
                style = AppTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun ChecksAndProgress() {
    val habits = listOf(
        R.string.catalog_check_water,
        R.string.catalog_check_stretch,
        R.string.catalog_check_read,
    )
    val done = remember { mutableStateListOf(false, false, false) }
    Group(stringResource(R.string.catalog_checks_title)) {
        habits.forEachIndexed { index, label ->
            CheckRow(
                text = stringResource(label),
                checked = done[index],
                onCheckedChange = { done[index] = it },
            )
        }
        PixelProgressBar(progress = done.count { it }.toFloat() / habits.size)
        Caption(stringResource(R.string.catalog_progress_fixed))
        listOf(0f, 0.01f, 0.5f, 0.99f, 1f).forEach { PixelProgressBar(progress = it) }
        Caption(stringResource(R.string.catalog_disabled))
        Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
            PixelCheckbox(checked = false, onCheckedChange = {}, enabled = false)
            PixelCheckbox(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}

/** The whole row toggles, so the box itself takes no taps: the pattern for a habit row. */
@Composable
private fun CheckRow(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = rememberToggleWithHaptic(onCheckedChange),
            )
            .padding(vertical = AppTheme.spacing.itemGap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        PixelCheckbox(checked = checked, onCheckedChange = null)
        Text(text = text, style = AppTheme.typography.bodyLarge)
    }
}

@Composable
private fun Switches() {
    var reminder by rememberSaveable { mutableStateOf(false) }
    Group(stringResource(R.string.catalog_switch_title)) {
        PixelSwitchRow(
            text = stringResource(R.string.catalog_switch_reminder),
            checked = reminder,
            onCheckedChange = { reminder = it },
        )
        Caption(stringResource(R.string.catalog_disabled))
        Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
            PixelSwitch(checked = false, onCheckedChange = {}, enabled = false)
            PixelSwitch(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}

/** The weekday picker of the habit editor: a week of chips that must fit one phone row. */
@Composable
private fun Chips() {
    val locale = LocalConfiguration.current.locales[0]
    val name: (DayOfWeek) -> String = { it.getDisplayName(TextStyle.SHORT, locale) }
    val picked = remember { mutableStateListOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY) }
    val gap = AppTheme.spacing.chipGap
    Group(stringResource(R.string.catalog_chips_title)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            DayOfWeek.entries.forEach { day ->
                PixelChip(
                    text = name(day),
                    selected = day in picked,
                    onSelectedChange = { on -> if (on) picked.add(day) else picked.remove(day) },
                )
            }
        }
        Caption(stringResource(R.string.catalog_disabled))
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            listOf(false, true).forEach { selected ->
                val day = if (selected) DayOfWeek.SUNDAY else DayOfWeek.SATURDAY
                PixelChip(
                    text = name(day),
                    selected = selected,
                    onSelectedChange = {},
                    enabled = false,
                )
            }
        }
    }
}

/** The icon picker of the habit editor: every habit icon as a tile, one of them picked. */
@Composable
private fun OptionTiles() {
    var picked by rememberSaveable { mutableStateOf(HabitIcon.BAMBOO) }
    val gap = AppTheme.spacing.chipGap
    Group(stringResource(R.string.catalog_option_tiles_title)) {
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            HabitIcon.entries.forEach { icon ->
                PixelOptionTile(
                    selected = icon == picked,
                    onClick = { picked = icon },
                    contentDescription = habitIconLabel(icon),
                ) {
                    HabitIconImage(icon = icon, artPixelSize = AppTheme.spacing.uiPixel)
                }
            }
        }
        Caption(stringResource(R.string.catalog_disabled))
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            listOf(false, true).forEach { selected ->
                PixelOptionTile(
                    selected = selected,
                    onClick = {},
                    contentDescription = habitIconLabel(HabitIcon.BOOK),
                    enabled = false,
                ) {
                    HabitIconImage(icon = HabitIcon.BOOK, artPixelSize = AppTheme.spacing.uiPixel)
                }
            }
        }
    }
}

/** The tabs that go over a picture, one of them selected, in every size. */
@Composable
private fun Tabs() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val labels = listOf(R.string.catalog_tab_room, R.string.catalog_tab_yard)
    Group(stringResource(R.string.catalog_tabs_title)) {
        PixelTabSize.entries.forEach { size ->
            Row(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
            ) {
                labels.forEachIndexed { index, label ->
                    PixelTab(
                        text = stringResource(label),
                        selected = index == selected,
                        onClick = { selected = index },
                        size = size,
                    )
                }
            }
        }
    }
}

/** What else goes over a picture: a button with its name, and the tools for one thing in it. */
@Composable
private fun PictureControls() {
    var taps by rememberSaveable { mutableIntStateOf(0) }
    val tools = listOf(
        R.string.catalog_tool_flip,
        R.string.catalog_tool_color,
        R.string.catalog_tool_put_away,
    ).map { PixelTool(text = stringResource(it), testTag = "", onClick = { taps++ }) }
    val tailX = with(LocalDensity.current) { ToolboxTailX.roundToPx() }
    Group(stringResource(R.string.catalog_picture_controls_title)) {
        PixelPictureButton(
            icon = AppIcons.Decorate,
            text = stringResource(R.string.catalog_picture_button),
            onClick = { taps++ },
        )
        PixelPictureButton(
            icon = AppIcons.Postcard,
            text = stringResource(R.string.catalog_picture_button_highlighted),
            onClick = { taps++ },
            highlighted = true,
        )
        listOf(true, false).forEach { isTailDown ->
            PixelToolbox(
                tools = tools,
                isTailDown = { isTailDown },
                tailX = { tailX },
                modifier = Modifier.padding(vertical = PixelToolboxDefaults.TailReach),
            )
        }
        Caption(pluralStringResource(R.plurals.catalog_tap_count, taps, taps))
    }
}

private val ToolboxTailX = 40.dp

/**
 * A habit's month calendar with every mark, from a start in October 2026 to December 2026, whose
 * 13th stands for today. The buttons move between those months and grey out at either end, and
 * tapping a day from the start to today picks it.
 */
@Composable
private fun MonthCalendar() {
    var shown by rememberSaveable { mutableIntStateOf(CalendarSample.Last.monthValue) }
    var picked by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    val month = YearMonth.of(CalendarSample.Last.year, shown)
    val locale = LocalConfiguration.current.locales[0]
    Group(stringResource(R.string.catalog_calendar_title)) {
        PixelPanel {
            PixelMonthCalendar(
                month = month,
                marks = CalendarSample.marks(month),
                firstDayOfWeek = localeWeek(locale).first(),
                today = CalendarSample.Today,
                onPreviousMonth = if (month > CalendarSample.First) ({ shown-- }) else null,
                onNextMonth = if (month < CalendarSample.Last) ({ shown++ }) else null,
                selectedDay = picked,
                clickableDays = CalendarSample.Start..CalendarSample.Today,
                onDayClick = { picked = it },
            )
        }
    }
}

private object CalendarSample {
    val First: YearMonth = YearMonth.of(2026, 10)
    val Last: YearMonth = YearMonth.of(2026, 12)
    val Start: LocalDate = First.atDay(6)
    val Today: LocalDate = Last.atDay(13)

    /** Starts on October 6th, rests on Saturdays and fills a made-up record up to [Today]. */
    fun marks(month: YearMonth): List<PixelCalendarMark> = List(month.lengthOfMonth()) { index ->
        val date = month.atDay(index + 1)
        when {
            date < Start -> PixelCalendarMark.NONE
            date.dayOfWeek == DayOfWeek.SATURDAY -> PixelCalendarMark.OFF
            date >= Today -> PixelCalendarMark.PLANNED
            date.dayOfMonth % 9 == 0 -> PixelCalendarMark.MISSED
            date.dayOfMonth % 7 == 3 -> PixelCalendarMark.PARTLY_DONE
            else -> PixelCalendarMark.DONE
        }
    }
}

/**
 * Kongi's name with its length limit, a habit name with a placeholder, and a field whose error
 * shows while it is empty and goes away once something is typed.
 */
@Composable
private fun TextFields() {
    val sampleName = stringResource(R.string.catalog_text_field_name_sample)
    val name = remember { TextFieldState(sampleName) }
    val habit = remember { TextFieldState() }
    val checked = remember { TextFieldState() }
    Group(stringResource(R.string.catalog_text_fields_title)) {
        PixelTextField(
            state = name,
            label = stringResource(R.string.catalog_text_field_name),
            maxLength = ComponentsTokens.NAME_MAX_LENGTH,
        )
        PixelTextField(
            state = habit,
            label = stringResource(R.string.catalog_text_field_habit),
            placeholder = stringResource(R.string.catalog_text_field_habit_placeholder),
        )
        PixelTextField(
            state = checked,
            label = stringResource(R.string.catalog_text_field_name),
            errorText = stringResource(R.string.catalog_text_field_error)
                .takeIf { checked.text.isBlank() },
            maxLength = ComponentsTokens.NAME_MAX_LENGTH,
        )
        Caption(stringResource(R.string.catalog_disabled))
        PixelTextField(
            state = remember { TextFieldState(sampleName) },
            label = stringResource(R.string.catalog_text_field_name),
            enabled = false,
        )
    }
}

/** The field the habit editor takes a reminder's hour and minutes in. */
@Composable
private fun NumberFields() {
    var minute by rememberSaveable { mutableIntStateOf(0) }
    val label = stringResource(R.string.catalog_number_field_minute)
    Group(stringResource(R.string.catalog_number_fields_title)) {
        PixelNumberField(
            value = minute,
            onValueChange = { minute = it },
            range = ComponentsTokens.MINUTES,
            label = label,
            minDigits = 2,
        )
        Caption(stringResource(R.string.catalog_disabled))
        PixelNumberField(
            value = ComponentsTokens.MINUTES.last,
            onValueChange = {},
            range = ComponentsTokens.MINUTES,
            label = label,
            enabled = false,
        )
    }
}

/** A button that shows a message in the snackbar right below it, as a screen shows a failure. */
@Composable
private fun Snackbar() {
    val hostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val message = stringResource(R.string.catalog_snackbar_sample)
    Group(stringResource(R.string.catalog_snackbar_title)) {
        SecondaryActionButton(
            text = stringResource(R.string.catalog_snackbar_show),
            onClick = { scope.launch { hostState.showSnackbar(message) } },
        )
        PixelSnackbarHost(hostState = hostState)
    }
}

/** Returns [onValueChange] with the toggle haptic a row plays for its new value. */
@Composable
private fun rememberToggleWithHaptic(onValueChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val haptics = LocalHapticFeedback.current
    return { value ->
        haptics.performHapticFeedback(
            if (value) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
        )
        onValueChange(value)
    }
}

@Composable
private fun Dialog() {
    var showing by rememberSaveable { mutableStateOf(false) }
    var lastAnswer by rememberSaveable { mutableStateOf<Int?>(null) }
    Group(stringResource(R.string.catalog_dialog_title)) {
        SecondaryActionButton(
            text = stringResource(R.string.catalog_dialog_open),
            onClick = { showing = true },
        )
        lastAnswer?.let { Caption(stringResource(it)) }
    }
    if (showing) {
        DestructiveConfirmDialog(
            title = stringResource(R.string.catalog_dialog_heading),
            message = stringResource(R.string.catalog_dialog_message),
            confirmText = stringResource(R.string.catalog_button_destructive),
            dismissText = stringResource(R.string.catalog_dialog_cancel),
            onConfirm = {
                showing = false
                lastAnswer = R.string.catalog_dialog_answer_delete
            },
            onDismiss = {
                showing = false
                lastAnswer = R.string.catalog_dialog_answer_keep
            },
        )
    }
}

/** The dialog for something that can't be undone but loses nothing the user made. */
@Composable
private fun Confirmation() {
    var showing by rememberSaveable { mutableStateOf(false) }
    Group(stringResource(R.string.catalog_confirm_title)) {
        SecondaryActionButton(
            text = stringResource(R.string.catalog_confirm_open),
            onClick = { showing = true },
        )
    }
    if (showing) {
        ConfirmDialog(
            title = stringResource(R.string.catalog_confirm_heading),
            message = stringResource(R.string.catalog_confirm_message),
            confirmText = stringResource(R.string.catalog_confirm_open),
            dismissText = stringResource(R.string.catalog_dialog_cancel),
            onConfirm = { showing = false },
            onDismiss = { showing = false },
        )
    }
}

/** The dialog that asks for one short text; an empty one shows the error. */
@Composable
private fun AskingForText() {
    var showing by rememberSaveable { mutableStateOf(false) }
    val name = rememberTextFieldState()
    Group(stringResource(R.string.catalog_text_dialog_title)) {
        SecondaryActionButton(
            text = stringResource(R.string.catalog_text_dialog_open),
            onClick = { showing = true },
        )
    }
    if (showing) {
        TextFieldDialog(
            title = stringResource(R.string.catalog_text_dialog_heading),
            state = name,
            label = stringResource(R.string.catalog_text_dialog_label),
            confirmText = stringResource(R.string.catalog_text_dialog_open),
            dismissText = stringResource(R.string.catalog_dialog_cancel),
            onConfirm = { if (name.text.isNotBlank()) showing = false },
            onDismiss = { showing = false },
            errorText = stringResource(R.string.catalog_text_dialog_error)
                .takeIf { name.text.isBlank() },
            maxLength = ComponentsTokens.NAME_MAX_LENGTH,
        )
    }
}

/** Every icon, then icon buttons to press and focus. */
@Composable
private fun Icons() {
    var taps by rememberSaveable { mutableIntStateOf(0) }
    Group(stringResource(R.string.catalog_icons_title)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
        ) {
            AppIcons.all.forEach { PixelIcon(icon = it, contentDescription = null) }
        }
        Row {
            PixelIconButton(
                icon = AppIcons.Back,
                contentDescription = stringResource(R.string.catalog_icon_back),
                onClick = { taps++ },
            )
            PixelIconButton(
                icon = AppIcons.Edit,
                contentDescription = stringResource(R.string.catalog_icon_edit),
                onClick = { taps++ },
            )
            PixelIconButton(
                icon = AppIcons.Delete,
                contentDescription = stringResource(R.string.catalog_icon_delete),
                onClick = { taps++ },
            )
        }
        Caption(pluralStringResource(R.plurals.catalog_tap_count, taps, taps))
        Caption(stringResource(R.string.catalog_disabled))
        PixelIconButton(
            icon = AppIcons.Delete,
            contentDescription = stringResource(R.string.catalog_icon_delete),
            onClick = { taps++ },
            enabled = false,
        )
    }
}

@Composable
private fun TopBars() {
    Group(stringResource(R.string.catalog_topbar_title)) {
        PixelTopBar(title = stringResource(R.string.catalog_topbar_sample))
        PixelTopBar(
            title = stringResource(R.string.catalog_topbar_long),
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.catalog_icon_back),
                    onClick = {},
                )
            },
            actions = {
                PixelIconButton(
                    icon = AppIcons.Edit,
                    contentDescription = stringResource(R.string.catalog_icon_edit),
                    onClick = {},
                )
                PixelIconButton(
                    icon = AppIcons.Delete,
                    contentDescription = stringResource(R.string.catalog_icon_delete),
                    onClick = {},
                )
            },
        )
    }
}

@Composable
private fun EmptyState() {
    var taps by rememberSaveable { mutableIntStateOf(0) }
    Group(stringResource(R.string.catalog_empty_title)) {
        PixelEmptyState(
            title = stringResource(R.string.catalog_empty_heading),
            message = stringResource(R.string.catalog_empty_message),
            modifier = Modifier.fillMaxWidth().heightIn(min = ComponentsTokens.EmptyStateMinHeight),
            action = {
                PrimaryActionButton(
                    text = stringResource(R.string.catalog_empty_action),
                    onClick = { taps++ },
                )
            },
        )
        Caption(pluralStringResource(R.plurals.catalog_tap_count, taps, taps))
    }
}

private object ComponentsTokens {
    /** The limit on Kongi's name in the app. */
    const val NAME_MAX_LENGTH = 10
    val MINUTES = 0..59

    val EmptyStateMinHeight = 240.dp
}

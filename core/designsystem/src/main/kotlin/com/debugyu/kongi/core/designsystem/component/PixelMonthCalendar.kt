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

package com.debugyu.kongi.core.designsystem.component

import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.R
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.interaction.InteractionRole
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticClick
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.SteppedFrame
import com.debugyu.kongi.core.pixelart.drawRects
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * One month as a grid of days, a week to a row starting on [firstDayOfWeek], each day its number
 * over a pixel mark from [marks]: one mark per day of [month], the first of the month first.
 *
 * Above the grid, the month's name sits between buttons that call [onPreviousMonth] and
 * [onNextMonth]; a button whose callback is null is greyed out, such as at the first month there
 * is anything to show. [today], when it falls in [month], is framed in the primary colour.
 *
 * Every column is the same whole number of UI pixels wide, so marks stay on the pixel grid at any
 * width, and the grid is centred in what is left. A screen reader reads each day as one item, such
 * as "Today, Sunday, December 13, Done", skips the weekday labels, and announces the month's name
 * when it changes. [offLabel] replaces what it says for [PixelCalendarMark.OFF] when "Day off" does
 * not fit, such as for a habit without days of its own.
 *
 * Days take no taps unless [onDayClick] is set; then the days in [clickableDays] do, every row is
 * at least 48 dp high, and [dayClickLabel] names what the tap does for screen readers, such as
 * "Change record". [selectedDay] lies on a tile in the divider colour and is read out as selected.
 */
@Composable
fun PixelMonthCalendar(
    month: YearMonth,
    marks: List<PixelCalendarMark>,
    firstDayOfWeek: DayOfWeek,
    modifier: Modifier = Modifier,
    today: LocalDate? = null,
    onPreviousMonth: (() -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null,
    selectedDay: LocalDate? = null,
    clickableDays: ClosedRange<LocalDate>? = null,
    dayClickLabel: String? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
    offLabel: String? = null,
) {
    require(marks.size == month.lengthOfMonth()) { "Expected one mark per day of $month" }
    val locale = LocalConfiguration.current.locales[0]
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        MonthHeader(month, locale, onPreviousMonth, onNextMonth)
        DayGrid(
            month = month,
            firstDayOfWeek = firstDayOfWeek,
            locale = locale,
            minRowHeight = if (onDayClick != null) CalendarTokens.MinTouchHeight else 0.dp,
        ) { index, format ->
            val date = month.atDay(index + 1)
            DayCell(
                date = date,
                mark = marks[index],
                markText = markLabel(marks[index], offLabel),
                isToday = date == today,
                isSelected = date == selectedDay,
                format = format,
                clickLabel = dayClickLabel,
                onClick = onDayClick
                    ?.takeIf { clickableDays != null && date in clickableDays }
                    ?.let { click -> { click(date) } },
            )
        }
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    locale: Locale,
    onPreviousMonth: (() -> Unit)?,
    onNextMonth: (() -> Unit)?,
) {
    val title = remember(month, locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, MONTH_SKELETON)
        DateTimeFormatter.ofPattern(pattern, locale).format(month)
    }
    // The buttons swap sides in a right-to-left layout, so their arrows swap too.
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(verticalAlignment = Alignment.CenterVertically) {
        PixelIconButton(
            icon = if (rtl) AppIcons.ChevronRight else AppIcons.ChevronLeft,
            contentDescription = stringResource(R.string.calendar_previous_month),
            onClick = { onPreviousMonth?.invoke() },
            enabled = onPreviousMonth != null,
        )
        Text(
            text = title,
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
        )
        PixelIconButton(
            icon = if (rtl) AppIcons.ChevronLeft else AppIcons.ChevronRight,
            contentDescription = stringResource(R.string.calendar_next_month),
            onClick = { onNextMonth?.invoke() },
            enabled = onNextMonth != null,
        )
    }
}

/**
 * The weekday labels and the days, laid out by hand: a weighted row would give columns a fraction
 * of a device pixel apart, and the marks in them would land between pixels.
 *
 * The labels are composed twice, short ("Wed") and narrow ("W"), and the narrow ones are placed
 * when a short one would not leave a gap to its neighbours, as with English at a large font size;
 * otherwise "SunMonTue" runs together. Choosing while measuring needs no second composition.
 *
 * [day] draws the day at an index from zero with the format its date is read out in. Rows are as
 * high as the tallest day and at least [minRowHeight], rounded up to whole UI pixels.
 */
@Composable
private fun DayGrid(
    month: YearMonth,
    firstDayOfWeek: DayOfWeek,
    locale: Locale,
    minRowHeight: Dp,
    day: @Composable (index: Int, format: DateTimeFormatter) -> Unit,
) {
    val unit = AppTheme.spacing.uiPixel
    // Looked up once for the whole month: the system's pattern lookup is slow for each day.
    val dayFormat = remember(locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, DAY_SKELETON)
        DateTimeFormatter.ofPattern(pattern, locale)
    }
    val leading = (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value + DAYS_IN_WEEK) %
        DAYS_IN_WEEK
    Layout(
        content = {
            listOf(TextStyle.SHORT, TextStyle.NARROW).forEach { style ->
                repeat(DAYS_IN_WEEK) { index ->
                    WeekdayLabel(firstDayOfWeek.plus(index.toLong()), style, locale)
                }
            }
            repeat(month.lengthOfMonth()) { index -> day(index, dayFormat) }
        },
    ) { measurables, constraints ->
        val unitPx = PixelScale.unitPx(unit, this)
        val columnPx = constraints.maxWidth / DAYS_IN_WEEK / unitPx * unitPx
        val gapPx = unitPx * CalendarTokens.ROW_GAP_UNITS
        val startPx = (constraints.maxWidth - columnPx * DAYS_IN_WEEK) / 2
        val column = Constraints(minWidth = columnPx, maxWidth = columnPx)
        val shortLabels = measurables.take(DAYS_IN_WEEK)
        val narrowLabels = measurables.subList(DAYS_IN_WEEK, DAYS_IN_WEEK * 2)
        val labelRoom = columnPx - unitPx * CalendarTokens.LABEL_GAP_UNITS
        val shortFits = shortLabels.all { it.maxIntrinsicWidth(constraints.maxHeight) <= labelRoom }
        val labels = (if (shortFits) shortLabels else narrowLabels).map { it.measure(column) }
        val dayMeasurables = measurables.drop(DAYS_IN_WEEK * 2)
        val minRowPx = (minRowHeight.roundToPx() + unitPx - 1) / unitPx * unitPx
        // Every day fills its row, so the tile of the selected one is as high as its neighbours.
        val rowHeight = maxOf(minRowPx, dayMeasurables.maxOf { it.minIntrinsicHeight(columnPx) })
        val cell = Constraints.fixed(columnPx, rowHeight)
        val days = dayMeasurables.map { it.measure(cell) }
        val labelHeight = labels.maxOf { it.height }
        val rows = (leading + days.size + DAYS_IN_WEEK - 1) / DAYS_IN_WEEK
        val height = labelHeight + rows * (gapPx + rowHeight)
        layout(constraints.maxWidth, height) {
            labels.forEachIndexed { index, label ->
                label.placeRelative(startPx + index * columnPx, 0)
            }
            days.forEachIndexed { index, day ->
                val slot = leading + index
                day.placeRelative(
                    x = startPx + slot % DAYS_IN_WEEK * columnPx,
                    y = labelHeight + gapPx + slot / DAYS_IN_WEEK * (gapPx + rowHeight),
                )
            }
        }
    }
}

/** A weekday's name in [style], left out for screen readers: every day says its own weekday. */
@Composable
private fun WeekdayLabel(day: DayOfWeek, style: TextStyle, locale: Locale) {
    Text(
        text = day.getDisplayName(style, locale),
        color = AppTheme.colorScheme.onSurfaceVariant,
        style = AppTheme.typography.labelSmall,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier.clearAndSetSemantics {},
    )
}

@Composable
private fun DayCell(
    date: LocalDate,
    mark: PixelCalendarMark,
    markText: String?,
    isToday: Boolean,
    isSelected: Boolean,
    format: DateTimeFormatter,
    clickLabel: String?,
    onClick: (() -> Unit)?,
) {
    val scheme = AppTheme.colorScheme
    val unit = AppTheme.spacing.uiPixel
    val dateText = remember(date, format) { format.format(date) }
    val dayText = if (isToday) stringResource(R.string.calendar_today, dateText) else dateText
    val description =
        if (markText == null) dayText else stringResource(R.string.calendar_day, dayText, markText)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(unit, Alignment.CenterVertically),
        modifier = Modifier
            .then(if (onClick != null) dayClick(isSelected, clickLabel, onClick) else Modifier)
            .clearAndSetSemantics { contentDescription = description }
            .drawBehind {
                val unitPx = PixelScale.unitPx(unit, this)
                val steps = CalendarTokens.DAY_FRAME_STEPS
                if (isSelected) {
                    drawRects(SteppedFrame.inside(size, steps, unitPx), scheme.outlineVariant)
                    drawRects(SteppedFrame.border(size, steps, unitPx), scheme.outlineVariant)
                }
                if (isToday) {
                    drawRects(SteppedFrame.border(size, steps, unitPx), scheme.primary)
                }
            }
            .padding(vertical = unit * CalendarTokens.CELL_PADDING_UNITS),
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            color = if (mark ==
                PixelCalendarMark.NONE
            ) {
                scheme.onSurfaceVariant
            } else {
                scheme.onSurface
            },
            style = AppTheme.typography.labelMedium,
            maxLines = 1,
        )
        DayMark(mark)
    }
}

/**
 * Makes a day a button that says whether it [isSelected]. Pressed, it shows the same tile as when
 * selected.
 */
@Composable
private fun dayClick(isSelected: Boolean, label: String?, onClick: () -> Unit): Modifier {
    val scheme = AppTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    return Modifier
        .semantics { selected = isSelected }
        .clickable(
            interactionSource = interactionSource,
            indication = PixelIndication(
                shape = AppTheme.shapes.control,
                focusColor = scheme.secondary,
                pressFill = scheme.outlineVariant,
            ),
            onClickLabel = label,
            role = Role.Button,
            onClick = rememberHapticClick(InteractionRole.PressableSurface, onClick),
        )
}

@Composable
private fun DayMark(mark: PixelCalendarMark) {
    val scheme = AppTheme.colorScheme
    val unit = AppTheme.spacing.uiPixel
    Layout(
        modifier = Modifier.drawWithCache {
            val unitPx = PixelScale.unitPx(unit, this)
            onDrawBehind {
                drawMark(
                    mark = mark,
                    unitPx = unitPx,
                    line = scheme.outline,
                    fill = scheme.secondary,
                    dot = scheme.onSurfaceVariant,
                )
            }
        },
    ) { _, _ ->
        val side = CalendarTokens.MARK_UNITS * PixelScale.unitPx(unit, this)
        layout(side, side) {}
    }
}

/**
 * Draws [mark] in a square of [CalendarTokens.MARK_UNITS] cells of [unitPx], every edge on a whole
 * cell. The squares have the one-stair corners of a control.
 */
private fun DrawScope.drawMark(
    mark: PixelCalendarMark,
    unitPx: Int,
    line: Color,
    fill: Color,
    dot: Color,
) {
    val u = unitPx.toFloat()
    val cells = CalendarTokens.MARK_UNITS
    val steps = CalendarTokens.MARK_STEPS
    when (mark) {
        PixelCalendarMark.DONE -> {
            drawRects(SteppedFrame.inside(size, steps, unitPx), fill)
            drawRects(SteppedFrame.border(size, steps, unitPx), line)
        }

        PixelCalendarMark.PARTLY_DONE -> {
            val inner = cells - 2
            val empty = inner - inner / 2
            drawRect(
                color = fill,
                topLeft = Offset(u, u * (1 + empty)),
                size = Size(u * inner, u * (inner / 2)),
            )
            drawRects(SteppedFrame.border(size, steps, unitPx), line)
        }

        PixelCalendarMark.MISSED -> drawRects(SteppedFrame.border(size, steps, unitPx), line)

        PixelCalendarMark.PLANNED -> {
            // Every other cell of the border, leaving out the cut corners.
            val last = cells - 1
            for (y in 0..last) {
                for (x in 0..last) {
                    val onEdge = x == 0 || y == 0 || x == last || y == last
                    val corner = (x == 0 || x == last) && (y == 0 || y == last)
                    if (onEdge && !corner && (x + y) % 2 == 0) {
                        drawRect(line, topLeft = Offset(u * x, u * y), size = Size(u, u))
                    }
                }
            }
        }

        PixelCalendarMark.OFF -> {
            val dotCells = CalendarTokens.DOT_UNITS
            val start = u * ((cells - dotCells) / 2)
            drawRect(dot, topLeft = Offset(start, start), size = Size(u * dotCells, u * dotCells))
        }

        PixelCalendarMark.NONE -> Unit
    }
}

@Composable
private fun markLabel(mark: PixelCalendarMark, offLabel: String?): String? = when (mark) {
    PixelCalendarMark.DONE -> stringResource(R.string.calendar_mark_done)
    PixelCalendarMark.PARTLY_DONE -> stringResource(R.string.calendar_mark_partly_done)
    PixelCalendarMark.MISSED -> stringResource(R.string.calendar_mark_missed)
    PixelCalendarMark.PLANNED -> stringResource(R.string.calendar_mark_planned)
    PixelCalendarMark.OFF -> offLabel ?: stringResource(R.string.calendar_mark_off)
    PixelCalendarMark.NONE -> null
}

private const val DAYS_IN_WEEK = 7

/** The month's name with its year, such as "December 2026". */
private const val MONTH_SKELETON = "yMMMM"

/** A day as a screen reader says it, such as "Sunday, December 13". */
private const val DAY_SKELETON = "MMMMdEEEE"

private object CalendarTokens {
    /** A day's mark is 10 UI pixels square, so a half-full one splits its inside evenly. */
    const val MARK_UNITS = 10

    /** Marks have the one-stair corners of a control. */
    const val MARK_STEPS = 1

    /** The dot of a day off. */
    const val DOT_UNITS = 2

    /** Room above and below a day, inside today's frame. */
    const val CELL_PADDING_UNITS = 2

    /** Today's frame and the selected day's tile have the corners of a control. */
    const val DAY_FRAME_STEPS = 1

    /** The least height of a row whose days take taps. */
    val MinTouchHeight = 48.dp

    /** Between the weekday labels and each row of days. */
    const val ROW_GAP_UNITS = 1

    /** The least room a weekday label leaves beside it, so neighbouring names read apart. */
    const val LABEL_GAP_UNITS = 2
}

@Composable
private fun PixelMonthCalendarPreview(darkTheme: Boolean) {
    val month = YearMonth.of(2026, 12)
    val marks = List(month.lengthOfMonth()) { index ->
        when {
            index < 2 -> PixelCalendarMark.NONE
            index >= 13 -> if (index % 7 == 5) PixelCalendarMark.OFF else PixelCalendarMark.PLANNED
            index % 7 == 5 -> PixelCalendarMark.OFF
            index % 5 == 3 -> PixelCalendarMark.MISSED
            index % 4 == 1 -> PixelCalendarMark.PARTLY_DONE
            else -> PixelCalendarMark.DONE
        }
    }
    AppTheme(darkTheme = darkTheme) {
        Surface {
            PixelMonthCalendar(
                month = month,
                marks = marks,
                firstDayOfWeek = DayOfWeek.SUNDAY,
                today = month.atDay(13),
                onPreviousMonth = {},
                selectedDay = month.atDay(9),
                clickableDays = month.atDay(3)..month.atDay(13),
                onDayClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Preview(name = "Light", widthDp = 360)
@Composable
private fun PixelMonthCalendarLightPreview() = PixelMonthCalendarPreview(darkTheme = false)

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun PixelMonthCalendarDarkPreview() = PixelMonthCalendarPreview(darkTheme = true)

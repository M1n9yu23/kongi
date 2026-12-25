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

package com.debugyu.kongi.feature.homewidget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.presentation.breakOnlyBetweenWords
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.pet.kongiBitmap
import com.debugyu.kongi.ui.pet.kongiDescription
import com.debugyu.kongi.ui.pet.kongiSnoreBitmap
import kotlin.math.ceil

/**
 * The today widget for [state]: Kongi in a pixel frame with one line on how today is going, and
 * a bar when something is due. Tapping anywhere opens the app.
 *
 * Kongi is drawn as large as the widget allows, up to its size on the today screen, at a whole
 * number of device pixels per art pixel, and left out when it would come out smaller than the UI
 * pixel: the line and the bar are what the widget is for.
 */
@Composable
internal fun TodayWidgetContent(state: TodayWidgetState) {
    val context = LocalContext.current
    val metrics = WidgetMetrics(context)
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
    val openApp = if (launch != null) GlanceModifier.clickable(openApp(launch)) else GlanceModifier
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            // Marks this as the widget's own background and clips it to a square outline, which
            // tells the launcher the corners are handled: since Android 12 it otherwise rounds
            // them off, and with them the frame's stairs.
            .appWidgetBackground()
            .cornerRadius(0.dp)
            .then(openApp),
    ) {
        WidgetFrame(unit = metrics.unit, steps = TodayWidgetTokens.FRAME_STEPS)
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(metrics.unit + TodayWidgetTokens.ContentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val content = LocalSize.current.inside(metrics.unit)
            val kongi = state.kongi
            val progress = (state as? TodayWidgetState.Ready)?.progress
            val kongiScale = kongi?.let {
                kongiScale(it.first, it.second, content, metrics, hasBar = progress != null)
            }
            if (kongi != null && kongiScale != null) {
                // Kongi takes the room the line and the bar leave. The launcher lays an old
                // picture out again when the font size changes, before it is drawn anew, and then
                // Kongi is the one cut short rather than the line or the bar.
                KongiImage(
                    stage = kongi.first,
                    mood = kongi.second,
                    scale = kongiScale,
                    modifier = GlanceModifier.defaultWeight().fillMaxWidth(),
                )
                Spacer(GlanceModifier.height(metrics.gap))
            }
            val status = statusText(context, state)
            Text(
                text = status.breakOnlyBetweenWords(),
                // Screen readers get the sentence without the joiners.
                modifier = GlanceModifier.semantics { contentDescription = status },
                style = TextStyle(
                    color = WidgetColors.text,
                    fontSize = TodayWidgetTokens.TEXT_SIZE_SP.sp,
                    textAlign = TextAlign.Center,
                ),
                // A message without Kongi has the whole widget to itself.
                maxLines = if (state is TodayWidgetState.Ready) {
                    TodayWidgetTokens.TEXT_MAX_LINES
                } else {
                    TodayWidgetTokens.MESSAGE_MAX_LINES
                },
            )
            if (progress != null) {
                Spacer(GlanceModifier.height(metrics.gap))
                WidgetProgressBar(
                    fraction = progress.fraction,
                    maxWidth = content.width,
                    metrics = metrics,
                )
            }
        }
    }
}

/**
 * Device pixels per art pixel for Kongi in [content], with room left for the line under it and,
 * when [hasBar], the bar: as large as on the today screen at most, or null when Kongi would come
 * out smaller than the UI pixel.
 */
private fun kongiScale(
    stage: KongiStage,
    mood: KongiMood,
    content: DpSize,
    metrics: WidgetMetrics,
    hasBar: Boolean,
): Int? {
    val art = kongiBitmap(stage, mood, scale = 1, onDark = false)
    val barPx = if (hasBar) {
        metrics.gapPx + metrics.unitPx * WidgetProgressBarTokens.HEIGHT_UNITS
    } else {
        0
    }
    val scale = PixelScale.fit(
        artWidth = art.width,
        artHeight = art.height,
        preferred = metrics.px(TodayWidgetTokens.KongiArtPixelSize),
        maxWidth = metrics.px(content.width),
        maxHeight = metrics.px(content.height) - metrics.gapPx - metrics.textHeightPx() - barPx,
    )
    return scale.takeIf { it >= metrics.unitPx }
}

/**
 * Kongi at [scale] device pixels per art pixel, in the middle of the room it is given and at its own
 * size, so nothing rescales it.
 *
 * The launcher picks the light or the dark colours only when it shows the widget, so the letters
 * Kongi snores are drawn again over the picture, in a colour it picks as well.
 */
@Composable
private fun KongiImage(
    stage: KongiStage,
    mood: KongiMood,
    scale: Int,
    modifier: GlanceModifier = GlanceModifier,
) {
    val context = LocalContext.current
    val metrics = WidgetMetrics(context)
    val bitmap = kongiBitmap(stage, mood, scale, onDark = false)
    val ownSize = GlanceModifier.size(metrics.dp(bitmap.width), metrics.dp(bitmap.height))
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = kongiDescription(context.resources, stage, mood),
            modifier = ownSize,
        )
        if (mood == KongiMood.Asleep) {
            Image(
                provider = ImageProvider(kongiSnoreBitmap(stage, scale)),
                contentDescription = null,
                modifier = ownSize,
                colorFilter = ColorFilter.tint(WidgetColors.snore),
            )
        }
    }
}

private fun statusText(context: Context, state: TodayWidgetState): String {
    val resources = context.resources
    return when (state) {
        TodayWidgetState.NotAdopted -> resources.getString(R.string.home_widget_not_adopted)

        TodayWidgetState.Unavailable -> resources.getString(R.string.home_widget_unavailable)

        is TodayWidgetState.Ready -> {
            val progress = state.progress
            when {
                progress == null -> resources.getString(R.string.home_widget_progress_empty)

                progress.filled == 0 -> resources.getQuantityString(
                    R.plurals.home_widget_progress_none,
                    progress.due,
                    progress.due,
                )

                progress.filled == progress.due ->
                    resources.getString(R.string.home_widget_progress_all)

                else -> resources.getQuantityString(
                    R.plurals.home_widget_progress_some,
                    progress.due,
                    progress.filled,
                    progress.due,
                )
            }
        }
    }
}

private val TodayWidgetState.kongi: Pair<KongiStage, KongiMood>?
    get() = (this as? TodayWidgetState.Ready)?.let { it.stage to it.mood }

/** Opens the app's launcher activity, so the widget does not have to name it. */
private fun openApp(launch: Intent) = actionStartActivity(launch)

/** The room inside the frame and its padding, for a widget of this size. */
private fun DpSize.inside(unit: Dp): DpSize {
    val inset = (unit + TodayWidgetTokens.ContentPadding) * 2
    return DpSize(
        width = (width - inset).coerceAtLeast(0.dp),
        height = (height - inset).coerceAtLeast(0.dp),
    )
}

/**
 * The widget's sizes in whole device pixels, and back in dp for Glance: the launcher turns a dp
 * size into pixels by rounding, which lands on the same whole pixels.
 */
internal class WidgetMetrics(context: Context) {
    private val density = context.resources.displayMetrics.density
    private val fontScale = context.resources.configuration.fontScale

    /** Device pixels per UI pixel. */
    val unitPx: Int = px(TodayWidgetTokens.UiPixel)
    val unit: Dp = dp(unitPx)
    val gapPx: Int = unitPx * TodayWidgetTokens.GAP_UNITS
    val gap: Dp = dp(gapPx)

    fun px(size: Dp): Int = PixelScale.unitPx(size, Density(density))

    fun dp(px: Int): Dp = (px / density).dp

    /** About how tall the status line is at its most lines, at the user's font size. */
    fun textHeightPx(): Int {
        val lineHeight = TodayWidgetTokens.TEXT_SIZE_SP * fontScale * density *
            TodayWidgetTokens.LINE_HEIGHT_RATIO
        return ceil(lineHeight).toInt() * TodayWidgetTokens.TEXT_MAX_LINES
    }
}

private object TodayWidgetTokens {
    /** The app's UI pixel: the frame's line, its stairs and the gaps are counted in it. */
    val UiPixel = 2.dp

    /** Kongi's art pixel on the today screen, the largest the widget draws it. */
    val KongiArtPixelSize = 4.dp

    val ContentPadding = 8.dp
    const val FRAME_STEPS = 2
    const val GAP_UNITS = 4
    const val TEXT_SIZE_SP = 14f
    const val TEXT_MAX_LINES = 2
    const val MESSAGE_MAX_LINES = 4

    /** A system font line is about this much taller than its font size. */
    const val LINE_HEIGHT_RATIO = 1.2f
}

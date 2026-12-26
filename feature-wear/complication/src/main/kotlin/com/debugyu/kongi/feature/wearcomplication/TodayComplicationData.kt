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

package com.debugyu.kongi.feature.wearcomplication

import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

/** The complication types the service offers, in the order of its manifest entry. */
internal val SupportedComplicationTypes = setOf(
    ComplicationType.RANGED_VALUE,
    ComplicationType.SHORT_TEXT,
)

/**
 * [state] as complication data of [type], one of [SupportedComplicationTypes]: a count such as
 * "1/3" beside a bamboo leaf, with a ring filled that far for a ranged value. Without a count the
 * text is a dash and the ring is empty. [tapAction] opens the watch app.
 */
internal fun todayComplicationData(
    context: Context,
    state: TodayComplicationState,
    type: ComplicationType,
    tapAction: PendingIntent?,
): ComplicationData {
    val text = PlainComplicationText.Builder(shortText(context, state)).build()
    val description = PlainComplicationText.Builder(description(context, state)).build()
    val icon = MonochromaticImage.Builder(
        Icon.createWithResource(context, R.drawable.ic_complication_leaf),
    ).build()
    return when (type) {
        ComplicationType.RANGED_VALUE -> {
            val progress = state as? TodayComplicationState.Progress
            RangedValueComplicationData.Builder(
                value = progress?.filled?.toFloat() ?: 0f,
                min = 0f,
                max = progress?.due?.toFloat() ?: 1f,
                contentDescription = description,
            )
                .setText(text)
                .setMonochromaticImage(icon)
                .setTapAction(tapAction)
                .build()
        }

        ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(text, description)
            .setMonochromaticImage(icon)
            .setTapAction(tapAction)
            .build()

        else -> throw IllegalArgumentException("Unsupported complication type: $type")
    }
}

private fun shortText(context: Context, state: TodayComplicationState): String = when (state) {
    is TodayComplicationState.Progress ->
        context.getString(R.string.wear_complication_progress, state.filled, state.due)

    else -> context.getString(R.string.wear_complication_nothing)
}

private fun description(context: Context, state: TodayComplicationState): String = when (state) {
    is TodayComplicationState.Progress -> state.description.resolve(context)

    TodayComplicationState.NothingDue ->
        context.getString(WatchTodayR.string.watch_today_progress_empty)

    TodayComplicationState.Free ->
        context.getString(WatchTodayR.string.watch_today_progress_free)

    TodayComplicationState.NotReceived -> context.getString(R.string.wear_complication_not_received)

    TodayComplicationState.NotAdopted -> context.getString(R.string.wear_complication_not_adopted)

    TodayComplicationState.Outdated -> context.getString(R.string.wear_complication_outdated)
}

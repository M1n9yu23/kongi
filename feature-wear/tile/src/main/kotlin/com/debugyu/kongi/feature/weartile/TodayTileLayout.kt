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

package com.debugyu.kongi.feature.weartile

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ProtoLayoutScope
import androidx.wear.protolayout.ResourceBuilders
import com.debugyu.kongi.core.designsystemwear.tile.WearTileColors
import com.debugyu.kongi.core.designsystemwear.tile.wearTileProgressBar
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.presentation.breakOnlyBetweenWords
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.pet.kongiBitmap
import com.debugyu.kongi.ui.pet.kongiDescription
import java.io.ByteArrayOutputStream
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

private object TodayTileTokens {
    /** The watch's UI pixel, as in the app; Kongi's art pixels and the bar's are this size. */
    val UiPixel = 2.dp

    /** The progress bar's width in UI pixels: 96 dp on the watch, as on the Kongi screen. */
    const val PROGRESS_WIDTH_UNITS = 48

    /** Wide enough for two short lines, narrow enough to stay off the round edge. */
    const val TEXT_WIDTH_DP = 152f
    const val TEXT_SIZE_SP = 14f
    const val TEXT_MAX_LINES = 3
    const val GAP_DP = 8f

    const val OPEN_APP_ID = "open_app"
    const val PNG_QUALITY = 100
}

/**
 * The tile's layout for [state]: Kongi in the middle with one line on how today is going, and a
 * bar when today asks for something. Tapping anywhere opens the watch app.
 *
 * Kongi and the bar are bitmaps drawn for [device]'s density and registered with [scope], which
 * sends them along with the layout.
 */
internal fun todayTileLayout(
    context: Context,
    state: TodayTileState,
    device: DeviceParameters,
    scope: ProtoLayoutScope,
): LayoutElement {
    val unitPx = uiPixelPx(device)
    val column = LayoutElementBuilders.Column.Builder()
        .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
    state.kongi?.let { (stage, mood) ->
        column.addContent(
            image(
                bitmap = kongiBitmap(stage, mood, unitPx, onDark = true),
                device = device,
                scope = scope,
                description = kongiDescription(context.resources, stage, mood),
            ),
        )
        column.addContent(gap())
    }
    column.addContent(text(statusText(context, state)))
    state.progressFraction?.let { progress ->
        column.addContent(gap())
        column.addContent(
            image(
                bitmap = wearTileProgressBar(
                    progress,
                    TodayTileTokens.PROGRESS_WIDTH_UNITS,
                    unitPx,
                ),
                device = device,
                scope = scope,
                description = null,
            ),
        )
    }
    return LayoutElementBuilders.Box.Builder()
        .setWidth(expand())
        .setHeight(expand())
        .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
        .setVerticalAlignment(LayoutElementBuilders.VERTICAL_ALIGN_CENTER)
        .setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setBackground(
                    ModifiersBuilders.Background.Builder()
                        .setColor(argb(WearTileColors.background))
                        .build(),
                )
                .setClickable(openAppClickable(context))
                .build(),
        )
        .addContent(column.build())
        .build()
}

private fun statusText(context: Context, state: TodayTileState): String = when (state) {
    TodayTileState.NotReceived -> context.getString(R.string.wear_tile_not_received)

    TodayTileState.NotAdopted -> context.getString(R.string.wear_tile_not_adopted)

    is TodayTileState.Outdated -> context.getString(R.string.wear_tile_outdated)

    is TodayTileState.Ready -> state.progress?.text?.resolve(context)
        ?: context.getString(WatchTodayR.string.watch_today_progress_empty)
}

private fun uiPixelPx(device: DeviceParameters): Int =
    PixelScale.unitPx(TodayTileTokens.UiPixel, Density(device.screenDensity))

/**
 * [bitmap] shown at exactly its own size in device pixels, so that the watch draws it without
 * scaling and the art pixels stay sharp.
 */
private fun image(
    bitmap: Bitmap,
    device: DeviceParameters,
    scope: ProtoLayoutScope,
    description: String?,
): LayoutElement {
    val builder = LayoutElementBuilders.Image.Builder(scope)
        .setImageResource(bitmap.toImageResource())
        .setWidth(dp(bitmap.width / device.screenDensity))
        .setHeight(dp(bitmap.height / device.screenDensity))
    if (description != null) {
        builder.setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setSemantics(
                    ModifiersBuilders.Semantics.Builder()
                        .setContentDescription(description)
                        .build(),
                )
                .build(),
        )
    }
    return builder.build()
}

private val TodayTileState.kongi: Pair<KongiStage, KongiMood>?
    get() = when (this) {
        TodayTileState.NotReceived, TodayTileState.NotAdopted -> null

        // The mood is from another day, so Kongi is shown calm.
        is TodayTileState.Outdated -> stage?.let { it to KongiMood.Calm }

        is TodayTileState.Ready -> stage to mood
    }

private val TodayTileState.progressFraction: Float?
    get() = (this as? TodayTileState.Ready)?.progress?.fraction

private fun text(value: String): LayoutElement = LayoutElementBuilders.Text.Builder()
    .setText(value.breakOnlyBetweenWords())
    // Screen readers get the sentence without the joiners.
    .setModifiers(
        ModifiersBuilders.Modifiers.Builder()
            .setSemantics(
                ModifiersBuilders.Semantics.Builder()
                    .setContentDescription(value)
                    .build(),
            )
            .build(),
    )
    .setMaxLines(TodayTileTokens.TEXT_MAX_LINES)
    .setMultilineAlignment(LayoutElementBuilders.TEXT_ALIGN_CENTER)
    .setFontStyle(
        LayoutElementBuilders.FontStyle.Builder()
            .setSize(sp(TodayTileTokens.TEXT_SIZE_SP))
            .setColor(argb(WearTileColors.onBackground))
            .build(),
    )
    .build()
    .let { textElement ->
        LayoutElementBuilders.Box.Builder()
            .setWidth(dp(TodayTileTokens.TEXT_WIDTH_DP))
            .addContent(textElement)
            .build()
    }

private fun gap(): LayoutElement = LayoutElementBuilders.Spacer.Builder()
    .setHeight(dp(TodayTileTokens.GAP_DP))
    .build()

/** Opens the watch app's launcher activity, so the tile does not have to name it. */
private fun openAppClickable(context: Context): ModifiersBuilders.Clickable {
    val launcher = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
    val clickable = ModifiersBuilders.Clickable.Builder().setId(TodayTileTokens.OPEN_APP_ID)
    if (launcher != null) {
        clickable.setOnClick(
            ActionBuilders.LaunchAction.Builder()
                .setAndroidActivity(
                    ActionBuilders.AndroidActivity.Builder()
                        .setPackageName(launcher.packageName)
                        .setClassName(launcher.className)
                        .build(),
                )
                .build(),
        )
    }
    return clickable.build()
}

private fun Bitmap.toImageResource(): ResourceBuilders.ImageResource {
    val png = ByteArrayOutputStream().use { stream ->
        compress(Bitmap.CompressFormat.PNG, TodayTileTokens.PNG_QUALITY, stream)
        stream.toByteArray()
    }
    return ResourceBuilders.ImageResource.Builder()
        .setInlineResource(
            ResourceBuilders.InlineImageResource.Builder()
                .setData(png)
                .setWidthPx(width)
                .setHeightPx(height)
                .setFormat(ResourceBuilders.IMAGE_FORMAT_UNDEFINED)
                .build(),
        )
        .build()
}

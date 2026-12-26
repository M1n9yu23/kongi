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
import androidx.wear.protolayout.DimensionBuilders.DpProp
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
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.bedSpot
import com.debugyu.kongi.ui.house.seatSpot
import com.debugyu.kongi.ui.house.smallCabinBitmap
import com.debugyu.kongi.ui.pet.kongiAtHomeBitmap
import com.debugyu.kongi.ui.pet.kongiDescription
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

private object TodayTileTokens {
    /** The watch's UI pixel, as in the app; the bar's pixels are this size. */
    val UiPixel = 2.dp

    /** The progress bar's width in UI pixels: 96 dp on the watch, as on the Kongi screen. */
    const val PROGRESS_WIDTH_UNITS = 48

    /** Art pixels of the room from top to bottom, as on the Kongi screen. */
    const val ROOM_ROWS = 100

    /** Above the room, where the round screen is narrow. */
    const val ROOM_TOP_DP = 14f

    /** Enough for Kongi's face even in bed, however much text there is. */
    const val ROOM_MIN_HEIGHT_DP = 80f

    /** Of the screen's width: as wide as a line can be right under a whole room. */
    const val TEXT_WIDTH = 0.76f

    /** Without a room, wide enough for two short lines and clear of the round edge. */
    const val MESSAGE_WIDTH_DP = 152f
    const val TEXT_SIZE_SP = 14f
    const val TEXT_LINE_HEIGHT_SP = 17.5f
    const val TEXT_MAX_LINES = 3

    /** What a line keeps from the round edge, both ends together. */
    const val EDGE_SPACE_DP = 4f
    const val TEXT_GAP_DP = 3f
    const val BAR_GAP_DP = 4f

    const val OPEN_APP_ID = "open_app"
    const val PNG_QUALITY = 100
}

/**
 * The tile's layout for [state]: Kongi in the room the user arranged, as on the Kongi screen but
 * standing still, with one line on how today is going under it, and a bar when today asks for
 * something. Without a Kongi there is only a message. Tapping anywhere opens the watch app.
 *
 * The room gives up rows at the top for text that takes more space. It and the bar are bitmaps drawn
 * for [device]'s density and registered with [scope], which sends them along with the layout.
 */
internal fun todayTileLayout(
    context: Context,
    state: TodayTileState,
    device: DeviceParameters,
    scope: ProtoLayoutScope,
): LayoutElement {
    val status = statusText(context, state)
    val kongi = state.kongi
    val content = if (kongi == null) {
        text(status, dp(TodayTileTokens.MESSAGE_WIDTH_DP))
    } else {
        home(context, kongi, status, state.progressFraction, device, scope)
    }
    return LayoutElementBuilders.Box.Builder()
        .setWidth(expand())
        .setHeight(expand())
        .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
        .setVerticalAlignment(
            if (kongi == null) {
                LayoutElementBuilders.VERTICAL_ALIGN_CENTER
            } else {
                LayoutElementBuilders.VERTICAL_ALIGN_TOP
            },
        )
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
        .addContent(content)
        .build()
}

/** [kongi]'s room across the screen, with [status] and a bar for [progress] under it. */
private fun home(
    context: Context,
    kongi: TodayTileKongi,
    status: String,
    progress: Float?,
    device: DeviceParameters,
    scope: ProtoLayoutScope,
): LayoutElement {
    val bar = progress?.let {
        wearTileProgressBar(it, TodayTileTokens.PROGRESS_WIDTH_UNITS, uiPixelPx(device))
    }
    val room = roomBitmap(
        kongi = kongi,
        widthPx = device.px(device.screenWidthDp.toFloat()).roundToInt(),
        maxHeightPx = roomHeightPx(status, bar, device),
    )
    val column = LayoutElementBuilders.Column.Builder()
        .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
        .addContent(gap(TodayTileTokens.ROOM_TOP_DP))
        .addContent(
            image(
                bitmap = room,
                device = device,
                scope = scope,
                description = kongiDescription(context.resources, kongi.stage, kongi.mood),
            ),
        )
        .addContent(gap(TodayTileTokens.TEXT_GAP_DP))
        .addContent(text(status, dp(device.screenWidthDp * TodayTileTokens.TEXT_WIDTH)))
    if (bar != null) {
        column.addContent(gap(TodayTileTokens.BAR_GAP_DP))
            .addContent(image(bitmap = bar, device = device, scope = scope, description = null))
    }
    return column.build()
}

/** Kongi where it is on the phone's home screen as well: in bed at night, otherwise on its seat. */
private fun roomBitmap(kongi: TodayTileKongi, widthPx: Int, maxHeightPx: Int): Bitmap {
    val bed = kongi.cabin.bedSpot.takeIf { kongi.mood == KongiMood.Asleep }
    return smallCabinBitmap(
        cabin = kongi.cabin,
        conditions = kongi.conditions,
        spot = bed ?: kongi.cabin.seatSpot,
        sitter = kongiAtHomeBitmap(
            stage = kongi.stage,
            mood = kongi.mood,
            isNight = kongi.conditions.light == SceneLight.Night,
            isInBed = bed != null,
        ),
        widthPx = widthPx,
        rows = TodayTileTokens.ROOM_ROWS,
        maxHeightPx = maxHeightPx,
    )
}

/** Returns how high the room can be above [status] and [bar]. */
private fun roomHeightPx(status: String, bar: Bitmap?, device: DeviceParameters): Int {
    val edge = device.px(TodayTileTokens.EDGE_SPACE_DP)
    val textTop = device.px(TodayTileTokens.TEXT_GAP_DP)
    val lines = textLines(
        text = status.breakOnlyBetweenWords(),
        textSizePx = device.spPx(TodayTileTokens.TEXT_SIZE_SP),
        lineHeightPx = device.spPx(TodayTileTokens.TEXT_LINE_HEIGHT_SP),
        maxWidthPx = device.px(device.screenWidthDp * TodayTileTokens.TEXT_WIDTH).toInt(),
        maxLines = TodayTileTokens.TEXT_MAX_LINES,
    ).map { BelowRoom(widthPx = it.widthPx + edge, bottomPx = textTop + it.bottomPx) }
    val below = lines + listOfNotNull(bar).map {
        val barTop = lines.last().bottomPx + device.px(TodayTileTokens.BAR_GAP_DP)
        BelowRoom(widthPx = it.width + edge, bottomPx = barTop + it.height)
    }
    return roomHeightOnRoundScreen(
        diameterPx = device.px(minOf(device.screenWidthDp, device.screenHeightDp).toFloat()),
        topPx = device.px(TodayTileTokens.ROOM_TOP_DP),
        below = below,
    ).coerceAtLeast(device.px(TodayTileTokens.ROOM_MIN_HEIGHT_DP).roundToInt())
}

private fun DeviceParameters.px(dp: Float): Float = dp * screenDensity

private fun DeviceParameters.spPx(sp: Float): Float = px(sp * fontScale)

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

private val TodayTileState.kongi: TodayTileKongi?
    get() = when (this) {
        TodayTileState.NotReceived, TodayTileState.NotAdopted -> null
        is TodayTileState.Outdated -> kongi
        is TodayTileState.Ready -> kongi
    }

private val TodayTileState.progressFraction: Float?
    get() = (this as? TodayTileState.Ready)?.progress?.fraction

private fun text(value: String, width: DpProp): LayoutElement = LayoutElementBuilders.Text.Builder()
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
    .setLineHeight(sp(TodayTileTokens.TEXT_LINE_HEIGHT_SP))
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
            .setWidth(width)
            .addContent(textElement)
            .build()
    }

private fun gap(heightDp: Float): LayoutElement = LayoutElementBuilders.Spacer.Builder()
    .setHeight(dp(heightDp))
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

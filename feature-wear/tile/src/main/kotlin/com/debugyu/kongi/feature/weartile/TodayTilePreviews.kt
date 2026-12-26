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
import androidx.wear.tiles.tooling.preview.Preview
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tiles.tooling.preview.TilePreviewHelper
import androidx.wear.tooling.preview.devices.WearDevices
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi

private fun preview(context: Context, state: TodayTileState) = TilePreviewData { request ->
    TilePreviewHelper.singleTimelineEntryTileBuilder(
        todayTileLayout(context, state, request.deviceConfiguration, request.scope),
    ).build()
}

private fun previewKongi(mood: KongiMood) = TodayTileKongi(
    stage = KongiStage.Baby,
    mood = mood,
    cabin = Cabin.Default,
    conditions = SceneConditions(SceneLight.Day),
)

@Preview(device = WearDevices.LARGE_ROUND)
private fun readyPreview(context: Context) = preview(
    context,
    TodayTileState.Ready(
        kongi = previewKongi(KongiMood.Cheerful),
        progress = WatchProgressUi(UiText.DynamicString("1 of 3 done"), 1 / 3f),
    ),
)

@Preview(device = WearDevices.LARGE_ROUND)
private fun nothingDuePreview(context: Context) = preview(
    context,
    TodayTileState.Ready(previewKongi(KongiMood.Calm), progress = null),
)

@Preview(device = WearDevices.LARGE_ROUND)
private fun outdatedPreview(context: Context) =
    preview(context, TodayTileState.Outdated(previewKongi(KongiMood.Calm)))

@Preview(device = WearDevices.LARGE_ROUND)
private fun notReceivedPreview(context: Context) = preview(context, TodayTileState.NotReceived)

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

package com.debugyu.kongi.ui.house

import com.debugyu.kongi.domain.house.model.YardBackdrop

/**
 * Paints what lies beyond the yard: the sky in [light] with its sun or moon at [sun], and
 * [backdrop] in front of it, its near hills white when [snowy].
 */
internal fun SceneCanvas.drawOutdoors(
    backdrop: YardBackdrop,
    light: SceneLight,
    sun: SunPlace,
    snowy: Boolean,
) {
    drawSky(light, sun)
    drawExtended(backdropArt(backdrop))
    if (snowy) replace(Material.HILL, Material.SNOW)
}

private fun backdropArt(backdrop: YardBackdrop): SceneArt = when (backdrop) {
    YardBackdrop.BambooGrove -> BambooGroveArt.Backdrop
    YardBackdrop.CherryRiver -> CherryRiverArt.Backdrop
    YardBackdrop.SummerSea -> SummerSeaArt.Backdrop
    YardBackdrop.MapleMountain -> MapleMountainArt.Backdrop
    YardBackdrop.SnowyVillage -> SnowyVillageArt.Backdrop
}

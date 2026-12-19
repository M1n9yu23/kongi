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

package com.debugyu.kongi.core.pixelart

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colours sprites and icons are painted in.
 *
 * They are the same in the light and dark themes, and on the phone and the watch: Kongi is the
 * same panda at night. Its black fur has a [furSheen] along its outer edges, so that the ears and
 * limbs keep their shape on the dark background, and it sits on a patch of grass that sets it apart
 * from either background. They live here, beside the sprites, because the watch app cannot depend
 * on the phone's design system; both themes take them from [Grove].
 */
@Immutable
class ArtColors private constructor(
    /** Outlines, and the panda's black fur. */
    val ink: Color,
    val tan: Color,
    val tanShade: Color,
    val cream: Color,
    val blush: Color,
    /** Bamboo leaves and grass. */
    val leaf: Color,
    val leafDark: Color,
    val leafLight: Color,
    val coral: Color,
    val gold: Color,
    val blue: Color,
    val blueDark: Color,
    /** The panda's white fur. */
    val fur: Color,
    val furShade: Color,
    /** The light along the edge of the panda's black fur. */
    val furSheen: Color,
) {
    companion object {
        /** The "cream grove" palette picked for Kongi; the only set of art colours. */
        val Grove: ArtColors = ArtColors(
            ink = Color(0xFF3A2A22),
            tan = Color(0xFFEBCB91),
            tanShade = Color(0xFFC99F63),
            cream = Color(0xFFF5EDD8),
            blush = Color(0xFFE8908A),
            leaf = Color(0xFF78B04F),
            leafDark = Color(0xFF3F6B2D),
            leafLight = Color(0xFFA9D27A),
            coral = Color(0xFFE66F63),
            gold = Color(0xFFF2C14E),
            blue = Color(0xFF5AA3D6),
            blueDark = Color(0xFF33709F),
            fur = Color(0xFFFFFAF0),
            furShade = Color(0xFFE2D4BA),
            furSheen = Color(0xFF5E4A40),
        )
    }
}

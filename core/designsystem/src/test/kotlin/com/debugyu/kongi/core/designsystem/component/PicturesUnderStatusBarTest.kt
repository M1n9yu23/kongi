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

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test

class PicturesUnderStatusBarTest {

    private val pictures = PicturesUnderStatusBar()

    @Test
    fun icons_noPicture_suitTheTheme() {
        assertThat(pictures.needDarkIcons()).isFalse()
        pictures.darkOnTheme = true
        assertThat(pictures.needDarkIcons()).isTrue()
    }

    @Test
    fun icons_pictureInFront_suitThePicture() {
        pictures.shown += PictureUnderStatusBar(dark = true, isInFront = true)

        assertThat(pictures.needDarkIcons()).isTrue()
    }

    @Test
    fun icons_plainScreenComesIn_suitTheThemeAtOnce() {
        pictures.shown += PictureUnderStatusBar(dark = true, isInFront = false)

        assertThat(pictures.needDarkIcons()).isFalse()
    }

    @Test
    fun icons_nextPictureComesInUnknown_stayAsTheyAre() {
        pictures.shown += PictureUnderStatusBar(dark = true)
        pictures.shown += PictureUnderStatusBar(dark = null)

        assertThat(pictures.needDarkIcons()).isTrue()
    }

    @Test
    fun icons_nextPictureComesIn_suitItBeforeItIsInFront() {
        pictures.shown += PictureUnderStatusBar(dark = true)
        pictures.shown += PictureUnderStatusBar(dark = false)

        assertThat(pictures.needDarkIcons()).isFalse()
    }

    /** A swipe back shows the screen behind while the one in front can still stay. */
    @Test
    fun icons_pictureBehindTheOneInFront_suitTheOneInFront() {
        pictures.shown += PictureUnderStatusBar(dark = true, isInFront = true)
        pictures.shown += PictureUnderStatusBar(dark = false)

        assertThat(pictures.needDarkIcons()).isTrue()
    }

    @Test
    fun icons_loadingScreenWithNothingBehind_suitTheTheme() {
        pictures.shown += PictureUnderStatusBar(dark = null, isInFront = true)

        assertThat(pictures.needDarkIcons()).isFalse()
    }
}

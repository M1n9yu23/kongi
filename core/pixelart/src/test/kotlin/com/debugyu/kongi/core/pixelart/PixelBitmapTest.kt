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

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isInstanceOf
import org.junit.jupiter.api.Test

class PixelBitmapTest {

    @Test
    fun enlarge_byTwo_repeatsEachPixelIntoASquare() {
        val pixels = intArrayOf(
            1,
            2,
            3,
            4,
        )

        val enlarged = enlarge(pixels, width = 2, height = 2, scale = 2)

        assertThat(enlarged.toList()).containsExactly(
            1, 1, 2, 2,
            1, 1, 2, 2,
            3, 3, 4, 4,
            3, 3, 4, 4,
        )
    }

    @Test
    fun enlarge_wideImageByThree_keepsRowsApart() {
        val pixels = intArrayOf(5, 6, 7)

        val enlarged = enlarge(pixels, width = 3, height = 1, scale = 3)

        val row = listOf(5, 5, 5, 6, 6, 6, 7, 7, 7)
        assertThat(enlarged.toList()).containsExactly(*(row + row + row).toTypedArray())
    }

    @Test
    fun enlarge_byOne_returnsTheSamePixels() {
        val pixels = intArrayOf(1, 2, 3, 4, 5, 6)

        val enlarged = enlarge(pixels, width = 3, height = 2, scale = 1)

        assertThat(enlarged.toList()).containsExactly(1, 2, 3, 4, 5, 6)
    }

    @Test
    fun enlarge_zeroScale_throws() {
        assertFailure { enlarge(intArrayOf(1), width = 1, height = 1, scale = 0) }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun enlarge_sizeDoesNotMatchPixels_throws() {
        assertFailure { enlarge(intArrayOf(1, 2, 3), width = 2, height = 2, scale = 1) }
            .isInstanceOf<IllegalArgumentException>()
    }
}

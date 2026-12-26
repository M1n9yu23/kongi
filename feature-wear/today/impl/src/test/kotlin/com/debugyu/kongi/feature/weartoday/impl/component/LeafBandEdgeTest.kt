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

package com.debugyu.kongi.feature.weartoday.impl.component

import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class LeafBandEdgeTest {

    /** Bands of 78 dp at the top and 86 dp at the bottom. */
    @ParameterizedTest(name = "row {0}..{1} on {2} -> {3}")
    @CsvSource(
        // Clear of the band at the top, even if the one at the bottom would cover it.
        "78, 136, 227, Top",
        "150, 208, 227, Top",
        // Under the band at the top.
        "77, 135, 227, Bottom",
        "10, 68, 227, Bottom",
        "40, 98, 192, Bottom",
        // Too tall for either: the band that covers less of it.
        "75, 150, 227, Top",
        "60, 150, 227, Bottom",
    )
    fun leafBandEdgeFor_rowJustTapped_keepsItInView(
        rowTop: Int,
        rowBottom: Int,
        screenHeight: Int,
        expected: LeafBandEdge,
    ) {
        assertThat(leafBandEdgeFor(rowTop.dp, rowBottom.dp, screenHeight.dp)).isEqualTo(expected)
    }
}

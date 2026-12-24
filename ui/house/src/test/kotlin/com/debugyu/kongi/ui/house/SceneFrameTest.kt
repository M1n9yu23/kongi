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

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThanOrEqualTo
import com.debugyu.kongi.domain.house.model.Yard
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class SceneFrameTest {

    @Test
    fun frame_pixel6aWidth_isSevenPixelsPerCellAndCutsHalfACellEachSide() {
        val frame = frame(widthPx = 1080)

        assertThat(frame.cellPx).isEqualTo(7)
        assertThat(frame.columns).isEqualTo(0..154)
        assertThat(frame.columnPx(0)).isEqualTo(-3)
        assertThat(frame.heightPx).isEqualTo(952)
    }

    @Test
    fun frame_widerThanTheScene_showsMoreColumnsOnBothSides() {
        val frame = frame(widthPx = 1120)

        assertThat(frame.cellPx).isEqualTo(7)
        assertThat(frame.columns).isEqualTo(-3..157)
    }

    @ParameterizedTest
    @ValueSource(ints = [1, 100, 320, 540, 720, 1080, 1440, 1840, 2560])
    fun frame_anyWidth_coversTheScreenFromEdgeToEdge(widthPx: Int) {
        val frame = frame(widthPx)

        assertThat(frame.columnPx(frame.columns.first)).isLessThanOrEqualTo(0)
        assertThat(frame.columnPx(frame.columns.last + 1)).isGreaterThanOrEqualTo(widthPx)
    }

    @Test
    fun rows_tallerScene_addsSkyAndKeepsTheFloor() {
        val usual = frame(widthPx = 1080)
        val taller = frame(widthPx = 1080, rowCount = SceneFrame.DEFAULT_ROWS + 40)

        assertThat(usual.rows).isEqualTo(-86..49)
        assertThat(taller.rows).isEqualTo(-126..49)
        assertThat(taller.rowPx(0) - usual.rowPx(0)).isEqualTo(40 * usual.cellPx)
    }

    @Test
    fun columns_everyWidth_centresTheYard() {
        val frame = frame(widthPx = 1200)

        val before = frame.columnPx(0)
        val after = frame.widthPx - frame.columnPx(Yard.COLUMNS)

        assertThat(after - before).isLessThanOrEqualTo(1)
        assertThat(after - before).isGreaterThanOrEqualTo(0)
    }

    @Test
    fun rows_cabin_startsItsFloorLowerThanTheYard() {
        val cabin = frame(widthPx = 1080, floorRows = SceneFrame.CABIN_FLOOR_ROWS)

        assertThat(cabin.rows).isEqualTo(-92..43)
        assertThat(cabin.heightPx).isEqualTo(frame(widthPx = 1080).heightPx)
    }

    private fun frame(
        widthPx: Int,
        rowCount: Int = SceneFrame.DEFAULT_ROWS,
        floorRows: Int = SceneFrame.YARD_FLOOR_ROWS,
    ) = SceneFrame(widthPx, rowCount, floorRows)
}

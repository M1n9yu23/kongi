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

package com.debugyu.kongi.feature.homewidget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isGreaterThan
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isTrue
import com.debugyu.kongi.feature.homewidget.TodayWidgetLayout.ListBelow
import com.debugyu.kongi.feature.homewidget.TodayWidgetLayout.ListBeside
import com.debugyu.kongi.feature.homewidget.TodayWidgetLayout.SummaryOnly
import org.junit.jupiter.api.Test

/** Sizes are the room inside the frame: a widget's own size less 20 dp each way. */
internal class TodayWidgetLayoutTest {

    private fun layout(width: Dp, height: Dp, textSize: Dp = 14.dp) =
        todayWidgetLayout(DpSize(width, height), textSize)

    @Test
    fun layout_twoByTwoCells_keepsKongiAlone() {
        assertThat(layout(153.dp, 205.dp)).isEqualTo(SummaryOnly)
        assertThat(layout(90.dp, 90.dp)).isEqualTo(SummaryOnly)
    }

    @Test
    fun layout_threeCellsWide_putsTheListBeside() {
        val layout = layout(246.dp, 205.dp)

        assertThat(layout).isInstanceOf<ListBeside>()
        assertThat((layout as ListBeside).showsIcons).isTrue()
    }

    @Test
    fun layout_wideAndOneCellHigh_stillHasTheList() {
        assertThat(layout(340.dp, 90.dp)).isInstanceOf<ListBeside>()
    }

    @Test
    fun layout_wideAndTall_keepsKongiCloseToItsLine() {
        val layout = layout(340.dp, 440.dp)

        assertThat(layout).isInstanceOf<ListBeside>()
        assertThat((layout as ListBeside).summary.height.value).isLessThanOrEqualTo(220f)
    }

    @Test
    fun layout_narrowAndThreeCellsTall_putsTheListBelow() {
        val layout = layout(153.dp, 325.dp)

        assertThat(layout).isInstanceOf<ListBelow>()
        assertThat((layout as ListBelow).showsIcons).isTrue()
    }

    @Test
    fun layout_narrowAtLargeFont_leavesTheIconsOut() {
        val layout = layout(153.dp, 325.dp, textSize = 28.dp)

        assertThat(layout).isInstanceOf<ListBelow>()
        assertThat((layout as ListBelow).showsIcons).isFalse()
    }

    @Test
    fun layout_noRoomForANameAtLargeFont_keepsKongiAlone() {
        assertThat(layout(246.dp, 205.dp, textSize = 28.dp)).isEqualTo(SummaryOnly)
    }

    @Test
    fun layout_veryWide_stopsWideningKongisColumn() {
        val layout = layout(800.dp, 300.dp) as ListBeside

        assertThat(layout.summary.width.value).isLessThanOrEqualTo(180f)
        assertThat(800f - layout.summary.width.value).isGreaterThan(600f)
    }
}

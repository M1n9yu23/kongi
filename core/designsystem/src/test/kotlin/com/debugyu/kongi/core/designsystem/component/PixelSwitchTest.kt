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
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class PixelSwitchTest {

    @Test
    fun knob_off_sitsOneUnitInsideTheLeftBorder() {
        assertThat(switchKnobLeftPx(0f, UNIT_PX))
            .isEqualTo(SwitchTokens.KNOB_INSET_UNITS * UNIT_PX)
    }

    @Test
    fun knob_on_sitsOneUnitInsideTheRightBorder() {
        val right = switchKnobLeftPx(1f, UNIT_PX) + SwitchTokens.KNOB_UNITS * UNIT_PX

        assertThat(right)
            .isEqualTo((SwitchTokens.WIDTH_UNITS - SwitchTokens.KNOB_INSET_UNITS) * UNIT_PX)
    }

    @Test
    fun knob_midway_standsOnTheNearestDevicePixel() {
        // 0.33 of 8 units of travel is 13.2 px, between two and three whole units.
        assertThat(switchKnobLeftPx(0.33f, UNIT_PX))
            .isEqualTo(SwitchTokens.KNOB_INSET_UNITS * UNIT_PX + 13)
    }

    @Test
    fun knob_outOfRange_staysOnTheTrack() {
        assertThat(switchKnobLeftPx(-1f, UNIT_PX)).isEqualTo(switchKnobLeftPx(0f, UNIT_PX))
        assertThat(switchKnobLeftPx(2f, UNIT_PX)).isEqualTo(switchKnobLeftPx(1f, UNIT_PX))
    }

    private companion object {
        /** A UI pixel on a Pixel 6a. */
        const val UNIT_PX = 5
    }
}

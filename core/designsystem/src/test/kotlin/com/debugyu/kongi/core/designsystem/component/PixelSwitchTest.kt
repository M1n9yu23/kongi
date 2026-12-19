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
        assertThat(switchKnobLeftUnits(0f)).isEqualTo(SwitchTokens.KNOB_INSET_UNITS)
    }

    @Test
    fun knob_on_sitsOneUnitInsideTheRightBorder() {
        val right = switchKnobLeftUnits(1f) + SwitchTokens.KNOB_UNITS

        assertThat(right).isEqualTo(SwitchTokens.WIDTH_UNITS - SwitchTokens.KNOB_INSET_UNITS)
    }

    @Test
    fun knob_midway_standsOnAWholeUnit() {
        // A quarter of 8 units of travel is 2 units.
        assertThat(switchKnobLeftUnits(0.25f)).isEqualTo(SwitchTokens.KNOB_INSET_UNITS + 2)
    }

    @Test
    fun knob_outOfRange_staysOnTheTrack() {
        assertThat(switchKnobLeftUnits(-1f)).isEqualTo(switchKnobLeftUnits(0f))
        assertThat(switchKnobLeftUnits(2f)).isEqualTo(switchKnobLeftUnits(1f))
    }
}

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

import androidx.compose.animation.core.Easing
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SteppedEasingTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(
        "0.0, 0.0",
        "0.24, 0.0",
        "0.25, 0.25",
        "0.6, 0.5",
        "0.99, 0.75",
        "1.0, 1.0",
    )
    fun transform_fourSteps_holdsEachQuarter(fraction: Float, expected: Float) {
        assertThat(SteppedEasing(steps = 4).transform(fraction)).isEqualTo(expected)
    }

    @Test
    fun transform_oneStep_jumpsOnlyAtTheEnd() {
        val easing = SteppedEasing(steps = 1)

        assertThat(easing.transform(0.99f)).isEqualTo(0f)
        assertThat(easing.transform(1f)).isEqualTo(1f)
    }

    @Test
    fun transform_negativeFraction_staysAtStart() {
        assertThat(SteppedEasing(steps = 4).transform(-0.5f)).isEqualTo(0f)
    }

    @Test
    fun transform_baseEasing_isSampledAtStepStarts() {
        val squared = Easing { it * it }
        val easing = SteppedEasing(steps = 2, base = squared)

        assertThat(easing.transform(0.4f)).isEqualTo(0f)
        assertThat(easing.transform(0.7f)).isEqualTo(0.25f)
        assertThat(easing.transform(1f)).isEqualTo(1f)
    }

    @Test
    fun constructor_zeroSteps_throws() {
        assertFailure { SteppedEasing(steps = 0) }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun equals_sameStepsAndBase_isEqual() {
        assertThat(SteppedEasing(4)).isEqualTo(SteppedEasing(4))
        assertThat(SteppedEasing(4)).isNotEqualTo(SteppedEasing(5))
    }
}

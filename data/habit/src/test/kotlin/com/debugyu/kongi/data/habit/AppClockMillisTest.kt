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

package com.debugyu.kongi.data.habit

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.time.Instant
import java.time.ZoneOffset

internal class AppClockMillisTest {

    @ParameterizedTest(name = "previous={0} -> {1}")
    @MethodSource("cases")
    fun changeTimeAfter_isNowUnlessThatIsNotLater(previous: Instant?, expected: Instant) {
        val clock = FakeAppClock(NOW, ZoneOffset.UTC)

        assertThat(clock.changeTimeAfter(previous)).isEqualTo(expected)
    }

    private companion object {
        /** Has microseconds, which `habit.db` and the backup do not keep. */
        val NOW: Instant = Instant.parse("2026-12-15T05:00:00.000123Z")
        val NOW_IN_MILLIS: Instant = Instant.parse("2026-12-15T05:00:00Z")
        val AHEAD: Instant = Instant.parse("2026-12-15T06:00:00Z")

        @JvmStatic
        fun cases() = listOf(
            Arguments.of(null, NOW_IN_MILLIS),
            Arguments.of(NOW_IN_MILLIS.minusMillis(1), NOW_IN_MILLIS),
            Arguments.of(NOW_IN_MILLIS, NOW_IN_MILLIS.plusMillis(1)),
            Arguments.of(AHEAD, AHEAD.plusMillis(1)),
        )
    }
}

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
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

internal class ArtRandomTest {

    /** The numbers another implementation of the same algorithm gives for this seed. */
    @Test
    fun next_knownSeed_matchesTheAlgorithm() {
        val random = ArtRandom(seed = 21)

        assertThat(List(6) { random.next(155) }).containsExactly(42, 107, 107, 72, 122, 55)
        assertThat(List(6) { random.next(3) }).containsExactly(1, 2, 0, 2, 2, 0)
    }

    @Test
    fun nextIn_emptyRange_returnsItsStart() {
        assertThat(ArtRandom().nextIn(5 until 5)).isEqualTo(5)
    }
}

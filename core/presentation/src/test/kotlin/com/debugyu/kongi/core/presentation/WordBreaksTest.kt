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

package com.debugyu.kongi.core.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isSameInstanceAs
import org.junit.jupiter.api.Test

internal class WordBreaksTest {

    @Test
    fun `joins the syllables of each Korean word and keeps the spaces`() {
        assertThat("오늘 모두 지켰어요".breakOnlyBetweenWords())
            .isEqualTo("오\u2060늘 모\u2060두 지\u2060켰\u2060어\u2060요")
    }

    @Test
    fun `joins a number and punctuation to the Korean word they belong to`() {
        assertThat("3개 중 1개. 끝".breakOnlyBetweenWords())
            .isEqualTo("3\u2060개 중 1\u2060개\u2060. 끝")
    }

    @Test
    fun `leaves text without Hangul as it is`() {
        val english = "All done today"

        assertThat(english.breakOnlyBetweenWords()).isSameInstanceAs(english)
    }

    @Test
    fun `never splits an emoji next to Hangul`() {
        assertThat("콩이\uD83D\uDC3C".breakOnlyBetweenWords())
            .isEqualTo("콩\u2060이\u2060\uD83D\uDC3C")
    }
}

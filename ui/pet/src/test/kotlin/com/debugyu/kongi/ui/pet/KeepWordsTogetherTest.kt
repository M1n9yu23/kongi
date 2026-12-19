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

package com.debugyu.kongi.ui.pet

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

internal class KeepWordsTogetherTest {

    @Test
    fun `joins a two-word name with a no-break space`() {
        assertThat(keepWordsTogether("Little Kongi")).isEqualTo("Little\u00A0Kongi")
    }

    @Test
    fun `joins every word of a longer name`() {
        assertThat(keepWordsTogether("다 큰 콩이")).isEqualTo("다\u00A0큰\u00A0콩이")
    }

    @Test
    fun `leaves a one-word name unchanged`() {
        assertThat(keepWordsTogether("Kongi")).isEqualTo("Kongi")
    }
}
